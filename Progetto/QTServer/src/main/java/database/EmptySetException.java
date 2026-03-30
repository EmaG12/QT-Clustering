package database;

/**
 * Segnala una condizione di anomalia durante la fase di data fetching, scatenata 
 * quando un'interrogazione (query) al layer relazionale restituisce un result set 
 * completamente vuoto laddove era architetturalmente atteso almeno un record.
 * <p>
 * L'impiego di questa eccezione controllata permette di isolare e gestire in modo 
 * mirato l'assenza di dati all'interno di un'entità (tabella o vista). Questo approccio 
 * consente al livello applicativo di implementare logiche di fallback o di gracefully 
 * degradare le operazioni, senza confondere l'evento con un generico fallimento 
 * infrastrutturale (come un errore di connessione).
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class EmptySetException extends Exception {

	private static long serialVersionUID = 1L;

	/**
     * Inizializza l'eccezione incapsulando il contesto diagnostico dell'anomalia.
     * * @param message La stringa descrittiva che fornisce dettagli granulari sulla 
     * specifica interrogazione o entità che ha causato il data underflow.
     */
    public EmptySetException(String message) {
        super(message);
    }
}
