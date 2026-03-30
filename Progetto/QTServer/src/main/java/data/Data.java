package data;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import database.DbAccess;
import database.EmptySetException;
import database.Example;
import database.NoValueException;
import database.QUERY_TYPE;
import database.TableData;
import database.TableSchema;
import database.TableSchema.Column;

/**
 * Incapsula l'astrazione di un Dataset, modellando strutturalmente un corpus di 
 * osservazioni (transazioni) e il loro relativo schema semantico. 
 * <p>
 * Agendo come un repository in-memory, questa classe orchestra il caricamento 
 * dei dati da una base dati relazionale per alimentare i successivi processi 
 * di analisi e data mining. Le sue responsabilità architetturali includono:
 * <ul>
 * <li>Mantenere e gestire la collezione di record estratti (spazio delle tuple).</li>
 * <li>Ricostruire e preservare il dizionario dei metadati (schema delle feature) a partire dalla sorgente SQL.</li>
 * <li>Esporre interfacce di accesso per il retrieving scalare, vettoriale (tuple) e strutturale.</li>
 * </ul>
 * La classe implementa Serializable per supportare logiche di persistenza o trasmissione di rete.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class Data implements Serializable {
    
    private static long serialVersionUID = 1L;

    /**
     * Il corpus di dati vero e proprio. Una collezione strutturata di {@link Example}, 
     * dove ogni elemento rappresenta un singolo record o una transazione discreta 
     * nel dominio di analisi.
     */
    private List<Example> data;

    /**
     * La cardinalità del dataset, ovvero il numero totale di istanze (righe) caricate in memoria.
     */
    private int numberOfExamples;

    /**
     * Il dizionario dei metadati che definisce la topologia del dataset. 
     * Una lista ordinata di {@link Attribute} che mappa in modo biunivoco le colonne 
     * della sorgente relazionale.
     */
    private List<Attribute> attributeSet = new LinkedList<>();

    /**
     * Instanzia e popola il repository dati attraverso un'operazione di data ingestion 
     * da un database relazionale.
     * <p>
     * Il costruttore funge da orchestratore per le fasi di estrazione e profilazione:
     * 1. Stabilisce il binding con il DB e acquisisce lo schema logico e i dati raw.
     * 2. Isola e memorizza le transazioni univoche.
     * 3. Scansiona la struttura per mappare dinamicamente ogni colonna nel corrispondente {@link Attribute}.
     * 4. Per le metriche numeriche, istanzia feature continue ({@link ContinuousAttribute}) profilandone il dominio (MIN e MAX).
     * 5. Per le metriche categoriche, istanzia feature discrete ({@link DiscreteAttribute}) estraendone l'insieme dei valori unici.
     *
     * @param db Il driver di accesso ({@link DbAccess}) configurato per il retrieving dei dati.
     * @param tableName Il nome dell'entità relazionale (tabella) da cui eseguire il fetch.
     * @throws SQLException Qualora la comunicazione con il layer di persistenza (database) dovesse fallire.
     * @throws EmptySetException Qualora la query di estrazione restituisca un result set vuoto.
     * @throws NoValueException Qualora la profilazione di una feature continua fallisca (impossibile determinare gli estremi MIN/MAX).
     */
    public Data(DbAccess db, String tableName) throws SQLException, EmptySetException, NoValueException {
        TableData tableData = new TableData(db);
        TableSchema tableSchema = new TableSchema(db, tableName);
        
        this.data = tableData.getDistinctTransazioni(tableName);
        this.numberOfExamples = this.data.size();
        
        for (int i = 0; i < tableSchema.getNumberOfAttributes(); i++) {
            Column column = tableSchema.getColumn(i);
            if (column.isNumber()) {
                // Attributo Continuo
                double min = (double) tableData.getAggregateColumnValue(tableName, column, QUERY_TYPE.MIN);
                double max = (double) tableData.getAggregateColumnValue(tableName, column, QUERY_TYPE.MAX);
                attributeSet.add(new ContinuousAttribute(column.getColumnName(), i, min, max));
            } else {
                // Attributo Discreto
                Set<Object> distinctValues = tableData.getDistinctColumnValues(tableName, column);
                String[] domain = distinctValues.toArray(new String[0]);
                attributeSet.add(new DiscreteAttribute(column.getColumnName(), i, domain));
            }
        }
    }

    /**
     * Estrae la cardinalità delle osservazioni presenti nel repository.
     *
     * @return Il conteggio totale delle transazioni incapsulate.
     */
    public int getNumberOfExamples() {
        return numberOfExamples;
    }

    /**
     * Rileva la dimensionalità dello schema dati, ovvero il numero di feature 
     * (colonne) estratte dalla sorgente.
     *
     * @return Il totale degli attributi modellati.
     */
    public int getNumberOfAttributes() {
        return attributeSet.size();
    }

    /**
     * Fornisce una vista (snapshot) dello schema descrittivo del dataset.
     *
     * @return Una copia difensiva della lista di {@code Attribute}. Qualsiasi mutazione 
     * apportata a questa lista esterna non comprometterà l'immutabilità dello stato interno.
     */
    public List<Attribute> getAttributeSchema() {
        return new LinkedList<>(attributeSet);
    }

    /**
     * Esegue un accesso posizionale mirato per recuperare la misurazione contenuta 
     * in una specifica coordinata (cella) della matrice dati.
     *
     * @param exampleIndex L'indice zero-based della riga (transazione) target.
     * @param attributeIndex L'indice zero-based della colonna (feature) target.
     * @return L'oggetto incapsulato in quella specifica intersezione.
     */
    public Object getValue(int exampleIndex, int attributeIndex) {
        return data.get(exampleIndex).get(attributeIndex);
    }

    /**
     * Trasforma una riga grezza (record) del dataset in una proiezione strutturata 
     * di tipo {@link Tuple}.
     * <p>
     * Questo processo converte i valori primitivi di una transazione in una sequenza 
     * coerente di {@link Item}. Il mapping avviene in runtime: a seconda della topologia 
     * definita nello schema, viene generato dinamicamente un {@link DiscreteItem} o 
     * un {@link ContinuousItem}, associando indissolubilmente il dato al suo descrittore.
     *
     * @param index L'indice spaziale della transazione da serializzare in tupla.
     * @return Il vettore strutturato ({@link Tuple}) rappresentante la riga interrogata.
     */
    public Tuple getItemSet(int index) {
        Tuple tuple = new Tuple(attributeSet.size());
        Example example = data.get(index);

        for (int i = 0; i < attributeSet.size(); i++) {
            Attribute attribute = attributeSet.get(i);
            Object value = example.get(i);
            
            if (attribute instanceof DiscreteAttribute) {
                tuple.add(new DiscreteItem((DiscreteAttribute) attribute, (String) value), i);
            } else if (attribute instanceof ContinuousAttribute) {
                double doubleValue = ((Number) value).doubleValue();
                tuple.add(new ContinuousItem((ContinuousAttribute) attribute, doubleValue), i);
            }
        }
        return tuple;
    }
    
    /**
     * Genera un dump testuale formattato dell'intero repository dati.
     * La proiezione inizia con un'intestazione recante la topologia dello schema 
     * (nomi delle feature), seguita dall'elenco enumerato e sequenziale di tutte 
     * le transazioni memorizzate.
     *
     * @return Una stringa human-readable che ispeziona il contenuto del dataset.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Aggiunge l'intestazione
        for (int i = 0; i < attributeSet.size(); i++) {
            sb.append(attributeSet.get(i).getName());
            if (i < attributeSet.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("\n");

        // Aggiunge le righe di dati
        for (int i = 0; i < numberOfExamples; i++) {
            sb.append(i + 1).append(": ").append(data.get(i).toString()).append("\n");
        }
        return sb.toString();
    }
}