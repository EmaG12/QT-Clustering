package data;

import java.util.Set; 
import java.io.Serializable;

/**
 * Definisce l'astrazione di un vettore di dati (tupla), modellando una singola 
 * osservazione spaziale o record all'interno del repository. 
 * <p>
 * Architetturalmente, si presenta come una sequenza indicizzata e ordinata di 
 * entità {@link Item}, in cui ogni elemento incapsula la misurazione relativa 
 * a una specifica dimensione (feature) dello schema dati.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class Tuple implements Serializable {

    private static long serialVersionUID = 1L;
    
    /**
     * Il vettore interno di {@link Item} che materializza la tupla. La mappatura 
     * posizionale (indice) di ogni cella rispecchia rigorosamente la topologia 
     * definita dallo schema degli attributi.
     */
    private Item[] tuple;

    /**
     * Alloca lo spazio vettoriale per una nuova osservazione, inizializzandone 
     * a priori la dimensionalità.
     *
     * @param size La cardinalità delle feature, ovvero il numero di dimensioni 
     * che comporranno il vettore dati.
     */
    public Tuple(int size) {
        this.tuple = new Item[size];
    }

    /**
     * Rileva la dimensionalità dello spazio descritto da questo vettore.
     *
     * @return Il numero totale di feature (lunghezza vettoriale) incapsulate.
     */
    public int getLength() {
        return tuple.length;
    }

    /**
     * Estrae la singola unità informativa (misurazione) situata a una 
     * specifica coordinata spaziale della tupla.
     *
     * @param i La coordinata spaziale (zero-based) della feature bersaglio.
     * @return L'istanza di {@link Item} posizionata all'indice richiesto.
     * @throws IndexOutOfBoundsException Qualora la coordinata {@code i} vìoli 
     * i confini di dimensionalità del vettore ({@code i < 0 || i >= getLength()}).
     */
    public Item get(int i) {
        if (i < 0 || i >= tuple.length) {
            throw new IndexOutOfBoundsException("Indice della tupla non valido: " + i + ", dimensione: " + tuple.length);
        }
        return tuple[i];
    }

    /**
     * Inietta una misurazione all'interno del vettore dati in corrispondenza di 
     * una coordinata esatta, popolando dinamicamente la struttura.
     *
     * @param c L'entità ({@link Item}) da allocare.
     * @param i La coordinata spaziale in cui fissare la misurazione.
     * @throws IndexOutOfBoundsException Qualora la coordinata {@code i} vìoli 
     * i confini di dimensionalità del vettore ({@code i < 0 || i >= getLength()}). 
     */
    public void add(Item c, int i) {
        if (i < 0 || i >= tuple.length) {
            throw new IndexOutOfBoundsException("Indice della tupla non valido: " + i + ", dimensione: " + tuple.length);
        }
        tuple[i] = c;
    }

    /**
     * Calcola la dissimilarità spaziale globale (distanza metrica) tra il 
     * vettore corrente e un'altra osservazione.
     * <p>
     * L'algoritmo aggrega linearmente le distanze parziali rilevate su ciascuna 
     * dimensione (feature). La logica risolutiva per il calcolo della singola 
     * distanza monodimensionale è demandata al polimorfismo del metodo 
     * {@code distance()} di ogni specifico item.
     *
     * @param obj Il vettore di raffronto (tupla) su cui proiettare il calcolo della distanza.
     * @return La metrica scalare (double) che quantifica la divergenza spaziale globale.
     * @throws IllegalArgumentException Qualora le due tuple presentino dimensionalità 
     * discordanti, rendendo matematicamente impossibile il calcolo spaziale.
     */
    public double getDistance(Tuple obj) {

        if (this.getLength() != obj.getLength()) {
            throw new IllegalArgumentException("Le tuple non hanno la stessa dimensione: " +
                                                this.getLength() + " vs " + obj.getLength());
        }
        double distance = 0.0;
        for (int i = 0; i < getLength(); i++) {
            distance += this.get(i).distance(obj.get(i).getValue());
        }
        return distance;
    }

    /**
     * Misura la dissimilarità spaziale media tra il vettore corrente e un 
     * intero sottoinsieme (cluster) di osservazioni.
     * <p>
     * Questa funzione agisce come una metrica di centralità o di coesione, quantificando 
     * lo scostamento medio della tupla rispetto a un raggruppamento target all'interno del dataset.
     *
     * @param data L'istanza del repository ({@link Data}) che funge da contesto di riferimento globale.
     * @param clusteredData L'insieme (Set) di coordinate (indici) che identificano le osservazioni costituenti il cluster.
     * @return Il valore della distanza vettoriale media. Restituisce 0.0 in caso di cluster vuoto.
     * @throws IllegalArgumentException Qualora il puntatore al dataset ({@code data}) 
     * o al cluster ({@code clusteredData}) risultino non allocati ({@code null}).
     */
    public double avgDistance(Data data, Set<Integer> clusteredData) {
        
        double sumD = 0.0;
        if (data == null) {
            throw new IllegalArgumentException("Il dataset (data) non può essere nullo.");
        }
        if (clusteredData == null) {
             throw new IllegalArgumentException("L'insieme degli indici (clusteredData) non può essere nullo.");
        }
        if (clusteredData.isEmpty()) {
            return 0;
        }

        for (int index : clusteredData) {
            double d = getDistance(data.getItemSet(index));
            sumD += d;
        }
        
        return sumD / clusteredData.size();
    }
}