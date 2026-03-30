package database;

/**
 * Segnala il fallimento di un'operazione di calcolo o aggregazione su una colonna.
 * <p>
 * Viene sollevata quando funzioni come MIN o MAX non restituiscono un valore valido, 
 * tipicamente a causa di dataset vuoti o della presenza esclusiva di valori NULL.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class NoValueException extends Exception {

	private static long serialVersionUID = 1L;

	/**
     * Inizializza l'eccezione con una descrizione specifica dell'anomalia.
     * @param message Dettaglio dell'errore riscontrato.
     */
    public NoValueException(String message) {
        super(message);
    }
}
