package minip;

import java.io.*; 
import java.net.*;
import java.util.Scanner;

public class TCPClient {
    private static final String SERVER_IP = "localhost";  // Adresse IP du serveur
    private static final int SERVER_PORT = 9876;  // Port utilisé pour la connexion

    public static void main(String[] args) throws IOException {
        // Connexion au serveur sur l'adresse et le port spécifiés
        Socket socket = new Socket(SERVER_IP, SERVER_PORT);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        // Lire et afficher le message demandant le nom du client
        System.out.print(in.readLine());
        String name = scanner.nextLine();  // Lire le nom du client
        out.println(name);  // Envoyer le nom du client au serveur

        // Créer un thread pour recevoir les messages du serveur
        Thread receiveThread = new Thread(() -> {
            String message;
            try {
                while ((message = in.readLine()) != null) {
                    // Afficher les messages reçus du serveur
                    System.out.println(message);
                }
            } catch (IOException e) { }
        });

        // Démarrer le thread de réception des messages
        receiveThread.start();

        // Boucle pour envoyer des messages au serveur
        while (true) {
            System.out.print(name + ": ");
            String message = scanner.nextLine();

            if ("quitter".equalsIgnoreCase(message)) {
                out.println("quitter");
                System.out.println("Vous vous êtes déconnecté.");
                scanner.close();
                socket.close();
                break; 
            }

            out.println(message);  // Envoyer le message au serveur
        }
    }
}
