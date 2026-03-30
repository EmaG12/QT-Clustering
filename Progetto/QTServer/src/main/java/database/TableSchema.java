package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Modella lo schema di una tabella del database, ottenendone la struttura
 * tramite i metadati JDBC.
 * <p>
 * La classe si connette al database per leggere i nomi e i tipi delle colonne,
 * mappando i tipi SQL in categorie semplificate ("string" o "number").
 * 
 * @author Professoressa Annalisa Appice
 */
public class TableSchema {

    /**
     * Oggetto per l'accesso al database.
     */
    private final DbAccess db;

    /**
     * Classe interna che modella una singola colonna dello schema di una tabella.
     */
    public class Column {
        /**
         * Nome della colonna.
         */
        private final String name;
        /**
         * Tipo di dato della colonna, mappato su "string" o "number".
         */
        private final String type;

        /**
         * Costruttore della colonna.
         * @param name Nome della colonna.
         * @param type Tipo della colonna.
         */
        Column(String name, String type) {
            this.name = name;
            this.type = type;
        }

        /**
         * Restituisce il nome della colonna.
         * @return Il nome della colonna.
         */
        public String getColumnName() {
            return name;
        }

        /**
         * Verifica se il tipo della colonna è numerico.
         * @return true se la colonna è di tipo "number", false altrimenti.
         */
        public boolean isNumber() {
            return type.equals("number");
        }

        /**
         * Restituisce una rappresentazione testuale della colonna.
         * @return Stringa nel formato "nome:tipo".
         */
        @Override
        public String toString() {
            return name + ":" + type;
        }
    }
    
    /**
     * Lista delle colonne che compongono lo schema della tabella.
     */
     private final List<Column> tableSchema = new ArrayList<>();

    /**
     * Costruisce lo schema di una tabella interrogando i metadati dal database.
     * @param db Oggetto {@link DbAccess} per ottenere la connessione.
     * @param tableName Nome della tabella di cui derivare lo schema.
     * @throws SQLException Se si verifica un errore durante l'accesso ai metadati.
     */
    public TableSchema(DbAccess db, String tableName) throws SQLException {
        this.db = db;
        HashMap<String, String> mapSQL_JAVATypes = new HashMap<>();
        mapSQL_JAVATypes.put("CHAR", "string");
        mapSQL_JAVATypes.put("VARCHAR", "string");
        mapSQL_JAVATypes.put("LONGVARCHAR", "string");
        mapSQL_JAVATypes.put("BIT", "string");
        mapSQL_JAVATypes.put("SMALLINT", "number");
        mapSQL_JAVATypes.put("TINYINT", "number");
        mapSQL_JAVATypes.put("INT", "number");
        mapSQL_JAVATypes.put("BIGINT", "number");
        mapSQL_JAVATypes.put("FLOAT", "number");
        mapSQL_JAVATypes.put("DOUBLE", "number");
        mapSQL_JAVATypes.put("DECIMAL", "number");
        mapSQL_JAVATypes.put("NUMERIC", "number");
        mapSQL_JAVATypes.put("INTEGER", "number");

        Connection con = this.db.getConnection();
        DatabaseMetaData meta = con.getMetaData();
        ResultSet res = meta.getColumns(null, null, tableName, null);

        while (res.next()) {
            if (mapSQL_JAVATypes.containsKey(res.getString("TYPE_NAME").toUpperCase())) {
                tableSchema.add(new Column(
                    res.getString("COLUMN_NAME"),
                    mapSQL_JAVATypes.get(res.getString("TYPE_NAME").toUpperCase()))
                );
            }
        }
        res.close();
    }

    /**
     * Restituisce il numero di attributi (colonne) nello schema.
     * @return Il numero totale di colonne.
     */
    public int getNumberOfAttributes() {
        return tableSchema.size();
    }

    /**
     * Restituisce la colonna all'indice specificato.
     * @param index L'indice della colonna da recuperare.
     * @return L'oggetto Column corrispondente.
     */
    public Column getColumn(int index) {
        return tableSchema.get(index);
    }
}
