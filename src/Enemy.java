import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Enemy extends Entity {

    Monstre type;

    public Enemy(GamePanel gp,Monstre type) {
        super(gp);

        this.worldX = 9 * gp.TILE_SIZE;
        this.worldY = 5 * gp.TILE_SIZE;
        this.type=type;
        setMonstre(type);
        getEnemyImage();
    }

    public void setMonstre(Monstre monstre) {
        name = monstre.name;
        speed = 2;
        maxHP = monstre.pv;
        hp = maxHP;
        attack = monstre.att;
        defense = monstre.def;

    }

    public void getEnemyImage() {
        try {
            image = ImageIO.read(new File(this.name+".png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {

        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        if(worldX + gp.TILE_SIZE > gp.player.worldX - gp.player.screenX &&
                worldX - gp.TILE_SIZE < gp.player.worldX + gp.player.screenX &&
                worldY + gp.TILE_SIZE > gp.player.worldY - gp.player.screenY &&
                worldY - gp.TILE_SIZE < gp.player.worldY + gp.player.screenY) {

            // --- TA DEMANDE EST ICI ---
            // On dessine l'image SEULEMENT si le type est DRAGON
            if (this.type == Monstre.DRAGON) {
                if (image != null) {
                    g2.drawImage(image, screenX, screenY, gp.TILE_SIZE, gp.TILE_SIZE, null);
                }
            }
        }
    }
}