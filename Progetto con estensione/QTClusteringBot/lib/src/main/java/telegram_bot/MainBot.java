package telegram_bot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

/**
 * Classe principale (Entry Point) per l'avvio e la registrazione del Bot Telegram.
 * <p>
 * Si occupa di inizializzare l'ambiente di esecuzione per le API di Telegram,
 * creare la sessione di base e mettere in ascolto l'istanza personalizzata 
 * del bot ({@link QTTelegramBot}) per la ricezione dei messaggi in tempo reale.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class MainBot {
    
    /**
     * Metodo principale che avvia l'infrastruttura del Bot Telegram.
     * <p>
     * Esegue le seguenti operazioni:
     * <ul>
     * <li>Inizializza le API di Telegram utilizzando {@link DefaultBotSession}.</li>
     * <li>Registra il bot {@code QTTelegramBot} presso i server di Telegram.</li>
     * <li>Stampa un messaggio di feedback in console per confermare il corretto avvio.</li>
     * </ul>
     * Se la registrazione fallisce (es. token errato o assenza di connessione), 
     * l'eccezione viene catturata e stampata in console.
     * * @param args Argomenti passati da riga di comando (non utilizzati in questa implementazione).
     */
    public static void main(String[] args) {
        try {
            // Inizializza le API di Telegram
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            
            // Registra e accende il tuo bot
            botsApi.registerBot(new QTTelegramBot());
            
            System.out.println("✅ Bot Telegram avviato con successo e in ascolto!");
            System.out.println("Vai sull'app di Telegram e scrivi /start al tuo bot.");
            
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}