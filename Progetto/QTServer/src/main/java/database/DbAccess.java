package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Funge da gateway infrastrutturale per la negoziazione e la gestione del ciclo di vita 
 * delle connessioni verso il layer di persistenza relazionale (DBMS).
 * <p>
 * Questa classe agisce come un gestore centralizzato (Connection Manager), incapsulando 
 * rigidamente le coordinate di rete, i driver di comunicazione e le credenziali di accesso. 
 * Espone un'interfaccia controllata per il bootstrap, il retrieving e il rilascio sicuro 
 * (teardown) delle sessioni di database, isolando la logica di business dalle complessità 
 * del protocollo JDBC.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class DbAccess {

    /** Il Fully Qualified Name (FQN) del driver JDBC designato per il ponte di comunicazione con MySQL. */
    private String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";
    
    /** Il prefisso protocollare (schema) richiesto dall'API JDBC per identificare il dialetto MySQL. */
    private String DBMS = "jdbc:mysql";
    
    /** L'host (indirizzo IP o FQDN) del nodo server che ospita il motore relazionale. */
    private String SERVER = "localhost";
    
    /** Il nome logico dello schema dati (catalog) target su cui instaurare la sessione. */
    private String DATABASE = "MapDB";
    
    /** La porta TCP di ascolto esposta dal demone del database per accettare connessioni in ingresso. */
    private int PORT = 3306;
    
    /** L'identificativo utente (principal) utilizzato per l'autenticazione al sistema. */
    private String USER_ID = "MapUser";
    
    /** Il segreto crittografico (password) associato all'identificativo utente per il processo di login. */
    private String PASSWORD = "map";

    /**
     * Il descrittore della sessione attiva, che mantiene lo stato del canale 
     * di comunicazione (socket) aperto con il DBMS.
     */
    private Connection conn;

    /**
     * Esegue il bootstrap del canale di comunicazione verso il database.
     * Il processo orchestra il caricamento in memoria (tramite Reflection) del driver JDBC 
     * e l'assemblaggio dinamico della stringa di connessione (connection string), 
     * culminando con la negoziazione di una sessione attiva tramite il {@link DriverManager}.
     *
     * @throws DatabaseConnectionException Qualora si verifichi un disservizio infrastrutturale, 
     * come il mancato reperimento della libreria del driver o il rifiuto della connessione 
     * da parte del server (es. host irraggiungibile o credenziali invalidate).
     */
    public void initConnection() throws DatabaseConnectionException {
        try {
            Class.forName(DRIVER_CLASS_NAME);
            String connectionString = DBMS + "://" + SERVER + ":" + PORT + "/" + DATABASE
                                    + "?user=" + USER_ID + "&password=" + PASSWORD
                                    + "&serverTimezone=UTC"+ "&useSSL=false";
            conn = DriverManager.getConnection(connectionString);
        } catch (ClassNotFoundException e) {
            throw new DatabaseConnectionException("Driver MySQL non trovato!", e);
        } catch (SQLException e) {
            throw new DatabaseConnectionException("Errore durante la connessione al database!", e);
        }
    }

    /**
     * Espone il descrittore della sessione di database correntemente in uso.
     * * @return L'oggetto {@link Connection} che rappresenta il binding attivo con il layer dati.
     */
    public Connection getConnection() {
        return conn;
    }

    /**
     * Esegue il teardown (rilascio controllato) delle risorse di rete allocate per la sessione.
     * <p>
     * Implementa una logica di deallocazione fail-safe: intercetta e sopprime internamente 
     * eventuali {@link SQLException} sollevate durante la fase di chiusura del socket, 
     * garantendo che un eventuale fallimento di cleanup non propaghi eccezioni fatali 
     * al thread chiamante.
     */
    public void closeConnection() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("Errore durante la chiusura della connessione: " + e.getMessage());
        }
    }
}
