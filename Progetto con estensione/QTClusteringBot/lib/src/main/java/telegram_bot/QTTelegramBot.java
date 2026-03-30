package telegram_bot;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.File;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe che implementa un Bot Telegram per la gestione remota dell'algoritmo QT Clustering.
 * Il Bot interagisce con un Server locale per eseguire i calcoli intensivi sui dati,
 * ma gestisce in totale autonomia il salvataggio, il caricamento e l'eliminazione 
 * dei risultati all'interno di una propria cartella locale ('salvataggi_bot').
 * Implementa una pulizia dinamica della chat per prevenire conflitti di stato (Ghost Clicks)
 * e sanitizza l'output per prevenire errori di parsing Markdown.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class QTTelegramBot extends TelegramLongPollingBot {

    /** Mappa per tracciare lo stato della conversazione di ogni singolo utente. */
    private Map<Long, String> statoUtente = new HashMap<>();
    
    /** Mappa per memorizzare la tabella del database scelta correntemente da ogni utente. */
    private Map<Long, String> tabellaUtente = new HashMap<>();
    
    /** Mappa per memorizzare il raggio di clustering inserito dall'utente per il calcolo attuale. */
    private Map<Long, Double> raggioUtente = new HashMap<>();
    
    /** Mappa di cache utilizzata per mantenere temporaneamente in memoria I DATI PURI dell'ultimo calcolo. */
    private Map<Long, String> cacheRisultato = new HashMap<>();

    /**
     * Restituisce l'username associato al Bot su Telegram.
     * @return L'username registrato tramite BotFather.
     */
    @Override
    public String getBotUsername() {
        return "Grieco_Facilla_DiLiso_bot"; 
    }

    /**
     * Restituisce il token di autenticazione rilasciato da BotFather.
     * @return Il token univoco del bot.
     */
    @Override
    public String getBotToken() {
        return "8615505647:AAEZoc82bvLEhPthcs65WP6DJHl9lUNjfYc"; 
    }

    /**
     * Metodo richiamato automaticamente alla ricezione di un nuovo aggiornamento 
     * (messaggio di testo o click su un bottone inline).
     * Gestisce la macchina a stati del bot e smista le operazioni verso il Server o il FileSystem locale.
     * * @param update Oggetto fornito dalle API di Telegram contenente le informazioni sull'azione dell'utente.
     */
    @Override
    public void onUpdateReceived(Update update) {
        
        // --- 1. GESTIONE MESSAGGI DI TESTO ---
        if (update.hasMessage() && update.getMessage().hasText()) {
            String testo = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            String statoAttuale = statoUtente.getOrDefault(chatId, "START");

            if (testo.equals("/start")) {
                if (!isServerOnline()) {
                    inviaMessaggioTesto(chatId, "❌ *Errore:* Il Server QT è attualmente offline.\n\nAvvia prima il Server per poter interagire con il sistema, poi scrivi di nuovo /start.");
                    return;
                }
                
                // Pulisce la cache dell'utente per una nuova sessione
                tabellaUtente.remove(chatId);
                raggioUtente.remove(chatId);
                cacheRisultato.remove(chatId);
                statoUtente.put(chatId, "SCELTA_TABELLA");
                rimuoviVecchiaTastiera(chatId);
                
             // Messaggio post-start
                String benvenuto = "✅ *Sessione avviata!*\n\nScegli la tabella di partenza dal Database:";
                inviaMessaggioTesto(chatId, benvenuto);
                
                // Mostra i dataset disponibili
                mostraTabelleDisponibili(chatId);
                return;
            }

            switch (statoAttuale) {
                case "ATTESA_RAGGIO_DB":
                    try {
                        double raggio = Double.parseDouble(testo);
                        if (raggio <= 0) {
                            inviaMessaggioTesto(chatId, "⚠️ *Attenzione:* Il raggio deve essere un numero maggiore di zero (es. 1.5).\n\nRiprova:");
                            return;
                        }

                        String tabella = tabellaUtente.get(chatId);
                        raggioUtente.put(chatId, raggio); 
                        inviaMessaggioTesto(chatId, "⏳ Calcolo in corso sul dataset *" + tabella + "* con raggio *" + raggio + "*...");
                        
                        // FIX FONDAMENTALE: Passo il chatId per salvare correttamente i dati in cache
                        String risultato = calcolaClusterSenzaSalvare(chatId, tabella, raggio);
                        
                        if (risultato.startsWith("✅")) {
                            statoUtente.put(chatId, "SCELTA_SALVATAGGIO");
                            mostraMenuSalvataggio(chatId, risultato + "\n\nVuoi salvare questi risultati nell'archivio del Bot (.dmp)?");
                        } else {
                            statoUtente.put(chatId, "MENU_PRINCIPALE");
                            mostraMenuInline(chatId, risultato + "\n\nScegli un'altra operazione per *" + tabella + "*:");
                        }
                    } catch (NumberFormatException e) {
                        inviaMessaggioTesto(chatId, "❌ Formato errato. Inserisci un numero usando il punto (es. 1.5):");
                    }
                    break;
                default:
                    inviaMessaggioTesto(chatId, "Usa i pulsanti del menù o scrivi /start per ricominciare.");
                    break;
            }
        } 
        
        // --- 2. GESTIONE CLICK SUI BOTTONI INLINE ---
        else if (update.hasCallbackQuery()) {
            String comandoClick = update.getCallbackQuery().getData();
            long chatId = update.getCallbackQuery().getMessage().getChatId();
            int messageId = update.getCallbackQuery().getMessage().getMessageId();
            String tabellaAttuale = tabellaUtente.get(chatId);

            // ELIMINAZIONE ISTANTANEA DEL MENU PRECEDENTE (Anti Ghost-Click)
            eliminaMessaggio(chatId, messageId);

            if (comandoClick.startsWith("TAB_")) {
                String tabellaScelta = comandoClick.substring(4); 
                tabellaUtente.put(chatId, tabellaScelta);
                statoUtente.put(chatId, "MENU_PRINCIPALE");
                mostraMenuInline(chatId, "✅ Dataset impostato su: *" + tabellaScelta + "*\n\nCosa desideri fare con questi dati?");
            }
            // CARICAMENTO FILE LOCALE DEL BOT
            else if (comandoClick.startsWith("FILE_")) {
                String nomeFile = comandoClick.substring(5); 
                inviaMessaggioTesto(chatId, "⏳ Caricamento del file *" + nomeFile + "* in corso...");
                String risultato = caricaClusterLocale(nomeFile);
                statoUtente.put(chatId, "MENU_PRINCIPALE");
                mostraMenuInline(chatId, risultato + "\n\nScegli un'altra operazione per *" + tabellaAttuale + "*:");
            }
            else if (comandoClick.startsWith("PAGE_")) {
                int paginaRichiesta = Integer.parseInt(comandoClick.substring(5));
                mostraFileLocali(chatId, tabellaAttuale, paginaRichiesta, false);
            }
            // ELIMINAZIONE FILE LOCALE DEL BOT
            else if (comandoClick.startsWith("DELFILE_")) {
                String nomeFile = comandoClick.substring(8); 
                eliminaSingoloFileLocale(chatId, nomeFile);
            }
            else if (comandoClick.startsWith("DELPAGE_")) {
                int paginaRichiesta = Integer.parseInt(comandoClick.substring(8));
                mostraFileLocali(chatId, tabellaAttuale, paginaRichiesta, true);
            }
            else {
                if (comandoClick.equals("BTN_SALVA_SI")) {
                    Double raggio = raggioUtente.get(chatId);
                    String datiDaSalvare = cacheRisultato.get(chatId);
                    
                    if (datiDaSalvare == null) {
                        mostraMenuInline(chatId, "❌ Errore: Dati non trovati in memoria. Riprova a calcolare.\n\nScegli un'altra operazione:");
                    } else {
                        inviaMessaggioTesto(chatId, "⏳ Salvataggio del file...");
                        String esito = salvaClusterLocale(tabellaAttuale, raggio, datiDaSalvare); 
                        statoUtente.put(chatId, "MENU_PRINCIPALE");
                        mostraMenuInline(chatId, esito + "\n\nScegli un'altra operazione per *" + tabellaAttuale + "*:");
                    }
                }
                else if (comandoClick.equals("BTN_SALVA_NO") || comandoClick.equals("BTN_TORNA_MENU")) {
                    statoUtente.put(chatId, "MENU_PRINCIPALE");
                    mostraMenuInline(chatId, "🔙 Ritorno al menù principale:");
                }
                else if (comandoClick.equals("BTN_DB")) {
                    if (!isServerOnline()) {
                        mostraMenuInline(chatId, "❌ *Server Offline:* Impossibile avviare nuovi calcoli.\n\nScegli un'altra operazione per *" + tabellaAttuale + "*:");
                        return;
                    }
                    statoUtente.put(chatId, "ATTESA_RAGGIO_DB");
                    inviaMessaggioTesto(chatId, "📊 *Calcolo da Database*\nDataset attivo: *" + tabellaAttuale + "*\n\nScrivi il valore del Raggio (es. 1.5):");
                } 
                else if (comandoClick.equals("BTN_FILE")) {
                    mostraFileLocali(chatId, tabellaAttuale, 0, false); 
                } 
                else if (comandoClick.equals("BTN_ELIMINA")) {
                    mostraFileLocali(chatId, tabellaAttuale, 0, true);
                } 
                else if (comandoClick.equals("BTN_INFO")) {
                    String guida = "💡 *Guida Rapida al QT Clustering*\n\n"
                                 + "🔹 *Calcola Cluster:*\nAvvia un nuovo calcolo. Ti verrà chiesto un *Raggio*.\n"
                                 + "🔹 *Salva su File:*\nIl Bot salva i file in formato `.dmp` nella sua cartella dedicata (`salvataggi_bot`).\n"
                                 + "🔹 *Carica File:*\nIl Bot carica i risultati di un precedente calcolo presente nella cartella dedicata (`salvataggi_bot`).\n"
                                 + "🔹 *Elimina Salvataggi:*\nIl Bot mostra i file nella cartella dedicata (`salvataggi_bot`) ed elimina un file a scelta dell'utente.\n"
                                 + "🔹 *Termina Sessione:*\n Chiude il bot.\n"
                                 + "🔄 Usa /start in qualsiasi momento per riavviare la sessione.";
                    mostraMenuInline(chatId, guida + "\n\nDataset attuale: *" + tabellaAttuale + "*");
                } 
                else if (comandoClick.equals("BTN_ESCI")) {
                    statoUtente.remove(chatId);
                    tabellaUtente.remove(chatId);
                    raggioUtente.remove(chatId);
                    cacheRisultato.remove(chatId);
                    inviaMessaggioTesto(chatId, "Sessione terminata con successo. 🛑\nI dati in memoria sono stati cancellati.\n\nScrivi /start per avviare una nuova sessione.");
                }
            }
        }
    }

    /**
     * Elimina un messaggio specifico dalla chat. Utile per rimuovere i menù inline
     * dopo che l'utente ha effettuato una scelta, mantenendo la chat pulita ed evitando click sfasati.
     * * @param chatId L'identificativo della chat.
     * @param messageId L'identificativo del messaggio da eliminare.
     */
    private void eliminaMessaggio(long chatId, int messageId) {
        DeleteMessage deleteMessage = new DeleteMessage(String.valueOf(chatId), messageId);
        try {
            execute(deleteMessage);
        } catch (TelegramApiException e) {
            System.err.println("Impossibile eliminare il messaggio (Il bot non ha i permessi o il messaggio è obsoleto).");
        }
    }

    /**
     * Cerca i file salvati nella cartella privata del Bot ('salvataggi_bot'), filtrando 
     * per nome tabella ed estensione '.dmp', e genera una tastiera inline paginata.
     * Ricerca case-insensitive per evitare mancate corrispondenze.
     * * @param chatId L'identificativo della chat dell'utente.
     * @param tabella Il nome della tabella di cui cercare i salvataggi.
     * @param pagina Il numero della pagina corrente (inizia da 0).
     * @param isEliminazione Se true, i bottoni genereranno callback per eliminare i file. Se false, per caricarli.
     */
    private void mostraFileLocali(long chatId, String tabella, int pagina, boolean isEliminazione) {
        File directoryBot = new File("salvataggi_bot");
        if (!directoryBot.exists()) directoryBot.mkdir(); 
        List<String> fileTrovati = new ArrayList<>();
        File[] elencoFiles = directoryBot.listFiles();
        if (elencoFiles != null) {
            String tabellaLower = tabella.toLowerCase();
            for (File file : elencoFiles) {
                String nomeFileLower = file.getName().toLowerCase();
                if (nomeFileLower.startsWith(tabellaLower + "_") && nomeFileLower.endsWith(".dmp")) {
                    fileTrovati.add(file.getName()); 
                }
            }
        }

        if (fileTrovati.isEmpty()) {
            mostraMenuInline(chatId, "⚠️ *Archivio Vuoto*\nNon ci sono file salvati dal Bot per *" + tabella + "*.");
            return;
        }

        int elementiPerPagina = 5;
        int totalePagine = (int) Math.ceil((double) fileTrovati.size() / elementiPerPagina);
        int inizio = pagina * elementiPerPagina;
        int fine = Math.min(inizio + elementiPerPagina, fileTrovati.size());

        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setParseMode("Markdown");
        
        if (isEliminazione) {
            message.setText("🗑️ *Elimina File (Pag. " + (pagina + 1) + "/" + totalePagine + ")*\nScegli il file da cestinare:");
        } else {
            message.setText("📂 *Carica File (Pag. " + (pagina + 1) + "/" + totalePagine + ")*\nScegli il file da caricare:");
        }

        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();

        for (int i = inizio; i < fine; i++) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            InlineKeyboardButton btn = new InlineKeyboardButton();
            if (isEliminazione) {
                btn.setText("❌ " + fileTrovati.get(i));
                btn.setCallbackData("DELFILE_" + fileTrovati.get(i)); 
            } else {
                btn.setText("📄 " + fileTrovati.get(i));
                btn.setCallbackData("FILE_" + fileTrovati.get(i)); 
            }
            row.add(btn); rowsInline.add(row);
        }

        List<InlineKeyboardButton> rowNavigazione = new ArrayList<>();
        String prefisso = isEliminazione ? "DELPAGE_" : "PAGE_";
        
        if (pagina > 0) {
            InlineKeyboardButton btnPrec = new InlineKeyboardButton(); btnPrec.setText("⬅️ Indietro"); btnPrec.setCallbackData(prefisso + (pagina - 1)); rowNavigazione.add(btnPrec);
        }
        if (pagina < totalePagine - 1) {
            InlineKeyboardButton btnSucc = new InlineKeyboardButton(); btnSucc.setText("Avanti ➡️"); btnSucc.setCallbackData(prefisso + (pagina + 1)); rowNavigazione.add(btnSucc);
        }
        if (!rowNavigazione.isEmpty()) rowsInline.add(rowNavigazione);

        List<InlineKeyboardButton> rowIndietro = new ArrayList<>();
        InlineKeyboardButton btnIndietro = new InlineKeyboardButton(); btnIndietro.setText("🔙 Torna al Menu"); btnIndietro.setCallbackData("BTN_TORNA_MENU"); rowIndietro.add(btnIndietro); rowsInline.add(rowIndietro);

        markupInline.setKeyboard(rowsInline); message.setReplyMarkup(markupInline);
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    /**
     * Salva il testo del cluster in modo autonomo all'interno della cartella 'salvataggi_bot'.
     * Il file viene salvato con estensione .dmp e il punto del decimale nel raggio 
     * viene sostituito con un underscore (es. playtennis_1_5.dmp) per questioni di compatibilità.
     * * @param tabName Nome della tabella di riferimento.
     * @param radius Raggio del clustering calcolato.
     * @param dati Il testo completo del cluster da scrivere su file.
     * @return Messaggio testuale di esito per l'utente.
     */
    private String salvaClusterLocale(String tabName, double radius, String dati) {
        try {
            File dir = new File("salvataggi_bot");
            if (!dir.exists()) dir.mkdir();
            
            // Sostituisce il punto con un underscore per il salvataggio (es. 1.5 -> 1_5)
            String raggioFormattato = String.valueOf(radius).replace(".", "_");
            
            File file = new File(dir, tabName + "_" + raggioFormattato + ".dmp");
            FileWriter fw = new FileWriter(file);
            fw.write(dati);
            fw.close();
            
            return "✅ *File salvato con successo!*";
        } catch (Exception e) {
            return "❌ Errore di scrittura durante il salvataggio locale del Bot.";
        }
    }

    /**
     * Legge integralmente il contenuto di un file precedentemente salvato nella cartella del Bot.
     * Effettua l'escape dei caratteri Markdown per evitare crash dell'API Telegram.
     * * @param nomeFile Il nome esatto del file da leggere (compreso di .dmp).
     * @return Il contenuto testuale del file formattato senza blocchi codice, oppure un messaggio d'errore.
     */
    private String caricaClusterLocale(String nomeFile) {
        try {
            File file = new File("salvataggi_bot", nomeFile);
            if (!file.exists()) return "❌ *Attenzione:* Il file richiesto non esiste più.";
            
            String contenuto = new String(Files.readAllBytes(file.toPath()));
            
            // Escape sicuro dei caratteri per mantenere il testo normale SENZA mandare in crash Telegram
            String datiSicuri = contenuto.replace("_", "\\_").replace("*", "\\*");
            
            return "✅ *File caricato con successo!*\nEcco i risultati:\n\n" + datiSicuri;
        } catch (Exception e) {
            return "❌ Errore durante la lettura del file locale del Bot.";
        }
    }

    /**
     * Elimina fisicamente dal disco il file di salvataggio specificato, cercandolo 
     * all'interno della cartella privata del Bot.
     * * @param chatId L'identificativo della chat dell'utente (per inviare l'esito).
     * @param nomeFile Il nome esatto del file da eliminare.
     */
    private void eliminaSingoloFileLocale(long chatId, String nomeFile) {
        File file = new File("salvataggi_bot", nomeFile);
        
        if (file.exists() && file.delete()) {
            mostraMenuInline(chatId, "✅ *File eliminato con successo:*\n`" + nomeFile + "`\n\nScegli la prossima operazione:");
        } else {
            mostraMenuInline(chatId, "❌ *Errore:* Impossibile eliminare il file.\n\nScegli la prossima operazione:");
        }
    }

    /**
     * Genera e invia una tastiera inline per confermare o annullare il salvataggio dei risultati.
     * * @param chatId L'identificativo della chat.
     * @param testo Il testo (risultati del clustering) da mostrare sopra i bottoni.
     */
    private void mostraMenuSalvataggio(long chatId, String testo) {
        SendMessage message = new SendMessage(); message.setChatId(String.valueOf(chatId)); message.setText(testo); message.setParseMode("Markdown");
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup(); List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        InlineKeyboardButton btnSi = new InlineKeyboardButton(); btnSi.setText("💾 Salva su File"); btnSi.setCallbackData("BTN_SALVA_SI"); row1.add(btnSi);
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        InlineKeyboardButton btnNo = new InlineKeyboardButton(); btnNo.setText("🔙 Non salvare"); btnNo.setCallbackData("BTN_SALVA_NO"); row2.add(btnNo);
        rowsInline.add(row1); rowsInline.add(row2); markupInline.setKeyboard(rowsInline); message.setReplyMarkup(markupInline);
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    /**
     * Interroga il database MySQL locale (MapDB) per ottenere l'elenco delle tabelle disponibili
     * e genera dinamicamente una tastiera inline per permettere la scelta all'utente.
     * * @param chatId L'identificativo della chat.
     */
    private void mostraTabelleDisponibili(long chatId) {
        List<String> tabelle = new ArrayList<>();
        String url = "jdbc:mysql://localhost:3306/MapDB"; String user = "MapUser"; String password = "map";
        
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
            while (rs.next()) { tabelle.add(rs.getString(1)); }
        } catch (SQLException e) {
            inviaMessaggioTesto(chatId, "❌ Errore: Impossibile contattare MySQL! Assicurati che il database sia acceso."); return;
        }
        
        if (tabelle.isEmpty()) { inviaMessaggioTesto(chatId, "⚠️ Nessuna tabella trovata nel database MapDB."); return; }

        SendMessage message = new SendMessage(); message.setChatId(String.valueOf(chatId)); message.setText("🗄️ *Elenco Dataset:*"); message.setParseMode("Markdown");
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup(); List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        for (String tab : tabelle) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            InlineKeyboardButton btn = new InlineKeyboardButton(); btn.setText("📊 " + tab); btn.setCallbackData("TAB_" + tab);
            row.add(btn); rowsInline.add(row);
        }
        markupInline.setKeyboard(rowsInline); message.setReplyMarkup(markupInline);
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    /**
     * Genera e invia il menù principale delle operazioni disponibili per la tabella selezionata.
     * * @param chatId L'identificativo della chat.
     * @param testo Il testo descrittivo da posizionare sopra la tastiera.
     */
    private void mostraMenuInline(long chatId, String testo) {
        SendMessage message = new SendMessage(); message.setChatId(String.valueOf(chatId)); message.setText(testo); message.setParseMode("Markdown");
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup(); List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        
        List<InlineKeyboardButton> row1 = new ArrayList<>();
        InlineKeyboardButton btn1 = new InlineKeyboardButton(); btn1.setText("🚀 Calcola Cluster (DB)"); btn1.setCallbackData("BTN_DB"); row1.add(btn1);
        List<InlineKeyboardButton> row2 = new ArrayList<>();
        InlineKeyboardButton btn2 = new InlineKeyboardButton(); btn2.setText("📂 Carica File"); btn2.setCallbackData("BTN_FILE"); row2.add(btn2);
        List<InlineKeyboardButton> row3 = new ArrayList<>();
        InlineKeyboardButton btn3 = new InlineKeyboardButton(); btn3.setText("🗑️ Elimina Salvataggi"); btn3.setCallbackData("BTN_ELIMINA"); row3.add(btn3);
        List<InlineKeyboardButton> row4 = new ArrayList<>();
        InlineKeyboardButton btn4 = new InlineKeyboardButton(); btn4.setText("💡 Info & Guida"); btn4.setCallbackData("BTN_INFO"); row4.add(btn4);
        List<InlineKeyboardButton> row5 = new ArrayList<>();
        InlineKeyboardButton btn5 = new InlineKeyboardButton(); btn5.setText("🛑 Chiudi Sessione"); btn5.setCallbackData("BTN_ESCI"); row5.add(btn5);
        
        rowsInline.add(row1); rowsInline.add(row2); rowsInline.add(row3); rowsInline.add(row4); rowsInline.add(row5);
        markupInline.setKeyboard(rowsInline); message.setReplyMarkup(markupInline);
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    /**
     * Invia un messaggio di pulizia che forza la rimozione di eventuali tastiere Reply
     * rimaste aperte sul client Telegram dell'utente da sessioni precedenti.
     * * @param chatId L'identificativo della chat.
     */
    private void rimuoviVecchiaTastiera(long chatId) {
        SendMessage message = new SendMessage(); message.setChatId(String.valueOf(chatId)); message.setText("🔄 Inizializzazione del workspace...");
        ReplyKeyboardRemove rkr = new ReplyKeyboardRemove(); rkr.setRemoveKeyboard(true); message.setReplyMarkup(rkr);
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    /**
     * Metodo helper per inviare un messaggio di testo standard formattato in Markdown.
     * * @param chatId L'identificativo della chat a cui inviare il messaggio.
     * @param testo Il contenuto testuale del messaggio.
     */
    private void inviaMessaggioTesto(long chatId, String testo) {
        SendMessage message = new SendMessage(); message.setChatId(String.valueOf(chatId)); message.setText(testo); message.setParseMode("Markdown");
        try { execute(message); } catch (TelegramApiException e) { e.printStackTrace(); }
    }

    /**
     * Instaura una comunicazione via Socket con il Server locale per richiedere il calcolo
     * dell'algoritmo di Clustering QT, prelevando i dati dal database.
     * Non richiede il salvataggio sul Server, limitandosi ad estrapolare la stringa finale.
     * * @param chatId L'identificativo della chat per l'archiviazione in cache.
     * @param tabName Il nome della tabella nel database su cui effettuare l'apprendimento.
     * @param radius Il raggio massimo fornito dall'utente per la costruzione dei cluster.
     * @return Una stringa formattata contenente i cluster calcolati, oppure un messaggio di errore.
     */
    private String calcolaClusterSenzaSalvare(long chatId, String tabName, double radius) {
        try {
            InetAddress addr = InetAddress.getByName("127.0.0.1"); 
            Socket socket = new Socket(addr, 8080);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream()); 
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            
            // Richiesta 0: Imposta Tabella
            out.writeObject(0); out.writeObject(tabName);
            String result0 = (String) in.readObject();
            if (!result0.equals("OK")) { socket.close(); return "❌ Errore Server (DB): " + result0; }
            
            // Richiesta 1: Calcola Cluster
            out.writeObject(1); out.writeObject(radius);
            String result1 = (String) in.readObject();
            if (!result1.equals("OK")) { socket.close(); return "❌ Errore Server (Calcolo): " + result1; }
            
            Integer numClusters = (Integer) in.readObject(); 
            String clusterSet = (String) in.readObject();
            socket.close();
            
            // FIX: Associa correttamente i dati crudi all'ID della chat dell'utente
            cacheRisultato.put(chatId, clusterSet);
            
            // Escape sicuro dei caratteri per mantenere il testo normale SENZA mandare in crash Telegram
            String datiSicuri = clusterSet.replace("_", "\\_").replace("*", "\\*");
            
            return "✅ *Operazione completata!*\nCluster trovati: " + numClusters + "\n\n" + datiSicuri;
        } catch (Exception e) { 
            return "❌ Impossibile connettersi al Server locale. Assicurati che sia in esecuzione."; 
        }
    }

    /**
     * Verifica la disponibilità del backend effettuando un ping di connessione.
     * Utilizzato per evitare richieste pendenti e fornire feedback immediato all'utente.
     * * @return true se il Socket sulla porta 8080 risponde positivamente, false in caso contrario.
     */
    private boolean isServerOnline() {
        try (Socket s = new Socket("127.0.0.1", 8080)) { 
            return true; 
        } catch (Exception e) { 
            return false; 
        }
    }
}