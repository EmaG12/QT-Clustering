package mining;

/**
 * Segnala un'anomalia nella risoluzione del clustering dovuta a un'eccessiva ampiezza del raggio.
 * <p>
 * Viene sollevata quando il parametro impostato impedisce la discriminazione dei dati, 
 * collassando l'intero dataset in un unico cluster e rendendo nulla la scomposizione.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class ClusteringRadiusException extends Exception {

	private static final long serialVersionUID = 1L;

	/**
     * Inizializza l'eccezione specificando il contesto del fallimento algoritmico.
     *
     * @param message Descrizione del valore di raggio non idoneo.
     */
    public ClusteringRadiusException(String message) {
        super(message);
    }
}