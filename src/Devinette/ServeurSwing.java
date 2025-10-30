package Devinette;

// ServeurSwing.java
import java.io.*;
import java.net.*;

public class ServeurSwing {
    public static void main(String[] args) {
        // Génération du nombre secret entre 0 et 100 (inclus)
        int nombreSecret = (int)(Math.random() * 101);
        System.out.println("Nombre secret (pour debug) : " + nombreSecret);

        int port = 1234; // port d'écoute du serveur
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Serveur en écoute sur le port " + port + "...");
            Socket socket = serverSocket.accept(); // attend la connexion d'un client
            System.out.println("Client connecté : " + socket);

            // Préparer les flux d'entrée/sortie pour la communication texte
            BufferedReader in  = new BufferedReader(
                                     new InputStreamReader(socket.getInputStream()));
            PrintWriter    out = new PrintWriter(socket.getOutputStream(), true);

            // Envoyer le message de démarrage au client
            out.println("Choisis un nombre aléatoire compris entre 0 et 100");

            String proposition;
            // Lire les propositions du client jusqu'à ce qu'il trouve la bonne réponse
            while ((proposition = in.readLine()) != null) {
                System.out.println("Reçu du client : " + proposition);
                try {
                    int essai = Integer.parseInt(proposition.trim());
                    // Comparaison avec le nombre secret
                    if (essai < nombreSecret) {
                        out.println("Grand");
                        System.out.println("Réponse: Grand");
                    } else if (essai > nombreSecret) {
                        out.println("Petit");
                        System.out.println("Réponse: Petit");
                    } else {
                        out.println("Bravo");
                        System.out.println("Réponse: Bravo, bonne réponse !");
                        break; // nombre trouvé, sortir de la boucle
                    }
                } catch (NumberFormatException e) {
                    // Si la saisie n'est pas un entier, ignorer ou envoyer un message d'erreur
                    out.println("Entrée invalide");
                    System.out.println("Réponse: Entrée invalide (non entier)");
                }
            }

            // Fermeture des flux et de la connexion
            socket.close();
            System.out.println("Connexion fermée. Serveur termine.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
