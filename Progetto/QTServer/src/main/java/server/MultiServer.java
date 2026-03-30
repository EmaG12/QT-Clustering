package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Modella il server principale, responsabile di accettare connessioni dai client
 * in un ambiente multi-threaded.
 * <p>
 * Il suo compito è mettersi in ascolto su una porta TCP specifica e, per ogni
 * nuova connessione in entrata, istanziare un thread dedicato {@link ServerOneClient}
 * che gestirà l'intera sessione di comunicazione con quel client.
 * Questo design permette al server di servire più client contemporaneamente.
 */
public class MultiServer {

	/**
     * La porta di rete su cui il server si mette in ascolto per le connessioni in entrata.
     */
    private int PORT;

    /**
     * Costruttore di classe. Inizializza la porta e invoca il metodo {@link #run()}
     * per avviare il server.
     *
     * @param port La porta su cui il server accetterà le connessioni.
     */
    public MultiServer(int port) { 
        this.PORT = port;
        run();
    }

    /**
     * Contiene il ciclo di vita principale del server.
     * Apre un {@link ServerSocket} sulla porta configurata ed entra in un ciclo
     * infinito in cui attende e accetta nuove connessioni. Ogni connessione
     * viene delegata a un nuovo thread {@code ServerOneClient}.
     */
    private void run() { 
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("MultiServer in esecuzione, in attesa di connessioni sulla porta " + PORT + "...");
            while (true) {
                try {
                    Socket socket = serverSocket.accept();
                    System.out.println("Connessione accettata da: " + socket.getInetAddress());
                    new ServerOneClient(socket);
                } catch (IOException e) {
                    //System.err.println("Errore durante l'accettazione della connessione: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Impossibile avviare il server sulla porta " + PORT + ": " + e.getMessage());
        }
    }

    /**
     * Il metodo main per avviare il server.
     * Istanzia un oggetto di tipo {@code MultiServer} sulla porta 8080.
     *
     * @param args Argomenti della riga di comando (non utilizzati).
     */
    public static void main(String[] args) { 
        int defaultPort = 8080; 
        new MultiServer(defaultPort);
    }
}
