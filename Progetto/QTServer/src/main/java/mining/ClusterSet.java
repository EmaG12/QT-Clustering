package mining;

import data.Data;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import java.io.Serializable;

/**
 * Gestisce una collezione strutturata di raggruppamenti (cluster).
 * <p>
 * Implementa un contenitore basato su {@link TreeSet} per imporre un ordinamento 
 * automatico dei cluster in funzione della loro densità/popolosità. Espone 
 * interfacce per la navigazione sequenziale e la serializzazione dei risultati.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class ClusterSet implements Iterable<Cluster>, Serializable {
    
    private final static long serialVersionUID = 1L;
    /**
     * Lo storage dei cluster, organizzato per preservare l'unicità e 
     * l'ordine naturale degli elementi.
     */
    private Set<Cluster> C = new TreeSet<>();

    /**
     * Inserisce un'istanza di cluster all'interno del set.
     *
     * @param c Il cluster da indicizzare.
     */
    public void add(Cluster c) {
        C.add(c);
    }

    /**
     * Restituisce un cursore per la scansione ordinata della collezione.
     *
     * @return Un {@code Iterator} posizionato all'inizio della struttura.
     */
    @Override
    public Iterator<Cluster> iterator() {
        return C.iterator();
    }

    /**
     * Genera un report sintetico dell'insieme, focalizzato sulla proiezione 
     * dei centroidi in ordine di rilevanza.
     *
     * @return Stringa descrittiva dei centroidi enumerati.
     */
    @Override
    public String toString() {
        StringBuilder str = new StringBuilder();
        int i = 1;
        // Utilizzo dell'iteratore tramite for-each
        for (Cluster c : this) {
            str.append(i).append(":").append(c.toString()).append("\n");
            i++;
        }
        return str.toString();
    }

    /**
     * Produce una vista analitica dettagliata dell'intero processo di clustering.
     * Include la mappatura completa tra centroidi, record associati e metriche di distanza.
     *
     * @param data Il repository contenente le osservazioni originali.
     * @return Report testuale esaustivo della struttura dei cluster.
     */
    public String toString(Data data) {
        StringBuilder str = new StringBuilder();
        int i = 1;
        // Utilizzo dell'iteratore tramite for-each
        for (Cluster c : this) {
            str.append(i).append(":").append(c.toString(data)).append("\n");
            i++;
        }
        return str.toString();
    }
}
