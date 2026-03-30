package mining;

import data.Data;
import data.Tuple;
import data.EmptyDatasetException;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Orchestratore dell'algoritmo Quality Threshold (QT) per l'identificazione di cluster omogenei.
 * <p>
 * Il processo estrae iterativamente raggruppamenti la cui coesione interna è garantita da un 
 * raggio di prossimità predefinito. L'algoritmo seleziona a ogni passo la migliore coalizione 
 * di punti non ancora mappati, assicurando che ogni cluster soddisfi i requisiti qualitativi 
 * imposti dalla metrica spaziale.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class QTMiner {

    /** Il set di risultati che raccoglie la struttura dei cluster individuata. */
    private ClusterSet C;

    /** Il vincolo di prossimità spaziale che definisce il raggio massimo di ogni cluster. */
    private double radius;

    /**
     * Inizializza il motore di mining configurando la soglia di tolleranza spaziale.
     *
     * @param radius Il raggio di inclusione per la formazione dei cluster.
     */
    public QTMiner(double radius) {
        this.radius = radius;
        this.C = new ClusterSet();
    }

    /**
     * Ripristina lo stato di un'elaborazione precedente caricando un ClusterSet serializzato.
     * Accede al filesystem per de-serializzare il grafo dei cluster e ricostruire 
     * l'attributo di output C.
     *
     * @param fileName Percorso e nome del file sorgente.
     * @throws FileNotFoundException Qualora il puntatore al file non sia valido.
     * @throws IOException In caso di anomalie nel flusso di lettura dei dati.
     * @throws ClassNotFoundException Qualora il tipo di oggetto letto diverga dal classpath corrente.
     */
    public QTMiner(String fileName) throws FileNotFoundException, IOException, ClassNotFoundException {
        try (FileInputStream inFile = new FileInputStream(fileName);
             ObjectInputStream inStream = new ObjectInputStream(inFile)) {
            this.C = (ClusterSet) inStream.readObject();
        }
    }

    /**
     * Recupera la collezione di cluster generata o caricata.
     * @return L'istanza corrente di {@link ClusterSet}.
     */
    public ClusterSet getC(){
        return C;
    }

    /**
     * Rende persistente l'attuale stato del ClusterSet archiviandolo su file.
     * Utilizza la serializzazione nativa di Java per memorizzare la struttura 
     * informativa dei cluster scoperti.
     *
     * @param fileName Percorso e nome del file di destinazione.
     * @throws FileNotFoundException Se la posizione non è accessibile in scrittura.
     * @throws IOException In caso di errori durante il processo di output.
     */
    public void salva(String fileName) throws FileNotFoundException, IOException {
        try (FileOutputStream outFile = new FileOutputStream(fileName);
             ObjectOutputStream outStream = new ObjectOutputStream(outFile)) {
            outStream.writeObject(this.C);
        }
    }

    /**
     * Esegue il core logico del clustering QT sull'insieme di osservazioni fornito.
     * Il processo continua fino alla completa saturazione del dataset (esaurimento tuple).
     *
     * @param data Il corpus di dati da analizzare.
     * @return Il numero complessivo di unità clusterizzate identificate.
     * @throws ClusteringRadiusException Se l'ampiezza del raggio annulla la capacità discriminante.
     * @throws EmptyDatasetException Se il dataset fornito non contiene record elaborabili.
     */
    public int compute(Data data) throws ClusteringRadiusException, EmptyDatasetException {
        
        if (data.getNumberOfExamples() == 0) {
            throw new EmptyDatasetException("Impossibile eseguire il clustering su un set di dati vuoto.");
        }
        
        int numClusters = 0;
        int numExamples = data.getNumberOfExamples();
        boolean[] isClustered = new boolean[numExamples];
        int countClustered = 0;

        while (countClustered != numExamples) {
            Cluster bestCluster = buildCandidateCluster(data, isClustered);
            C.add(bestCluster);
            numClusters++;

            for (int id : bestCluster) {
                if(!isClustered[id]){
                    isClustered[id] = true;
                    countClustered++;
                }
            }
        }
        
        if (numClusters == 1) {
            throw new ClusteringRadiusException("Il raggio è troppo grande e ha raggruppato tutti i " + data.getNumberOfExamples() + " elementi in un unico cluster.");
        }
        
        return numClusters;
    }

    /**
     * Analizza lo spazio dei dati residui per identificare il miglior cluster candidato.
     * Esplora sistematicamente ogni possibile centroide per massimizzare la popolosità 
     * dei raggruppamenti nel rispetto del raggio definito.
     *
     * @param data Il dataset globale.
     * @param isClustered Maschera di bit/boolean per l'identificazione degli elementi già allocati.
     * @return L'aggregazione (cluster) più densa individuata nell'iterazione corrente.
     */
    private Cluster buildCandidateCluster(Data data, boolean[] isClustered) {
        Cluster bestCluster = null;

        for (int i = 0; i < data.getNumberOfExamples(); i++) {
            if (!isClustered[i]) {
                Tuple centroid = data.getItemSet(i);
                Cluster currentCluster = new Cluster(centroid);

                for (int j = 0; j < data.getNumberOfExamples(); j++) {
                    if (!isClustered[j]) {
                        double distance = centroid.getDistance(data.getItemSet(j));
                        if (distance <= this.radius) {
                            currentCluster.addData(j);
                        }
                    }
                }
                
                if (bestCluster == null || currentCluster.getSize() > bestCluster.getSize()) {
                    bestCluster = currentCluster;
                }
            }
        }
        return bestCluster;
    }
}
