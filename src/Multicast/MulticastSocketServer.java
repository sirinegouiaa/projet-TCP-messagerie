package Multicast;

import java.io.IOException;  
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class MulticastSocketServer {
    // Adresse multicast à laquelle se connecter
    final static String INET_ADDR = "224.0.0.3";

    // Port utilisé pour envoyer les messages
    final static int PORT = 8888;

    public static void main(String[] args) throws UnknownHostException, InterruptedException {

        // Obtient l'adresse IP du groupe multicast
        InetAddress addr = InetAddress.getByName(INET_ADDR);

        // Ouvre un socket Datagram qui sera utilisé pour envoyer les paquets
        try (DatagramSocket serverSocket = new DatagramSocket()) {

            // Crée un scanner pour lire l'entrée de l'utilisateur
            Scanner scanner = new Scanner(System.in);

            // Lit le message que l'utilisateur veut envoyer
            String msg = scanner.nextLine();

            
            // bloc responsable sur la diffusion de données 
            DatagramPacket msgPacket = new DatagramPacket(msg.getBytes(),msg.getBytes().length, addr, PORT);
            serverSocket.send(msgPacket);
            

            // Affiche le message envoyé pour confirmation
            System.out.println("Server sent packet with msg: " + msg);

            // Attend un peu avant de pouvoir envoyer un autre message (500ms)
            Thread.sleep(500);
        } catch (IOException ex) {
            // Si une erreur d'entrée/sortie se produit, elle est imprimée
            ex.printStackTrace();
        }
    }
}
