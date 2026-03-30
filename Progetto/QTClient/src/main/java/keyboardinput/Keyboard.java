package keyboardinput;

import java.io.*;
import java.util.*;

/**
 * Fornisce una utility class per l'acquisizione di input da tastiera (standard input)
 * in modo semplice e robusto.
 * <p>
 * La classe astrae la complessità della gestione degli stream di input, della tokenizzazione
 * delle stringhe e della gestione delle eccezioni di parsing. Offre un'interfaccia basata
 * su metodi statici, rendendola immediatamente utilizzabile senza la necessità di istanziare oggetti.
 * La logica di lettura è progettata per interpretare l'input come una sequenza di "token"
 * (parole) separati da delimitatori comuni (spazi, tab, a capo).
 * Include inoltre un meccanismo integrato per il conteggio e la segnalazione di errori di input.
 *
 * @author Lewis and Loftus
 */
public class Keyboard {

	// ************* Sezione Gestione Errori **************************

	/** Flag per abilitare o disabilitare la stampa dei messaggi di errore su `System.out`. */
	private static boolean printErrors = true;
	/** Contatore per tenere traccia del numero di errori di input riscontrati. */
	private static int errorCount = 0;

	/**
	 * Restituisce il numero totale di errori di input riscontrati dall'avvio
	 * dell'applicazione o dall'ultima invocazione del metodo {@link #resetErrorCount(int)}.
	 *
	 * @return Il conteggio cumulativo degli errori di input.
	 */
	public static int getErrorCount() {
		return errorCount;
	}

	/**
	 * Azzera il contatore degli errori di input, riportandolo a zero.
	 *
	 * @param count Questo parametro è attualmente ignorato.
	 */
	public static void resetErrorCount(int count) {
		errorCount = 0;
	}

	/**
	 * Verifica se la stampa dei messaggi di errore sulla console è attualmente abilitata.
	 *
	 * @return {@code true} se i messaggi di errore vengono stampati, {@code false} altrimenti.
	 */
	public static boolean getPrintErrors() {
		return printErrors;
	}

	/**
	 * Imposta la modalità di gestione degli errori, abilitando o disabilitando la
	 * stampa dei messaggi sulla console.
	 *
	 * @param flag Impostare a {@code true} per abilitare la stampa degli errori,
	 * {@code false} per disattivarla.
	 */
	public static void setPrintErrors(boolean flag) {
		printErrors = flag;
	}

	/**
	 * Metodo di utilità interno per la gestione centralizzata degli errori.
	 * Incrementa il contatore {@code errorCount} e, se {@code printErrors} è {@code true},
	 * stampa il messaggio di errore fornito su {@code System.out}.
	 *
	 * @param str Il messaggio di errore specifico da visualizzare.
	 */
	private static void error(String str) {
		errorCount++;
		if (printErrors)
			System.out.println(str);
	}

	// ************* Sezione Flusso di Input Tokenizzato ******************

	/** Buffer per l'ultimo token letto parzialmente (es. nel metodo readChar). */
	private static String current_token = null;
	/** Tokenizer per suddividere la linea di input in parole. */
	private static StringTokenizer reader;
	/** Stream di input primario collegato a System.in, bufferizzato per efficienza. */
	private static BufferedReader in = new BufferedReader(
			new InputStreamReader(System.in));

	/**
	 * Recupera il prossimo token disponibile dallo stream di input, saltando i delimitatori.
	 *
	 * @return Il prossimo token come stringa.
	 */
	private static String getNextToken() {
		return getNextToken(true);
	}

	/**
	 * Metodo core per l'estrazione dei token. Recupera il token successivo dallo
	 * stream di input, gestendo la logica di buffer e rilettura della linea.
	 *
	 * @param skip Se {@code true}, i token che sono delimitatori vengono saltati.
	 * Se {@code false}, anche i delimitatori vengono restituiti come token.
	 * @return Il prossimo token disponibile, o {@code null} in caso di fine dello stream.
	 */
	private static String getNextToken(boolean skip) {
		String token;
		if (current_token == null)
			token = getNextInputToken(skip);
		else {
			token = current_token;
			current_token = null;
		}
		return token;
	}

	/**
	 * Legge una nuova linea da {@code System.in} se il tokenizer corrente è esaurito
	 * e ne estrae il prossimo token.
	 *
	 * @param skip Indica se i delimitatori debbano essere ignorati.
	 * @return Il primo token della nuova linea, o {@code null} se lo stream termina.
	 */
	private static String getNextInputToken(boolean skip) {
		final String delimiters = " \t\n\r\f";
		String token = null;
		try {
			if (reader == null)
				reader = new StringTokenizer(in.readLine(), delimiters, true);

			while (token == null || ((delimiters.indexOf(token) >= 0) && skip)) {
				while (!reader.hasMoreTokens())
					reader = new StringTokenizer(in.readLine(), delimiters,
							true);
				token = reader.nextToken();
			}
		} catch (Exception exception) {
			token = null;
		}
		return token;
	}

	/**
	 * Controlla se sono presenti altri token sulla linea di input attualmente bufferizzata.
	 * Non provoca la lettura di una nuova linea se quella corrente è terminata.
	 *
	 * @return {@code true} se non ci sono più token nella linea corrente, {@code false} altrimenti.
	 */
	public static boolean endOfLine() {
		return !reader.hasMoreTokens();
	}

	// ************* Sezione di Lettura *********************************

	/**
	 * Legge tutti i caratteri rimanenti sulla linea di input corrente, inclusi
	 * spazi e delimitatori, e li restituisce come un'unica stringa.
	 *
	 * @return La stringa contenente il resto della linea, o {@code null} in caso di errore.
	 */
	public static String readString() {
		String str;
		try {
			str = getNextToken(false);
			while (!endOfLine()) {
				str = str + getNextToken(false);
			}
		} catch (Exception exception) {
			error("Error reading String data, null value returned.");
			str = null;
		}
		return str;
	}

	/**
	 * Legge il prossimo token (parola) dall'input, inteso come una sequenza di
	 * caratteri non delimitatori.
	 *
	 * @return La parola letta come stringa, o {@code null} in caso di errore.
	 */
	public static String readWord() {
		String token;
		try {
			token = getNextToken();
		} catch (Exception exception) {
			error("Error reading String data, null value returned.");
			token = null;
		}
		return token;
	}

	/**
	 * Legge un token e lo interpreta come un valore booleano.
	 * Il confronto è case-insensitive. "true" viene convertito in {@code true},
	 * qualsiasi altra stringa (incluso "false") in {@code false}.
	 *
	 * @return {@code true} se l'input è "true", {@code false} altrimenti o in caso di errore.
	 */
	public static boolean readBoolean() {
		String token = getNextToken();
		boolean bool;
		try {
			if (token.toLowerCase().equals("true"))
				bool = true;
			else if (token.toLowerCase().equals("false"))
				bool = false;
			else {
				error("Error reading boolean data, false value returned.");
				bool = false;
			}
		} catch (Exception exception) {
			error("Error reading boolean data, false value returned.");
			bool = false;
		}
		return bool;
	}

	/**
	 * Legge il prossimo carattere dallo stream di input. Se il token letto
	 * contiene più di un carattere, solo il primo viene restituito e i restanti
	 * vengono bufferizzati per la chiamata successiva.
	 *
	 * @return Il carattere letto. In caso di errore, restituisce {@code Character.MIN_VALUE}.
	 */
	public static char readChar() {
		String token = getNextToken(false);
		char value;
		try {
			if (token.length() > 1) {
				current_token = token.substring(1, token.length());
			} else
				current_token = null;
			value = token.charAt(0);
		} catch (Exception exception) {
			error("Error reading char data, MIN_VALUE value returned.");
			value = Character.MIN_VALUE;
		}
		return value;
	}

	/**
	 * Legge un token e tenta di convertirlo in un intero a 32-bit (int).
	 *
	 * @return Il valore intero parsato. In caso di errore di formato
	 * ({@link NumberFormatException}), restituisce {@code Integer.MIN_VALUE}.
	 * @see Integer#parseInt(String)
	 */
	public static int readInt() {
		String token = getNextToken();
		int value;
		try {
			value = Integer.parseInt(token);
		} catch (Exception exception) {
			error("Error reading int data, MIN_VALUE value returned.");
			value = Integer.MIN_VALUE;
		}
		return value;
	}

	/**
	 * Legge un token e tenta di convertirlo in un intero a 64-bit (long).
	 *
	 * @return Il valore long parsato. In caso di errore di formato
	 * ({@link NumberFormatException}), restituisce {@code Long.MIN_VALUE}.
	 * @see Long#parseLong(String)
	 */
	public static long readLong() {
		String token = getNextToken();
		long value;
		try {
			value = Long.parseLong(token);
		} catch (Exception exception) {
			error("Error reading long data, MIN_VALUE value returned.");
			value = Long.MIN_VALUE;
		}
		return value;
	}

	/**
	 * Legge un token e tenta di convertirlo in un numero in virgola mobile
	 * a precisione singola (float).
	 *
	 * @return Il valore float parsato. In caso di errore di formato
	 * ({@link NumberFormatException}), restituisce {@code Float.NaN}.
	 * @see Float#parseFloat(String)
	 */
	public static float readFloat() {
		String token = getNextToken();
		float value;
		try {
			value = (new Float(token)).floatValue();
		} catch (Exception exception) {
			error("Error reading float data, NaN value returned.");
			value = Float.NaN;
		}
		return value;
	}

	/**
	 * Legge un token e tenta di convertirlo in un numero in virgola mobile
	 * a precisione doppia (double).
	 *
	 * @return Il valore double parsato. In caso di errore di formato
	 * ({@link NumberFormatException}), restituisce {@code Double.NaN}.
	 * @see Double#parseDouble(String)
	 */
	public static double readDouble() {
		String token = getNextToken();
		double value;
		try {
			value = (new Double(token)).doubleValue();
		} catch (Exception exception) {
			error("Error reading double data, NaN value returned.");
			value = Double.NaN;
		}
		return value;
	}
}
