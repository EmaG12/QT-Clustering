package database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import database.TableSchema.Column;

/**
 * Modella l'insieme di transazioni collezionate in una tabella di un database.
 * Fornisce metodi per eseguire query e recuperare dati.
 * 
 * @author Professoressa Annalisa Appice
 */
public class TableData {

	/** Oggetto per la gestione della connessione al database. */
    private final DbAccess db;

    /**
     * Costruttore che associa questa istanza a una connessione al database.
     * @param db L'oggetto {@link DbAccess} che gestisce la connessione.
     */
    public TableData(DbAccess db) {
        this.db = db;
    }

    /**
     * Esegue una query per estrarre le righe (transazioni) distinte da una tabella.
     *
     * @param table Il nome della tabella da cui leggere i dati.
     * @return Una lista di oggetti {@link Example}, dove ogni oggetto rappresenta una riga unica.
     * @throws SQLException Se si verifica un errore SQL durante l'esecuzione della query.
     * @throws EmptySetException Se la tabella risulta vuota.
     */
    public List<Example> getDistinctTransazioni(String table) throws SQLException, EmptySetException {
        LinkedList<Example> transSet = new LinkedList<>();
        Statement statement;
        TableSchema tSchema = new TableSchema(db, table);

        String query = "select distinct ";
        for (int i = 0; i < tSchema.getNumberOfAttributes(); i++) {
            Column c = tSchema.getColumn(i);
            if (i > 0)
                query += ",";
            query += c.getColumnName();
        }
        if (tSchema.getNumberOfAttributes() == 0)
            throw new SQLException("La tabella non ha attributi.");
        query += (" FROM " + table);

        statement = db.getConnection().createStatement();
        ResultSet rs = statement.executeQuery(query);
        boolean empty = true;
        while (rs.next()) {
            empty = false;
            Example currentTuple = new Example();
            for (int i = 0; i < tSchema.getNumberOfAttributes(); i++)
                if (tSchema.getColumn(i).isNumber())
                    currentTuple.add(rs.getDouble(i + 1));
                else
                    currentTuple.add(rs.getString(i + 1));
            transSet.add(currentTuple);
        }
        rs.close();
        statement.close();
        if (empty) throw new EmptySetException("Nessuna transazione trovata nella tabella '" + table + "'.");

        return transSet;
    }

    /**
     * Esegue una query per ottenere i valori distinti di una specifica colonna,
     * restituendoli in ordine naturale.
     *
     * @param table Il nome della tabella.
     * @param column L'oggetto {@link Column} che descrive la colonna di interesse.
     * @return Un {@link Set} ordinato contenente i valori unici della colonna.
     * @throws SQLException Se si verifica un errore SQL durante l'esecuzione della query.
     */
    public Set<Object> getDistinctColumnValues(String table, Column column) throws SQLException {
        Set<Object> valueSet = new TreeSet<>();
        Statement statement;

        String query = "select distinct " + column.getColumnName() + " FROM " + table + " ORDER BY " + column.getColumnName();

        statement = db.getConnection().createStatement();
        ResultSet rs = statement.executeQuery(query);
        while (rs.next()) {
            if (column.isNumber())
                valueSet.add(rs.getDouble(1));
            else
                valueSet.add(rs.getString(1));
        }
        rs.close();
        statement.close();

        return valueSet;
    }

    /**
     * Esegue una query di aggregazione (MIN o MAX) su una colonna.
     *
     * @param table Il nome della tabella.
     * @param column La colonna su cui applicare la funzione di aggregazione.
     * @param aggregate L'operatore di aggregazione ({@link QUERY_TYPE#MIN} o {@link QUERY_TYPE#MAX}).
     * @return L'oggetto che rappresenta il risultato dell'aggregazione.
     * @throws SQLException Se si verifica un errore SQL durante l'esecuzione della query.
     * @throws NoValueException Se la query non restituisce alcun valore.
     */
    public Object getAggregateColumnValue(String table, Column column, QUERY_TYPE aggregate) throws SQLException, NoValueException {
        Statement statement;
        new TableSchema(db, table); 
        
        Object value = null;
        String aggregateOp ="  ";
        
        String query="select ";
        
		if(aggregate==QUERY_TYPE.MAX)
			aggregateOp+="max";
		else
			aggregateOp+="min";
        
		query+=aggregateOp+"("+column.getColumnName()+ ") FROM "+table;

  
        statement = db.getConnection().createStatement();
        ResultSet rs = statement.executeQuery(query);

        if (rs.next()) {
            if (column.isNumber())
                value = rs.getDouble(1);
            else
                value = rs.getString(1);
        }

        rs.close();
        statement.close();

        if (value == null)
            throw new NoValueException("Nessun valore " + aggregateOp + " trovato per la colonna " + column.getColumnName());
        return value;
    }
}
