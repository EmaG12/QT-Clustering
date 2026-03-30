package mining;

import data.Data;
import data.Tuple;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.io.Serializable;

/**
 * Rappresenta un singolo cluster, ovvero un raggruppamento di dati.
 * <p>
 * Un cluster è definito da un centroide (una tupla rappresentativa) e da un insieme
 * di indici che puntano alle tuple del dataset originale appartenenti al cluster.
 * Implementa {@link Iterable} per scorrere gli indici delle tuple e {@link Comparable}
 * per ordinare i cluster in base alla loro dimensione (popolosità).
 * 
 * @author Professoressa Annalisa Appice
 */
class Cluster implements Iterable<Integer>, Comparable<Cluster>, Serializable {

	private static final long serialVersionUID = 1L;

	/** La tupla che funge da centroide per il cluster. */
    private final Tuple centroid;

    /**
     * L'insieme degli indici di riga delle tuple appartenenti a questo cluster.
     * Si utilizza un {@link HashSet} per garantire l'unicità degli indici e per
     * ottenere prestazioni efficienti nelle operazioni di aggiunta e controllo.
     */
    private final Set<Integer> clusteredData;

    /**
     * Costruisce un cluster a partire dal suo centroide iniziale.
     *
     * @param centroid La tupla che rappresenta il centroide del cluster.
     */
    Cluster(Tuple centroid) {
        this.centroid = centroid;
        this.clusteredData = new HashSet<>();
    }

    /**
     * Restituisce il centroide del cluster.
     *
     * @return La tupla che funge da centroide.
     */
    Tuple getCentroid() {
        return centroid;
    }

    /**
     * Aggiunge l'indice di una tupla al cluster.
     *
     * @param id L'indice di riga della tupla da aggiungere.
     * @return {@code true} se l'indice non era già presente ed è stato aggiunto,
     * {@code false} altrimenti.
     */
    boolean addData(int id) {
        return clusteredData.add(id);
    }

    /**
     * Verifica se una tupla, identificata dal suo indice, appartiene a questo cluster.
     *
     * @param id L'indice della tupla da verificare.
     * @return {@code true} se l'indice è presente nel cluster, {@code false} altrimenti.
     */
    boolean contain(int id) {
        return clusteredData.contains(id);
    }

    /**
     * Rimuove l'indice di una tupla dal cluster.
     *
     * @param id L'indice della tupla da rimuovere.
     */
    void removeTuple(int id) {
        clusteredData.remove(id);
    }

    /**
     * Restituisce il numero di tuple nel cluster (la sua popolosità).
     *
     * @return La dimensione del cluster.
     */
    int getSize() {
        return clusteredData.size();
    }
    
    /**
     * Fornisce un iteratore per scorrere gli indici delle tuple contenute nel cluster.
     *
     * @return Un {@code Iterator<Integer>} che itera sugli indici.
     */
    @Override
    public Iterator<Integer> iterator() {
        return clusteredData.iterator();
    }

    /**
     * Confronta questo cluster con un altro in base alla loro popolosità (dimensione).
     * L'ordinamento è crescente: un cluster con meno elementi precede uno con più elementi.
     *
     * @param o Il cluster con cui confrontarsi.
     * @return -1 se questo cluster è meno popoloso, 1 se è più popoloso
     */
    @Override
    public int compareTo(Cluster o) {
    	return this.getSize() < o.getSize() ? -1 : 1;
    }

    /**
     * Restituisce una rappresentazione testuale del solo centroide del cluster,
     * con i valori separati da virgola e spazio.
     *
     * @return Una stringa che descrive il centroide (es. "Centroid=(val1, val2, val3)").
     */
    @Override
    public String toString() {
        StringBuilder str = new StringBuilder("Centroid=(");
        for (int i = 0; i < centroid.getLength(); i++) {
            str.append(centroid.get(i));
            // Aggiunge il separatore a tutti gli elementi tranne l'ultimo
            if (i < centroid.getLength() - 1) {
                str.append(", ");
            }
        }
        str.append(")");
        return str.toString();
    }

    /**
     * Restituisce una rappresentazione testuale completa del cluster, con valori separati
     * da virgola e spazio. Include il centroide, gli esempi contenuti e la distanza media.
     *
     * @param data L'oggetto Data completo, necessario per recuperare i valori delle tuple.
     * @return Una stringa dettagliata che descrive l'intero cluster.
     */
    public String toString(Data data) {
        StringBuilder str = new StringBuilder("Centroid=(");
        // Formatta il centroide
        for (int i = 0; i < centroid.getLength(); i++) {
            str.append(centroid.get(i));
            if (i < centroid.getLength() - 1) {
                str.append(", ");
            }
        }
        str.append(")\nExamples:\n");

        // Formatta gli esempi nel cluster
        for (int id : this) {
            str.append("[");
            for (int j = 0; j < data.getNumberOfAttributes(); j++) {
                str.append(data.getValue(id, j));
                if (j < data.getNumberOfAttributes() - 1) {
                    str.append(", ");
                }
            }
            str.append("] dist=").append(getCentroid().getDistance(data.getItemSet(id))).append("\n");
        }

        str.append("\nAvgDistance=").append(getCentroid().avgDistance(data, clusteredData));
        
        return str.toString();
    }
}