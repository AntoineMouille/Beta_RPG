import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public abstract class Entity {


    GamePanel gp;

    // POSITION
    public int worldX, worldY;
    public int speed;
    public String direction = "";
    // STATS
    public String name;
    public int maxHP;
    public int hp;
    public int attack;
    public int defense;

    public Rectangle solidArea = new Rectangle(8, 16, 32, 32);
    public int solidAreaDefaultX = 8;
    public int solidAreaDefaultY = 16;

    // IMAGE
    public BufferedImage image;

    // ETAT
    public boolean collisionOn = false;

    //DIALOGUE PNJ
    String[] dialogues =new String[20];
    int dialogueIndex = 0;



    public Entity(GamePanel gp) {
        this.gp = gp;
    }

    public void speak() {}

    public abstract void draw(Graphics2D g2);
}