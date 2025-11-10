package Multicast;

import java.io.*; 
import java.net.*;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.UnknownHostException;

public class MulticastSocketClient {
    // Adresse multicast à laquelle se connecter (ici une adresse spéciale réservée pour le multicast)
    final static String INET_ADDR = "224.0.0.3";

    // Port utilisé pour communiquer
    final static int PORT = 8888;

    public static void main(String[] args) throws UnknownHostException {

        // Obtient l'adresse IP du groupe multicast
        InetAddress address = InetAddress.getByName(INET_ADDR);

        // Crée un buffer de 256 octets pour recevoir les messages
        byte[] buf = new byte[256];

        // Crée un socket Multicast qui permet à ce programme de rejoindre un groupe multicast
        try (MulticastSocket clientSocket = new MulticastSocket(PORT)){ 

            // Rejoint le groupe multicast avec l'adresse spécifiée
            clientSocket.joinGroup(address);

            // Boucle pour recevoir des messages en continu
            while (true) {
                // Crée un paquet de données pour recevoir les messages
                DatagramPacket msgPacket = new DatagramPacket(buf, buf.length);
                
                // Attend de recevoir un message
                clientSocket.receive(msgPacket);

                // Convertit les bytes reçus en chaîne de caractères
                String msg = new String(buf, 0, buf.length);

                // Affiche le message reçu
                System.out.println("Socket 1 received msg: " + msg);

            }
            
        } catch (IOException ex) {
            // Si une erreur d'entrée/sortie se produit, elle est imprimée
            ex.printStackTrace();
        }
    }
}
