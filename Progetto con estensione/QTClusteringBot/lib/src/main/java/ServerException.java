/**
 * Segnala un'anomalia riscontrata dal server durante la gestione di una richiesta
 * inoltrata dal client. Generando questa eccezione lato client a seguito di una
 * risposta di errore, è possibile isolare, intercettare e gestire in modo mirato 
 * i malfunzionamenti che hanno origine nel backend.
 * * @author Emanuele Grieco, Nicola Facilla, Gabriele Di Liso
 */
public class ServerException extends Exception {
	
    private static final long serialVersionUID = 1L;

    /**
     * Inizializza l'eccezione incapsulando il resoconto dell'errore restituito dal server.
     * Il testo fornito funge da chiave di lettura per l'anomalia, offrendo una 
     * descrizione intellegibile fondamentale per le operazioni di debugging e logging.
     *
     * @param message La stringa descrittiva dell'errore, conservata internamente
     * e accessibile in un secondo momento invocando il metodo {@link #getMessage()}.
     */
    public ServerException(String message) {
        super(message);
    }
}