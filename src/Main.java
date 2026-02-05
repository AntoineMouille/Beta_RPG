import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("Le Jeu 2D ");

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);

        window.pack(); // Adapte la fenêtre à la taille du panel
        window.setLocationRelativeTo(null); // Centre la fenêtre
        window.setVisible(true);

        gamePanel.startGameThread(); // Lance le moteur du jeu
    }
}