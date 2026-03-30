package data;
import java.io.Serializable;

/**
 * Specializza l'astrazione di base definendo una feature a dominio continuo (numerico).
 * <p>
 * Questa classe arricchisce la struttura genitrice introducendo i confini operativi 
 * del dominio (minimo e massimo). Tali parametri sono il motore delle operazioni di 
 * normalizzazione Min-Max, un processo cruciale che mappa i dati grezzi in uno spazio 
 * vettoriale standardizzato [0, 1]. Questa trasformazione garantisce l'equità nel calcolo 
 * delle metriche di distanza, impedendo che feature con magnitudo intrinsecamente 
 * maggiori monopolizzino i modelli di analisi.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class ContinuousAttribute extends Attribute implements Serializable {

	private static long serialVersionUID = 1L;

	/**
     * L'estremo superiore del dominio, ovvero il picco di magnitudo registrato 
     * per questa specifica feature all'interno del dataset di riferimento.
     */
    private double max;

    /**
     * L'estremo inferiore del dominio, corrispondente al valore di soglia minima 
     * rilevato nell'insieme dei dati.
     */
    private double min;

    /**
     * Instanzia una nuova feature continua, configurandone l'identità semantica, 
     * la collocazione strutturale e l'estensione del suo dominio numerico.
     *
     * @param name  L'identificativo lessicale della feature.
     * @param index La coordinata posizionale all'interno dello schema dati.
     * @param min   Il limite inferiore dello spettro di valori osservati.
     * @param max   Il limite superiore dello spettro di valori osservati.
     */
    public ContinuousAttribute(String name, int index, double min, double max) {
        super(name, index);
        this.min = min;
        this.max = max;
    }

    /**
     * Esegue una proiezione lineare (normalizzazione Min-Max) del dato in input, 
     * comprimendolo all'interno dell'intervallo standardizzato [0, 1].
     * <p>
     * La trasformazione algoritmica applicata segue la formula: {@code v' = (v - min) / (max - min)}.
     *
     * @param v Il dato grezzo (raw) da sottoporre a scaling spaziale.
     * @return Il dato normalizzato, tradotto in una metrica proporzionale pura compresa tra 0.0 e 1.0.
     * @throws IllegalArgumentException Qualora il dominio collassi su un singolo punto 
     * (minimo coincidente con il massimo), rendendo matematicamente 
     * indefinita l'operazione di scaling (divisione per zero).
     */
    public double getScaledValue(double v) {
		if(max == min) {
			throw new IllegalArgumentException("Intervallo non valido: il mininmo e il massimo sono uguali.");
		}
        return (v - min) / (max - min);
    }
}