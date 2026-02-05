import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    GamePanel gp;

    // Mouvement
    public boolean upPressed, downPressed, leftPressed, rightPressed,enterPressed;

    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // On dirige l'input vers la bonne méthode selon l'état du jeu
        if (gp.gameState == gp.playState) {
            playState(code);
        }
        else if (gp.gameState == gp.combatState) {
            combatState(code);
        }
        else if (gp.gameState == gp.dialogueState) {
            if (code == KeyEvent.VK_ENTER) {
                // Au lieu de fermer, on rappelle speak() sur le PNJ mémorisé
                gp.npcs[gp.player.npcIndex].speak();
            }
        }else if (gp.gameState == gp.coffreState){
            if (code == KeyEvent.VK_ENTER) {
                gp.coffres[gp.player.coffreIndex].speak();
            }
        }
        // Plus tard, tu pourras ajouter facilement :
        // else if (gp.gameState == gp.pauseState) { pauseState(code); }
    }

    // --- LOGIQUE D'EXPLORATION ---
    public void playState(int code) {
        if (code == KeyEvent.VK_Z || code == KeyEvent.VK_UP) upPressed = true;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = true;
        if (code == KeyEvent.VK_Q || code == KeyEvent.VK_LEFT) leftPressed = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = true;
        if (code == KeyEvent.VK_ENTER) enterPressed = true;

        // Debug : Lancer combat manuel
        if (code == KeyEvent.VK_B) {
            gp.battle.startBattle(); // Appel direct au nouveau système !
        }
    }

    // --- LOGIQUE DE COMBAT ---
    public void combatState(int code) {
        // On délègue directement au sous-système de combat via le GamePanel
        gp.battle.handleInput(code);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        // On gère le relâchement seulement en mode exploration pour l'instant
        if (gp.gameState == gp.playState) {
            if (code == KeyEvent.VK_Z || code == KeyEvent.VK_UP) upPressed = false;
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = false;
            if (code == KeyEvent.VK_Q || code == KeyEvent.VK_LEFT) leftPressed = false;
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = false;
        }
    }
}