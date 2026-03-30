package data;
import java.io.Serializable;

/**
 * Definisce l'astrazione architetturale di una singola misurazione atomica, incapsulando 
 * l'indissolubile legame tra un descrittore strutturale (feature) e la sua specifica 
 * istanziazione (valore).
 * <p>
 * Questa classe funge da blueprint fondamentale per la valutazione delle dissimilarità 
 * spaziali all'interno del dataset. Imponendo il contratto astratto {@link #distance(Object)}, 
 * delega alle specializzazioni concrete (quali {@link DiscreteItem} e {@link ContinuousItem}) 
 * l'onere di implementare la metrica matematica più appropriata alla natura topologica del dato.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public abstract class Item implements Serializable {

	private static long serialVersionUID = 1L;
	
    /**
     * Il descrittore strutturale (feature) che definisce il dominio, le proprietà 
     * e la semantica di questa specifica misurazione.
     */
    private Attribute attribute;
    
    /**
     * La magnitudo numerica o lo stato categoriale istanziato e registrato 
     * per la feature associata a questo elemento.
     */
    private Object value;

    /**
     * Inizializza l'unità informativa, saldando strutturalmente un descrittore di feature 
     * al suo rispettivo dato osservato.
     *
     * @param attribute La feature di riferimento che modella lo spazio logico del dato.
     * @param value L'oggetto polimorfico che rappresenta la misurazione effettiva.
     */
    public Item(Attribute attribute, Object value) {
        this.attribute = attribute;
        this.value = value;
    }

    /**
     * Recupera il metadato strutturale a cui questa misurazione è intrinsecamente vincolata.
     *
     * @return L'istanza di {@link Attribute} che funge da schema per il dato corrente.
     */
    public Attribute getAttribute() {
        return attribute;
    }

    /**
     * Estrae il dato puro (payload) incapsulato all'interno di questa unità spaziale.
     *
     * @return L'oggetto rappresentante la misurazione o lo stato rilevato.
     */
    public Object getValue() {
        return value;
    }

    /**
     * Proietta lo stato dell'entità in formato testuale, restituendo direttamente 
     * la stringa rappresentativa del dato incapsulato per un'immediata ispezione visiva.
     *
     * @return La decodifica lessicale del valore interno.
     */
    @Override
    public String toString() {
        return value.toString();
    }

    /**
     * Contratto polimorfico per la quantificazione della dissimilarità metrica (distanza) 
     * tra l'osservazione corrente e un dato di raffronto esterno.
     * <p>
     * L'implementazione algoritmica di questo calcolo è strettamente dipendente 
     * dalla natura del dato (continua o discreta) e viene risolta dinamicamente 
     * in fase di esecuzione dalle classi concrete derivate.
     *
     * @param a L'oggetto target da confrontare con il valore interno di questo item.
     * @return La metrica spaziale di distanza computata sotto forma di scalare (double).
     */
    public abstract double distance(Object a);
}