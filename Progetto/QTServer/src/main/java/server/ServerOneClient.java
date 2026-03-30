package server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import data.Data;
import data.EmptyDatasetException;
import database.DatabaseConnectionException;
import database.DbAccess;
import database.EmptySetException;
import database.NoValueException;
import mining.ClusteringRadiusException;
import mining.QTMiner;
import java.sql.SQLException;

/**
 * Gestisce la sessione di comunicazione con un singolo client in un thread dedicato.
 * <p>
 * Questa classe è responsabile di interpretare le richieste del client, eseguire
 * le operazioni corrispondenti (come caricare dati, avviare il clustering, salvare
 * i risultati) e inviare le risposte. Ogni istanza di {@code ServerOneClient} è
 * stateful, mantenendo il dataset e i risultati del clustering per tutta la durata
 * della connessione del client.
 */
public class ServerOneClient extends Thread {

    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Data data;
    private QTMiner kmeans;

    /**
     * Costruisce un gestore per un client. Inizializza gli stream di input/output
     * e avvia il thread per mettersi in ascolto delle richieste del client.
     *
     * @param s Il {@link Socket} della connessione al client.
     * @throws IOException Se si verifica un errore durante la creazione degli stream.
     */
    public ServerOneClient(Socket s) throws IOException {
        this.socket = s;
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.in = new ObjectInputStream(socket.getInputStream());
        start();
    }

    /**
     * Contiene il ciclo di vita del thread, che legge e processa le richieste del client.
     * Un ciclo infinito attende la ricezione di un codice intero che identifica l'operazione
     * richiesta dal client e invoca il metodo di gestione corrispondente.
     * Il ciclo termina quando il client si disconnette o si verifica un errore di comunicazione.
     */
    @Override
    public void run() {
        String tableName = null;
        double radius = 0.0;

        try {
            while (true) {
                int op = (Integer) in.readObject();

                switch (op) {
                    case 0: 
                        tableName = handleStoreTableFromDb();
                        break;
                    case 1: 
                        radius = handleLearningFromDbTable();
                        break;
                    case 2: 
                        handleStoreClusterInFile(tableName, radius);
                        break;
                    case 3: 
                        handleLearningFromFile();
                        break;
                    default:
                        out.writeObject("Codice operazione non valido.");
                        break;
                }
            }
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            System.out.println("Client " + socket.getInetAddress() + " disconnesso.");
        } finally {
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                System.err.println("Errore durante la chiusura del socket: " + e.getMessage());
            }
        }
    }

    /**
     * Gestisce la richiesta del client di caricare i dati da una tabella del database.
     * Riceve il nome della tabella, si connette al DB e crea l'oggetto {@link Data}
     *
     * @return Il nome della tabella da cui sono stati caricati i dati.
     * @throws IOException Se si verifica un errore di I/O nella comunicazione.
     */
    private String handleStoreTableFromDb() throws IOException {
        DbAccess db = null;
        String localTableName = null;
        try {
            localTableName = (String) in.readObject();
            db = new DbAccess();
            db.initConnection();
            this.data = new Data(db, localTableName);
            out.writeObject("OK");
        } catch (ClassNotFoundException | SQLException | EmptySetException | NoValueException | DatabaseConnectionException e) {
            out.writeObject("Errore: " + e.getMessage());
        } finally {
            if (db != null) {
                db.closeConnection();
            }
        }
        return localTableName;
    }

    /**
     * Gestisce la richiesta di eseguire l'algoritmo di clustering QT.
     * Riceve il raggio, esegue il calcolo e invia al client il risultato,
     * inclusi il numero di cluster e la loro rappresentazione testuale.
     *
     * @return Il raggio utilizzato per l'operazione di clustering.
     * @throws IOException Se si verifica un errore di I/O nella comunicazione.
     */
    private double handleLearningFromDbTable() throws IOException {
        double radius = 0.0;
        try {
            radius = (Double) in.readObject();
            this.kmeans = new QTMiner(radius);
            int numClusters = kmeans.compute(data);
            out.writeObject("OK");
            out.writeObject(numClusters);
            out.writeObject(kmeans.getC().toString(data));
        } catch (ClassNotFoundException | ClusteringRadiusException | EmptyDatasetException e) {
            out.writeObject("Errore: " + e.getMessage());
        }
        return radius;
    }

    /**
     * Gestisce la richiesta di serializzare i cluster trovati in un file.
     * Il nome del file è generato usando il nome della tabella e il raggio.
     * dove il punto decimale del raggio è sostituito da un underscore (es. playtennis_1_2.dmp).
     *
     * @param tableName Nome della tabella usata per generare i dati.
     * @param radius Raggio usato per il clustering.
     * @throws IOException Se si verifica un errore di I/O nella comunicazione.
     */
    private void handleStoreClusterInFile(String tableName, double radius) throws IOException {
        try {
            if (tableName == null) {
                throw new IOException("Nome tabella non disponibile. Caricare i dati prima di salvare.");
            }
            String radiusStr = String.valueOf(radius).replace('.', '_');
            String fileName = tableName + "_" + radiusStr + ".dmp";
            System.out.println("Salvataggio cluster nel file: " + fileName);
            kmeans.salva(fileName);
            out.writeObject("OK");
        } catch (IOException e) {
            out.writeObject("Errore: " + e.getMessage());
        }
    }

    /**
     * Gestisce la richiesta di caricare un risultato di clustering da un file.
     * Riceve il nome della tabella e il raggio per costruire il nome del file,
     * quindi deserializza l'oggetto {@link QTMiner} e invia il risultato al client.
     *
     * @throws IOException Se si verifica un errore di I/O nella comunicazione.
     */
    private void handleLearningFromFile() throws IOException {
        try {
        	String tableName = (String) in.readObject();
            double radius = (Double) in.readObject();
            String radiusStr = String.valueOf(radius).replace('.', '_');
            String fileName = tableName + "_" + radiusStr + ".dmp";
            System.out.println("Caricamento cluster dal file: " + fileName);
            this.kmeans = new QTMiner(fileName);
            out.writeObject("OK");
            out.writeObject(kmeans.getC().toString());
        } catch (ClassNotFoundException | IOException e) {
            out.writeObject("Errore: " + e.getMessage());
        }
    }
}