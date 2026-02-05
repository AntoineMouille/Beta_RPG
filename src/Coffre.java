import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class Coffre extends Entity{

    static ArrayList<Item> inventory = new ArrayList<Item>();
    String[] dialogues = new String[5];
    int indexDialogue = 0;
    boolean ouvert=false;


    public Coffre(GamePanel gp) {
        super(gp);
        try {
            image = ImageIO.read(new File("coffre.png"));
        } catch (IOException e) { e.printStackTrace();}

        setItem(1);
        setDialogues();
    }

    public void setItem(int nbItem){
        while (nbItem!=0){
            inventory.add(new PotionRouge());
            nbItem--;
        }
    }

    public void setDialogues(){
        for(Item item : inventory){
            dialogues[indexDialogue] = "vous avvez trouvez "+item.name;
            indexDialogue++;
        }

    }

    public void speak(){
        if(ouvert==false) {
            if (dialogues[indexDialogue] == null) {
                indexDialogue = 0;
                gp.gameState = gp.playState;
            } else {
                gp.ui.currentDialogue = dialogues[indexDialogue];
                indexDialogue++;
            }
            ouvert = true;
        }
    }

    @Override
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
