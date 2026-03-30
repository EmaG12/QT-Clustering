package database;

/**
 * Segnala un fallimento critico durante la fase di instaurazione del binding con 
 * il layer di persistenza (database). 
 * <p>
 * Questa eccezione controllata viene sollevata qualora l'architettura non riesca 
 * a inizializzare il driver JDBC o a negoziare una sessione attiva con il DBMS. 
 * Implementando il pattern dell'exception chaining (incapsulamento dell'errore 
 * nativo, es. {@link java.sql.SQLException}), questa classe garantisce la 
 * preservazione dello stack trace originale, risultando fondamentale per le 
 * operazioni di root-cause analysis e debugging strutturale.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class DatabaseConnectionException extends Exception {

	private static long serialVersionUID = 1L;

	/**
     * Inizializza l'eccezione incapsulando un resoconto diagnostico testuale dell'anomalia.
     * * @param message La stringa descrittiva che fornisce dettagli granulari sulla 
     * natura specifica del blocco di connessione.
     */
    public DatabaseConnectionException(String message) {
        super(message);
    }

    /**
     * Inizializza l'eccezione applicando il pattern di incapsulamento, combinando 
     * una descrizione ad alto livello con l'errore infrastrutturale nativo.
     * * @param message La stringa descrittiva che contestualizza l'errore di connessione.
     * @param cause L'istanza dell'eccezione di basso livello che ha innescato il 
     * collasso della comunicazione, conservata per l'ispezione della causa radice.
     */
    public DatabaseConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
