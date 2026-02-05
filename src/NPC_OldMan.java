import java.awt.*;
import java.io.File;
import javax.imageio.ImageIO;

public class NPC_OldMan extends Entity {

    public NPC_OldMan(GamePanel gp) {
        super(gp);

        direction ="down";
        speed = 1;

        // Charge l'image
        try {
            image = ImageIO.read(new File("player.png")); // Assure-toi que l'image existe
        } catch(Exception e) { e.printStackTrace(); }

        setDialogue();
    }

    public void setDialogue() {
        dialogues[0] = "Bonjour, jeune aventurier.";
        dialogues[1] = "Tu es venu pour le trésor ?";
        dialogues[2] = "Il est caché très loin d'ici !";
        dialogues[3] = "Bonne chance !";
    }

    public void speak(){
        if (dialogues[dialogueIndex] == null) {
            dialogueIndex = 0;
            gp.gameState = gp.playState;
        }else {
            // On envoie le texte à l'UI pour qu'elle l'affiche
            gp.ui.currentDialogue = dialogues[dialogueIndex];
            dialogueIndex++;


            // On oriente le PNJ vers le joueur (Optionnel, pour faire poli)
            switch (gp.player.direction) {
                case "up":
                    direction = "down";
                    break;
                case "down":
                    direction = "up";
                    break;
                case "left":
                    direction = "right";
                    break;
                case "right":
                    direction = "left";
                    break;
            }
        }
    }

    // AJOUT : La méthode draw doit être ici ou dans Entity
    public void draw(Graphics2D g2) {
        int screenX = worldX - gp.player.worldX + gp.player.screenX;


        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        if(worldX + gp.TILE_SIZE > gp.player.worldX - gp.player.screenX &&
                worldX - gp.TILE_SIZE < gp.player.worldX + gp.player.screenX &&
                worldY + gp.TILE_SIZE > gp.player.worldY - gp.player.screenY &&
                worldY - gp.TILE_SIZE < gp.player.worldY + gp.player.screenY) {

            if(image != null) {
                g2.drawImage(image, screenX, screenY, gp.TILE_SIZE, gp.TILE_SIZE, null);
            }
        }
    }
}