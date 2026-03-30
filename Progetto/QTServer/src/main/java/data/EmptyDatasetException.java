package data;

/**
 * Segnala una condizione di anomalia critica all'interno della pipeline di elaborazione, 
 * scatenata quando un task analitico richiede imperativamente un corpus di dati popolato, 
 * ma rileva un dataset con cardinalità nulla (completamente vuoto).
 * <p>
 * L'impiego di questa eccezione controllata (checked exception) forza architetturalmente 
 * il chiamante a implementare logiche di gestione sicura o di fallback. Questo approccio 
 * di programmazione difensiva blinda il flusso di esecuzione, neutralizzando il rischio 
 * di crash a runtime (come la tipica {@link IndexOutOfBoundsException}) derivanti 
 * dall'assenza di record elaborabili (data underflow).
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class EmptyDatasetException extends Exception {

	private static long serialVersionUID = 1L;

	/**
     * Inizializza l'eccezione incapsulando il contesto diagnostico dell'anomalia.
     *
     * @param message La stringa descrittiva che fornisce dettagli granulari sulla 
     * natura specifica del fallimento di accesso ai dati.
     */
    public EmptyDatasetException(String message) {
        super(message);
    }
}
