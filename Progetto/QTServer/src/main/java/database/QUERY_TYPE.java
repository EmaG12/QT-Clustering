package database;

/**
 * Definisce i costrutti di aggregazione SQL supportati per la profilazione dei dati.
 * Specifica gli operatori necessari per determinare i confini dei domini numerici.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public enum QUERY_TYPE {
    /** Operatore per il recupero del valore minimo. */
    MIN,
    
    /** Operatore per il recupero del valore massimo. */
    MAX
}