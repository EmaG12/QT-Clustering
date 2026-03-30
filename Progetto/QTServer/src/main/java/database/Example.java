package database;

import java.util.ArrayList;
import java.util.List;

/**
 * Modella una singola riga (o tupla) di un result set del database.
 * Funziona come un contenitore generico per i valori dei campi di una riga,
 * mantenendo l'ordine originale.
 * 
 * @author Professoressa Annalisa Appice
 */
public class Example implements Comparable<Example> {
    
    /**
     * Lista di oggetti che rappresentano i valori della tupla.
     */
    private List<Object> example = new ArrayList<Object>();

    /**
     * Aggiunge un valore (campo) alla tupla.
     * @param o L'oggetto da aggiungere alla lista dei valori.
     */
    public void add(Object o) {
        example.add(o);
    }

    /**
     * Restituisce il valore del campo all'indice specificato.
     * @param i L'indice posizionale del valore da recuperare.
     * @return L'oggetto valore all'indice dato.
     */
    public Object get(int i) {
        return example.get(i);
    }

    /**
     * Confronta questo Example (transazione) con un altro per l'ordinamento.
     * Il confronto avviene confrontando, campo per campo, gli attributi presenti.
     *
     * @param ex L'Example da confrontare.
     * @return Un intero negativo, zero o positivo se questo oggetto è, rispettivamente,
     * minore, uguale o maggiore di quello specificato.
     */
    @Override
    public int compareTo(Example ex) {
		int i=0;
		for(Object o:ex.example){
			if(!o.equals(this.example.get(i)))
				return ((Comparable)o).compareTo(example.get(i));
			i++;
		}
		return 0;
    }

    /**
     * Fornisce una rappresentazione testuale della tupla.
     * @return Una stringa contenente i valori di tutti i campi, separati da spazi.
     */
    @Override
    public String toString() {
        String str = "";
        for (Object o : example)
            str += o.toString() + " ";
        return str;
    }
}
