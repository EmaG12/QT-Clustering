import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketException;


import keyboardinput.Keyboard;

/**
 * Classe client che si interfaccia con un server per eseguire operazioni di clustering.
 * Gestisce la connessione al server, l'invio di richieste e la ricezione di risposte
 * tramite un'interfaccia a riga di comando.
 * 
 * @author Professoressa Appice Annalisa
 */
public class MainTest {

	/**
	 * Stream di output per inviare oggetti (richieste) al server.
	 */
	private ObjectOutputStream out;
	/**
	 * Stream di input per ricevere oggetti (risposte) dal server.
	 */
	private ObjectInputStream in ;

	/**
     * Costruisce un'istanza del client, stabilendo una connessione con il server
     * all'indirizzo IP e alla porta specificati. Inizializza gli stream di input e output.
     *
     * @param ip L'indirizzo IP del server a cui connettersi.
     * @param port La porta del server su cui ascoltare.
     * @throws IOException Se si verifica un errore di I/O durante la creazione del socket o degli stream.
     */
	public MainTest(String ip, int port) throws IOException{
		InetAddress addr = InetAddress.getByName(ip); //ip
		System.out.println("addr = " + addr);
		Socket socket = new Socket(addr, port); //Port
		System.out.println(socket);
		
		out = new ObjectOutputStream(socket.getOutputStream());
		in = new ObjectInputStream(socket.getInputStream());	; // stream con richieste del client
	}
	
	/**
     * Mostra un menu di opzioni all'utente e ne legge la scelta.
     * Le opzioni consentono di scegliere se caricare i cluster da un file
     * o i dati da un database.
     *
     * @return Il numero intero corrispondente alla scelta dell'utente (1 o 2).
     */
	private int menu(){
		int answer;
		
		do{
			System.out.println("(1) Load clusters from file");
			System.out.println("(2) Load data from db");
			System.out.print("(1/2):");
			answer=Keyboard.readInt();
		}
		while(answer<=0 || answer>2);
		return answer;
		
	}
	
	/**
     * Gestisce la richiesta di apprendimento dei cluster da un file salvato in precedenza.
     * Invia al server il nome della tabella e il raggio per il calcolo.
     *
     * @return Una stringa contenente i cluster calcolati dal server.
     * @throws SocketException Se si verifica un errore a livello del socket.
     * @throws ServerException Se il server restituisce un messaggio di errore.
     * @throws IOException Se si verifica un errore di I/O generico.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non viene trovata.
     */
	private String learningFromFile() throws SocketException,ServerException,IOException,ClassNotFoundException{
		out.writeObject(3);
		
		System.out.print("Table Name:");
		String tabName=Keyboard.readString();
		out.writeObject(tabName);
		double r=1.0;
		do{
			System.out.print("Radius:");
			r=Keyboard.readDouble();
		} while(r<=0);
		out.writeObject(r);
		String result = (String)in.readObject();
		if(result.equals("OK"))
			return (String)in.readObject();
		else throw new ServerException(result);
		
	}

	/**
     * Invia una richiesta al server per caricare i dati da una tabella del database.
     * L'utente deve specificare il nome della tabella.
     *
     * @throws SocketException Se si verifica un errore a livello del socket.
     * @throws ServerException Se il server restituisce un messaggio di errore.
     * @throws IOException Se si verifica un errore di I/O generico.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non viene trovata.
     */
	private void storeTableFromDb() throws SocketException,ServerException,IOException,ClassNotFoundException{
		out.writeObject(0);
		System.out.print("Table name:");
		String tabName=Keyboard.readString();
		out.writeObject(tabName);
		String result = (String)in.readObject();
		if(!result.equals("OK"))
			throw new ServerException(result);
		
	}

	/**
     * Invia una richiesta al server per eseguire l'algoritmo di clustering sui dati
     * precedentemente caricati dal database. L'utente deve specificare un raggio.
     *
     * @return Una stringa che rappresenta il cluster set calcolato.
     * @throws SocketException Se si verifica un errore a livello del socket.
     * @throws ServerException Se il server restituisce un messaggio di errore.
     * @throws IOException Se si verifica un errore di I/O generico.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non viene trovata.
     */
	private String learningFromDbTable() throws SocketException,ServerException,IOException,ClassNotFoundException{
		out.writeObject(1);
		double r=1.0;
		do{
			System.out.print("Radius:");
			r=Keyboard.readDouble();
		} while(r<=0);
		out.writeObject(r);
		String result = (String)in.readObject();
		if(result.equals("OK")){
			System.out.println("Number of Clusters:"+in.readObject());
			return (String)in.readObject();
		}
		else throw new ServerException(result);
		
		
	}
	
	/**
     * Invia una richiesta al server per salvare su file i cluster correntemente calcolati.
     *
     * @throws SocketException Se si verifica un errore a livello del socket.
     * @throws ServerException Se il server restituisce un messaggio di errore.
     * @throws IOException Se si verifica un errore di I/O generico.
     * @throws ClassNotFoundException Se la classe dell'oggetto ricevuto non viene trovata.
     */
	private void storeClusterInFile() throws SocketException,ServerException,IOException,ClassNotFoundException{
		out.writeObject(2);
		
		
		String result = (String)in.readObject();
		if(!result.equals("OK"))
			 throw new ServerException(result);
		
	}

	/**
     * Metodo principale che avvia l'applicazione client.
     * Legge l'indirizzo IP e la porta del server dagli argomenti a riga di comando,
     * stabilisce la connessione e gestisce il ciclo di interazione con l'utente.
     *
     * @param args Array di stringhe contenente gli argomenti a riga di comando.
     * args[0] deve essere l'indirizzo IP del server.
     * args[1] deve essere la porta del server.
     */
	public static void main(String[] args) {
		String ip=args[0];
		int port = Integer.parseInt(args[1]);
		MainTest main=null;
		try{
			main=new MainTest(ip,port);
		}
		catch (IOException e){
			System.out.println(e);
			return;
		}
		
		
		do{
			int menuAnswer=main.menu();
			switch(menuAnswer)
			{
				case 1:
					try {
						String kmeans=main.learningFromFile();
						System.out.println(kmeans);
					}
					catch (SocketException e) {
						System.out.println(e);
						return;
					}
					catch (FileNotFoundException e) {
						System.out.println(e);
						return ;
					} catch (IOException e) {
						System.out.println(e);
						return;
					} catch (ClassNotFoundException e) {
						System.out.println(e);
						return;
					}
					catch (ServerException e) {
						System.out.println(e.getMessage());
					}
					break;
				case 2: // learning from db
				
					while(true){
						try{
							main.storeTableFromDb();
							break; //esce fuori dal while
						}
						
						catch (SocketException e) {
							System.out.println(e);
							return;
						}
						catch (FileNotFoundException e) {
							System.out.println(e);
							return;
							
						} catch (IOException e) {
							System.out.println(e);
							return;
						} catch (ClassNotFoundException e) {
							System.out.println(e);
							return;
						}
						catch (ServerException e) {
							System.out.println(e.getMessage());
						}
					} //end while [viene fuori dal while con un db (in alternativa il programma termina)
						
					char answer='y';//itera per learning al variare di k
					do{
						try
						{
							String clusterSet=main.learningFromDbTable();
							System.out.println(clusterSet);
							
							main.storeClusterInFile();
									
						}
						catch (SocketException e) {
							System.out.println(e);
							return;
						}
						catch (FileNotFoundException e) {
							System.out.println(e);
							return;
						} 
						catch (ClassNotFoundException e) {
							System.out.println(e);
							return;
						}catch (IOException e) {
							System.out.println(e);
							return;
						}
						catch (ServerException e) {
							System.out.println(e.getMessage());
						}
						System.out.print("Would you repeat?(y/n)");
						answer=Keyboard.readChar();
					}
					while(Character.toLowerCase(answer)=='y');
					break; //fine case 2
					default:
					System.out.println("Invalid option!");
			}
			
			System.out.print("would you choose a new operation from menu?(y/n)");
			if(Keyboard.readChar()!='y')
				break;
			}
		while(true);
		}
	}