package data;

import java.io.Serializable;

/**
 * Concretizza l'astrazione di un dato continuo all'interno del dataset, modellando 
 * la relazione biunivoca tra una feature numerica e la sua specifica misurazione 
 * (coppia attributo-valore). Specializzando la superclasse {@link Item}, questa 
 * entità introduce l'algoritmica necessaria per quantificare la dissimilarità 
 * metrica (distanza) tra grandezze scalari continue.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class ContinuousItem extends Item implements Serializable {

	private static long serialVersionUID = 1L;

	/**
     * Instanzia un nuovo elemento di dato continuo, vincolando una misurazione 
     * numerica al suo descrittore strutturale di riferimento.
     *
     * @param attribute L'identificativo della feature, che impone strutturalmente un dominio continuo ({@link ContinuousAttribute}).
     * @param value La magnitudo numerica (Double) registrata per questa specifica istanza.
     */
    public ContinuousItem(ContinuousAttribute attribute, Double value) {
        super(attribute, value);
    }

    /**
     * Quantifica la metrica di dissimilarità spaziale tra il valore incapsulato 
     * in questo item e un dato numerico di confronto esterno.
     * <p>
     * Il calcolo della distanza si basa sulla differenza assoluta tra le due magnitudo, 
     * ma viene valutata rigorosamente *a valle* di un processo di proiezione lineare (scaling) 
     * nell'intervallo [0, 1], delegato al metodo {@link ContinuousAttribute#getScaledValue(double)}. 
     * Questo passaggio neutralizza le distorsioni legate all'ampiezza dei domini originali, 
     * garantendo un confronto metricamente equo.
     *
     * @param a Il dato di raffronto. È strettamente richiesto che sia un'istanza di {@link Double}.
     * @return La distanza unidimensionale normalizzata, espressa come proporzione nell'intervallo [0.0, 1.0].
     * @throws IllegalArgumentException Qualora l'oggetto fornito in input diverga dal tipo atteso 
     * (non istanza di {@link Double}), violando l'omogeneità tipologica richiesta per il calcolo spaziale.
     */
    @Override
    public double distance(Object a) {
    	if (!(a instanceof Double)) {
            throw new IllegalArgumentException("Impossibile calcolare la distanza: l'oggetto non è un Double.");
        }
    	ContinuousAttribute continuousAttribute = (ContinuousAttribute) this.getAttribute();

        // Scala il valore interno e quello esterno prima di confrontarli
        double scaledValue1 = continuousAttribute.getScaledValue((Double) this.getValue());
        double scaledValue2 = continuousAttribute.getScaledValue((Double) a);

        return Math.abs(scaledValue1 - scaledValue2);
    }
}