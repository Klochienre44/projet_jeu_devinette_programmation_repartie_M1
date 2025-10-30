package Devinette;

//ClientSwing.java
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class ClientSwing extends JFrame {
 private JTextArea textArea;     // Affiche les messages échangés
 private JTextField textField;   // Saisie de l'utilisateur
 private JButton sendButton;     // Bouton d'envoi
 private BufferedReader in;      // Flux de lecture depuis le serveur
 private PrintWriter out;        // Flux d'écriture vers le serveur

 public ClientSwing() {
     super("Client Devinette");
     // 1. Création de l'interface graphique
     textArea = new JTextArea(15, 30);
     textArea.setEditable(false); // zone de texte non éditable par l'utilisateur
     JScrollPane scrollPane = new JScrollPane(textArea);
     textField = new JTextField(10);
     sendButton = new JButton("Envoyer");

     // Disposition des composants
     JPanel inputPanel = new JPanel();
     inputPanel.add(new JLabel("Votre proposition : "));
     inputPanel.add(textField);
     inputPanel.add(sendButton);

     // Ajouter à la fenêtre principale
     setLayout(new BorderLayout());
     add(scrollPane, BorderLayout.CENTER);
     add(inputPanel, BorderLayout.SOUTH);

     pack();
     setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
     setLocationRelativeTo(null); // centrer la fenêtre

     // 2. Connexion au serveur
     try {
         String host = "localhost"; // ou IP du serveur
         int port = 1234;
         Socket socket = new Socket(host, port);
         in  = new BufferedReader(
                   new InputStreamReader(socket.getInputStream()));
         out = new PrintWriter(socket.getOutputStream(), true);
     } catch (IOException e) {
         JOptionPane.showMessageDialog(this,
             "Impossible de se connecter au serveur",
             "Erreur", JOptionPane.ERROR_MESSAGE);
         return;
     }

     // 3. Thread d'écoute du serveur (SwingWorker)
     SwingWorker<Void, String> listener = new SwingWorker<>() {
         @Override
         protected Void doInBackground() {
             try {
                 String line;
                 // Lire les messages du serveur en boucle
                 while ((line = in.readLine()) != null) {
                     // Publier chaque ligne pour affichage
                     publish("Serveur : " + line);
                     if ("Bravo".equalsIgnoreCase(line)) {
                         break; // fin du jeu
                     }
                 }
             } catch (IOException e) {
                 publish("Erreur réseau : " + e.getMessage());
             }
             return null;
         }
         @Override
         protected void process(java.util.List<String> messages) {
             // Cette méthode s'exécute sur l'EDT : on ajoute les messages à la zone de texte
             for (String msg : messages) {
                 textArea.append(msg + "\n");
             }
         }
         @Override
         protected void done() {
             // Après avoir lu "Bravo", on affiche une boîte de dialogue et on désactive l'interface
             SwingUtilities.invokeLater(() -> {
                 JOptionPane.showMessageDialog(ClientSwing.this,
                     "Félicitations ! Vous avez trouvé le nombre.",
                     "Bravo", JOptionPane.INFORMATION_MESSAGE);
                 textField.setEnabled(false);
                 sendButton.setEnabled(false);
             });
         }
     };
     listener.execute(); // Démarrer le SwingWorker

     // 4. Gestion de l'événement du bouton "Envoyer"
     sendButton.addActionListener(e -> {
         String text = textField.getText().trim();
         // Vérifier que la saisie est un entier
         try {
             int guess = Integer.parseInt(text);
             // Vérifier les bornes [0,100]
             if (guess < 0 || guess > 100) {
                 JOptionPane.showMessageDialog(this,
                     "Entrez un nombre entre 0 et 100.",
                     "Valeur hors bornes", JOptionPane.WARNING_MESSAGE);
             } else {
                 // Envoyer la proposition au serveur
                 out.println(guess);
                 textArea.append("Vous : " + guess + "\n");
                 textField.setText("");
             }
         } catch (NumberFormatException ex) {
             // Afficher une erreur si non entier
             JOptionPane.showMessageDialog(this,
                 "Entrez un nombre valide.",
                 "Entrée invalide", JOptionPane.ERROR_MESSAGE);
         }
     });

     setVisible(true);
 }

 public static void main(String[] args) {
     // Lancer la fenêtre cliente sur l'Event Dispatch Thread
     SwingUtilities.invokeLater(ClientSwing::new);
 }
}

