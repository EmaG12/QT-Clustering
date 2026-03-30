package data;

import java.util.Iterator;
import java.util.TreeSet;
import java.io.Serializable;

/**
 * Specializza l'astrazione strutturale di base modellando una feature a dominio discreto (categoriale).
 * <p>
 * Questa entità estende {@link Attribute} per gestire un vocabolario finito di stati testuali.
 * Sfruttando internamente l'architettura di un {@link TreeSet}, la classe garantisce 
 * intrinsecamente la deduplicazione dei dati in ingresso e impone un rigoroso ordinamento 
 * naturale (lessicografico) del dominio spaziale. L'implementazione dell'interfaccia 
 * {@link Iterable} espone nativamente il dizionario per agevolare le operazioni 
 * di scansione e analisi algoritmica.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class DiscreteAttribute extends Attribute implements Iterable<String>, Serializable {

    private static long serialVersionUID = 1L;
    
    /**
     * Il dizionario interno che circoscrive lo spettro dei valori ammessi per la feature.
     * Strutturato come albero bilanciato (TreeSet) per forzare l'unicità delle categorie 
     * e mantenerne stabilmente l'ordinamento.
     */
    private TreeSet<String> values;

    /**
     * Istanzia una nuova feature categoriale, ancorando la sua identità semantica 
     * a un dominio chiuso di categorie. In fase di costruzione, l'elenco di input 
     * viene scansionato e indicizzato, collassando automaticamente le ridondanze (duplicati).
     *
     * @param name L'identificativo lessicale (etichetta) della feature.
     * @param index La coordinata numerica posizionale nello schema dati.
     * @param values L'insieme dei dati raw che definisce l'alfabeto dei valori possibili.
     */
    public DiscreteAttribute(String name, int index, String[] values) {
        super(name, index);
        this.values = new TreeSet<>();
        
        for(String value : values) 
            this.values.add(value);
    }

    /**
     * Calcola la cardinalità dello spazio campionario, ovvero il numero esatto 
     * di categorie uniche (stati mutuamente esclusivi) modellate dall'attributo.
     *
     * @return La dimensione effettiva del dominio discreto.
     */
    public int getNumberOfDistinctValues() {
        return values.size();
    }

    /**
     * Espone un cursore sequenziale (iteratore) per navigare l'intero dizionario 
     * dei valori ammessi, rispettando il rigoroso ordine lessicografico imposto 
     * dalla struttura ad albero sottostante.
     *
     * @return Un {@link Iterator} per la scansione del dominio testuale.
     */
    @Override
    public Iterator<String> iterator() {
        return values.iterator();
    }
}