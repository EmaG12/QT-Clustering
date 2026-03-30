package data;

import java.io.Serializable;

/**
 * Rappresenta l'astrazione fondazionale di una feature (o caratteristica) all'interno
 * di un set di dati. Definendo un identificatore lessicale e un riferimento posizionale,
 * questa classe fa da capostipite architetturale per entità più specifiche (quali 
 * {@link DiscreteAttribute} e {@link ContinuousAttribute}), assicurando omogeneità 
 * e coerenza nella modellazione strutturale del dataset.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di LisoGabriele Di Liso
 */
public abstract class Attribute implements Serializable {

    private static long serialVersionUID = 1L;

    /**
     * L'etichetta semantica che descrive e identifica univocamente l'attributo.
     */
    private String name;

    /**
     * Il descrittore di posizione, ovvero la coordinata numerica che colloca 
     * l'attributo all'interno di un record (tupla) o della definizione del suo schema.
     */
    private int index;

    /**
     * Inizializza lo stato immutabile di base dell'attributo, ancorandolo a 
     * un'etichetta testuale e alla sua corretta collocazione spaziale nel dataset.
     *
     * @param name  L'identificativo lessicale dell'attributo.
     * @param index La coordinata numerica che ne stabilisce l'ordine posizionale.
     */
    public Attribute(String name, int index) {
        this.name = name;
        this.index = index;
    }

    /**
     * Recupera la designazione testuale associata all'attributo.
     *
     * @return Il nome semantico sotto forma di stringa.
     */
    public String getName() {
        return name;
    }

    /**
     * Estrae il riferimento posizionale dell'attributo all'interno della struttura dati.
     *
     * @return L'indice posizionale intero.
     */
    public int getIndex() {
        return index;
    }

    /**
     * Restituisce la vista in formato stringa dell'oggetto, proiettando direttamente 
     * l'etichetta semantica per un'immediata leggibilità.
     *
     * @return Il nome identificativo dell'attributo.
     */
    @Override
    public String toString() {
        return name;
    }
}
