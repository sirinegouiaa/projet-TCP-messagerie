package UDP; // Déclaration du package contenant la classe

// Importation des classes nécessaires pour gérer les sockets UDP et les paquets de données
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.HashSet;
import java.util.Set;

// Classe principale pour gérer le serveur UDP
public class Server {
    // Déclaration de la socket serveur UDP
    private static DatagramSocket serverSocket;

    // Ensemble pour stocker les informations des clients connectés (adresse IP, port et nom)
    private static Set<ClientInfo> clientsConnectes = new HashSet<>(); 

    public static void main(String[] args) throws Exception {
        //socket serveur, écoute sur le port 1111 
        serverSocket = new DatagramSocket(1111);
        System.out.println("Serveur démarré sur le port 1111");

       
        while (true) { //todhmon l serveur mouch bech yekef baed mayji msg 
            byte[] receiveData = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length); // Paquet pour contenir les données reçues

            serverSocket.receive(receivePacket);

            // Extraction du message en tant que chaîne de caractères
            String message = new String(receivePacket.getData(), 0, receivePacket.getLength());

            // Séparation du message pour identifier le client et l'action
            String[] parts = message.split(":"); // Exemple de message : "nom: action"
            String clientName = parts[0].trim(); // Nom du client ==> préfixe pour identifier le client
            String action = parts[1].trim(); // Action demandée

            // Si le client se connecte (action "connected")
            if (action.equalsIgnoreCase("connected")) {
                // Vérifie si le client n'est pas déjà dans la liste
                if (!isClientExists(receivePacket)) {
                    // Ajout des informations du client (nom, adresse, port) à la liste
                    clientsConnectes.add(new ClientInfo(clientName, receivePacket.getAddress(), receivePacket.getPort()));
                }
            } 
            // Si le client se déconnecte (action "exit")
            else if (action.equalsIgnoreCase("exit")) {
                // Retirer le client de la liste en fonction de son nom
                clientsConnectes.removeIf(client -> client.getName().equals(clientName));
            } 
            // Si le client demande la liste des utilisateurs connectés (action "user")
            else if (action.equalsIgnoreCase("user")) {          	
            	 //receivePacket.getAddress(), receivePacket.getPort() ==> bech serveur ifarak bin les clients 
                sendConnectedClientsToClient(clientName, receivePacket.getAddress(), receivePacket.getPort());
            } 
            // Pour tout autre message, transmettre aux autres clients
            else {
                for (ClientInfo client : clientsConnectes) {
                    // Ne pas renvoyer le message à l'expéditeur
                    if (!client.getName().equals(clientName)) {
                        byte[] sendData = message.getBytes(); // Conversion du message en tableau d'octets
                        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, client.getAddress(), client.getPort()); // Création d'un paquet pour l'envoi
                        serverSocket.send(sendPacket); // Envoi du message au client
                    }
                }
            }
            // Affichage de l'action effectuée par le client pour un suivi dans la console
            System.out.println("Client " + clientName + " a fait l'action : " + action);
        }
    }

    // Méthode pour vérifier si un client existe déjà dans la liste des connectés
    private static boolean isClientExists(DatagramPacket packet) {
        for (ClientInfo client : clientsConnectes) {
            // Comparaison de l'adresse et du port du client
            if (client.getAddress().equals(packet.getAddress()) && client.getPort() == packet.getPort()) {
                return true; // Le client existe déjà
            }
        } 
        return false; // Le client n'existe pas
    }

    // Méthode pour envoyer la liste des clients connectés à un client spécifique
    private static void sendConnectedClientsToClient(String clientName, InetAddress address, int port) {
        // Construction du message contenant la liste des clients connectés
        StringBuilder connectedClientsMessage = new StringBuilder("Liste des clients connectés : ");
        for (ClientInfo client : clientsConnectes) {
            connectedClientsMessage.append(client.getName()).append(", "); // Ajout des noms des clients à la liste
        }
        connectedClientsMessage.append("(Vous êtes connecté)"); // Ajout d'une note indiquant que le client est connecté

        // Conversion du message en tableau d'octets
        byte[] sendData = connectedClientsMessage.toString().getBytes();

        // Création du paquet pour l'envoi au client
        DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, address, port);
        try {
            serverSocket.send(sendPacket); // Envoi du paquet
        } catch (Exception e) { // Gestion des erreurs d'envoi
            e.printStackTrace();
        }
    }
}

// Classe pour représenter les informations d'un client
class ClientInfo {
    private String name; // Nom du client
    private InetAddress address; // Adresse IP du client
    private int port; // Port utilisé par le client

    // Constructeur pour initialiser un client
    public ClientInfo(String name, InetAddress address, int port) {
        this.name = name;
        this.address = address;
        this.port = port;
    }

    // Getter pour le nom du client
    public String getName() {
        return name;
    }

    // Getter pour l'adresse IP du client
    public InetAddress getAddress() {
        return address;
    }

    // Getter pour le port du client
    public int getPort() {
        return port;
    }
}
