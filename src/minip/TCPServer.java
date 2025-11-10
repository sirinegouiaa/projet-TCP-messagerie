package minip;

import java.io.*; 
import java.net.*;
import java.util.*;

public class TCPServer {
    // Port==>le serveur va écouter les connexions
    private static final int PORT = 9876;
    // Set pour maintenir la liste des clients connectés
    //déclare et initialise une collection d'objets pour gérer les clients connectés au serveur.
    private static Set<ClientHandler> clientHandlers = new HashSet<>();

    public static void main(String[] args) throws IOException {
        // Création d'un serveur  
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Serveur TCP démarré...");

        // Boucle pour accepter les connexions des clients
        while (true) {
        	
        	//serveur bech yamel diff bin les client ==> 3ala kol client iconecty serveur yesnaa socket 
            // Accepter une nouvelle connexion d'un client
            Socket clientSocket = serverSocket.accept();
            System.out.println("Nouveau client connecté : " + clientSocket.getInetAddress());
            
            // crée une nouvelle instance ClientHandler, associée à un client spécifique, et la stocke dans la variable clientHandler.
            ClientHandler clientHandler = new ClientHandler(clientSocket);
            // Ajouter le handler à la liste des clients connectés
            clientHandlers.add(clientHandler);
            // Lancer un nouveau thread pour ce client
            new Thread(clientHandler).start();
        }
    }
    

    // Méthode pour diffuser un message pour clients connectés, sauf l'expéditeur
    //==>Le bloc de code responsable de l'envoi du message 
    public static void broadcastMessage(String message, ClientHandler sender) {
    	for (ClientHandler client : clientHandlers /*collection fiha objet kol */) {
    		if (client != sender) { 
                client.sendMessage(message);
            }
        }
    }
    

    // Méthode pour notifier tous les clients qu'un nouveau client s'est connecté
    public static void notifyClientConnected(String clientName, ClientHandler sender) {
        String message = clientName + " connecté(e)";
        broadcastMessage(message , sender);
    }

    // Méthode pour notifier tous les clients qu'un client s'est déconnecté
    public static void notifyClientDisconnected(String clientName) {
        String message = clientName + " s'est déconnecté(e)";
        for (ClientHandler client : clientHandlers) {
            client.sendMessage(message);
        }
    }

    // Méthode pour obtenir la liste des clients connectés
    public static String getConnectedClients() {
        StringBuilder clientList = new StringBuilder("Clients connectés : ");
        for (ClientHandler client : clientHandlers) {
            clientList.append(client.clientName).append(", ");
        }
        
        // Supprimer la dernière virgule et l'espace
        if (clientList.length() > 0) {
            clientList.setLength(clientList.length() - 2);
        }
        return clientList.toString();
    }

    // Classe interne pour gérer chaque client
    public static class ClientHandler implements Runnable {
        private Socket socket;  // Socket de communication avec le client
        private BufferedReader in;  // Flux d'entrée pour lire les messages du client
        private PrintWriter out;  // Flux de sortie pour envoyer des messages au client
        private String clientName;  // Nom du client

        // Constructeur pour initialiser la socket et les flux
        public ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);
        }

        @Override
        public void run() {
            try {
                out.println("Entrez votre nom: ");
                clientName = in.readLine();
                System.out.println(clientName + " s'est connecté(e).");
                // Notifier les autres clients qu'un nouveau client s'est connecté
                notifyClientConnected(clientName, this);

                String message;
                while ((message = in.readLine()) != null) {
                	
                    if ("quitter".equalsIgnoreCase(message)) {
                        // Si le client envoie "quitter", le retirer de la liste et fermer la socket
                        clientHandlers.remove(this);
                        notifyClientDisconnected(clientName);  // Envoi du message de déconnexion
                        System.out.println(clientName + " s'est déconnecté(e).");
                        socket.close();
                        break;
                        
                    } else if ("user".equalsIgnoreCase(message)) {
                        // Si le client demande la liste des utilisateurs connectés
                        out.println(getConnectedClients()); 
                        
                    } else {
                        // Diffuser le message à tous les autres clients
                        System.out.println("Reçu de " + clientName + ": " + message);
                        broadcastMessage(clientName + ": " + message, this);
                    }
                }
                
            } catch (IOException e) {
                System.out.println("Erreur avec le client " + clientName);
                
            } finally {
                try {
                    // Assurez-vous de fermer la socket en cas d'erreur ou de déconnexion
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                // Retirer le client de la liste des clients connectés
                clientHandlers.remove(this);
            }
        }

        // Méthode pour envoyer un message au client
        public void sendMessage(String message) {
            out.println(message);
        }
    }
}