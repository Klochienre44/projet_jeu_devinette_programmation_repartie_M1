package Devinette;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class ClientSwing extends JFrame {
    private JTextArea textArea;     // Zone d'affichage des messages
    private JTextField textField;   // Champ de saisie
    private JButton sendButton;     // Bouton d'envoi
    private BufferedReader in;
    private PrintWriter out;

    public ClientSwing() {
        super("Jeu de Devinette 🎯");
        initUI();
        initConnection();
    }

    private void initUI() {
        // 🎨 --- Palette de couleurs ---
        Color fondPrincipal = new Color(245, 250, 255);  // Bleu très clair
        Color bleuTitre = new Color(41, 128, 185);       // Bleu du titre
        Color bleuBouton = new Color(52, 152, 219);      // Bleu bouton
        Color texteClair = Color.WHITE;
        Color texteFonce = new Color(50, 50, 50);

        // 🏷️ --- Titre ---
        JLabel titre = new JLabel("🎯 Jeu de Devinette");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titre.setForeground(bleuTitre);
        titre.setHorizontalAlignment(SwingConstants.CENTER);
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 💬 --- Zone de texte ---
        textArea = new JTextArea(15, 35);
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        textArea.setForeground(texteFonce);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        textArea.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 230), 1));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ✍️ --- Champ de saisie ---
        textField = new JTextField(10);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createLineBorder(new Color(160, 180, 200), 1));

        // 🔘 --- Bouton Envoyer ---
        sendButton = new JButton("Envoyer");
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.setBackground(bleuBouton);
        sendButton.setForeground(texteClair);
        sendButton.setFocusPainted(false);
        sendButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        // 🧩 --- Panneau inférieur ---
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(fondPrincipal);
        inputPanel.add(new JLabel("Votre proposition : "));
        inputPanel.add(textField);
        inputPanel.add(sendButton);

        // 🪟 --- Fenêtre principale ---
        getContentPane().setBackground(fondPrincipal);
        setLayout(new BorderLayout(10, 10));
        add(titre, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        setSize(520, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void initConnection() {
        try {
            String host = "localhost";
            int port = 1234;
            Socket socket = new Socket(host, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Thread d'écoute du serveur
            SwingWorker<Void, String> listener = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    try {
                        String line;
                        while ((line = in.readLine()) != null) {
                            publish("💬 Serveur : " + line);
                            if ("Bravo".equalsIgnoreCase(line)) break;
                        }
                    } catch (IOException e) {
                        publish("⚠️ Erreur réseau : " + e.getMessage());
                    }
                    return null;
                }

                @Override
                protected void process(java.util.List<String> messages) {
                    for (String msg : messages) {
                        textArea.append(msg + "\n");
                    }
                }

                @Override
                protected void done() {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(ClientSwing.this,
                            "🎉 Félicitations ! Vous avez trouvé le bon nombre !",
                            "Victoire", JOptionPane.INFORMATION_MESSAGE);
                        textField.setEnabled(false);
                        sendButton.setEnabled(false);
                    });
                }
            };
            listener.execute();

            // Action du bouton
            sendButton.addActionListener(e -> {
                String text = textField.getText().trim();
                try {
                    int guess = Integer.parseInt(text);
                    if (guess < 0 || guess > 100) {
                        JOptionPane.showMessageDialog(this,
                                "Veuillez entrer un nombre entre 0 et 100.",
                                "Erreur", JOptionPane.WARNING_MESSAGE);
                    } else {
                        out.println(guess);
                        textArea.append("👤 Vous : " + guess + "\n");
                        textField.setText("");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Veuillez entrer un nombre valide.",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de se connecter au serveur.",
                    "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientSwing::new);
    }
}
