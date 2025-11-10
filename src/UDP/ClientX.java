package UDP; 
import java.io.BufferedReader; // Importation pour lire les entrées de l'utilisateur 
import java.io.InputStreamReader; // Importation pour convertir l'entrée en flux lisible
import java.net.DatagramPacket; // Importation pour manipuler des paquets UDP
import java.net.DatagramSocket; // Importation pour créer une socket UDP
import java.net.InetAddress; // Importation pour gérer les adresses IP

public class ClientX { 
 
    private static volatile boolean running = true;

    public static void main(String[] args) throws Exception {
        // Création d'un BufferedReader pour lire les entrées utilisateur
        BufferedReader inFromUser = new BufferedReader(new InputStreamReader(System.in));

        DatagramSocket clientSocket = new DatagramSocket();

        // Récupération de l'adresse IP du serveur 
        InetAddress IPAddress = InetAddress.getByName("localhost");

        System.out.print("Entrez votre nom: ");
        String nom = inFromUser.readLine(); 
        System.out.println("Connecté au serveur !"); // Confirmation de connexion

        // Tableaux pour les données envoyées et reçues
        byte[] sendData = new byte[1024]; // Tableau pour les données à envoyer
        byte[] receiveData = new byte[1024]; // Tableau pour les données reçues

        // Préparation et envoi d'un message initial signalant que le client est connecté
        sendData = (nom + ": connected").getBytes(); // Conversion du message en tableau d'octets
        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, 1111); // Création du paquet UDP
        clientSocket.send(sendPacket); // Envoi du paquet

        
        // Création d'un thread pour recevoir les messages entrants en continu
        Thread receiveThread = new Thread(() -> {
            try {
                while (running) { // Boucle tant que le client est actif
                	
                  //receivePacket==>objet pour recevoir des données dans les communications
                	DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length); // Création d'un paquet pour recevoir des données
                    clientSocket.receive(receivePacket);
                    String response = new String(receivePacket.getData(), 0, receivePacket.getLength()); // Conversion des données reçues en chaîne de caractères
                    System.out.println(response);
                }
                
            } catch (Exception e) { // Gestion des exceptions
                if (running) { // Si l'application est encore active
                    System.out.println("Erreur de réception");
                }
            }
            
        });

        // Configuration du thread pour qu'il se termine automatiquement lorsque le programme principal s'arrête
        receiveThread.setDaemon(true);
        receiveThread.start(); // Démarrage du thread pour réception

        
        // Boucle pour gérer les messages envoyés par l'utilisateur
        while (true) {
            System.out.print(nom + " : "); 
            String message = inFromUser.readLine(); //yestana f entree mtee user 

            // Vérification si l'utilisateur veut quitter (commande "exit")
            if (message.equalsIgnoreCase("exit")) {
                // Préparer et envoyer un message de déconnexion
                sendData = (nom + ": exit").getBytes();
                sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, 1111);
                clientSocket.send(sendPacket); // Envoi du message de déconnexion
                System.out.println("Déconnexion du serveur..."); // Confirmation de la déconnexion
                running = false; // Arrêt du client
                break; 
            }
            
            // Préparer et envoyer le message utilisateur
            String messageAvecNom = nom + ": " + message; 
            sendData = messageAvecNom.getBytes(); // Conversion en tableau d'octets
            sendPacket = new DatagramPacket(sendData, sendData.length, IPAddress, 1111); // Création du paquet
            clientSocket.send(sendPacket); // Envoi du paquet
        }
        
        
        // Fermeture de la socket une fois que le client quitte
        clientSocket.close();
        System.exit(0); 
    }
}
