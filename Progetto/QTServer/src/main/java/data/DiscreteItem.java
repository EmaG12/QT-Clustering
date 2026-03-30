package data;
import java.io.Serializable;

/**
 * Concretizza l'astrazione di un dato categoriale all'interno del dataset, definendo 
 * la relazione biunivoca tra una feature discreta e la sua specifica istanziazione 
 * (coppia attributo-valore). Specializzando la superclasse {@link Item}, questa 
 * entità introduce la logica algoritmica necessaria per valutare la dissimilarità 
 * metrica nello spazio delle categorie.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class DiscreteItem extends Item implements Serializable{

	private static long serialVersionUID = 1L;

	/**
     * Instanzia un nuovo elemento di dato discreto, vincolando un'etichetta categoriale 
     * (valore testuale) al suo descrittore strutturale di appartenenza.
     *
     * @param attribute L'identificativo della feature, che impone strutturalmente un dominio discreto ({@link DiscreteAttribute}).
     * @param value Lo stato categoriale (String) registrato per questa specifica istanza, formalmente appartenente al vocabolario della feature.
     */
    public DiscreteItem(DiscreteAttribute attribute, String value) {
        super(attribute, value);
    }

    /**
     * Quantifica la metrica di dissimilarità spaziale tra la categoria incapsulata 
     * in questo item e un dato testuale di confronto esterno.
     * <p>
     * Poiché le feature discrete mancano di un ordinamento metrico intrinseco, 
     * il calcolo applica una rigorosa metrica di sovrapposizione binaria (Overlap Metric): 
     * la distanza collassa a 0.0 in caso di perfetta coincidenza semantica (valutata 
     * tramite {@code .equals()}), mentre si satura a 1.0 in caso di ortogonalità o divergenza categoriale.
     *
     * @param a L'oggetto di raffronto che rappresenta lo stato categoriale da comparare.
     * @return Il valore di distanza binaria: 0.0 per stati coincidenti, 1.0 per stati distinti.
     */
    @Override
    public double distance(Object a) {
        return (getValue().equals(a)) ? 0.0 : 1.0;
    }
}
