import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class Player extends Entity {

    KeyHandler keyH;

    public final int screenX;
    public final int screenY;

    public int npcIndex = 999;
    public int coffreIndex = 999;

    public int maxMP;
    public int mp;

    public ArrayList<Item> inventory;

    public Player(GamePanel gp, KeyHandler keyH) {
        super(gp);
        this.keyH = keyH;

        screenX = gp.SCREEN_WIDTH / 2 - (gp.TILE_SIZE / 2);
        screenY = gp.SCREEN_HEIGHT / 2 - (gp.TILE_SIZE / 2);

        // Définition de la hitbox du joueur (plus petite que la case pour ne pas bloquer)
        solidArea = new Rectangle(8, 16, 32, 32);
        solidAreaDefaultX = 8;
        solidAreaDefaultY = 16;

        setRole(Role.CHEVALIER);

        inventory = new ArrayList<>();
        getPlayerImage();
        setItems();
    }

    public void setRole(Role role) {
        worldX = gp.TILE_SIZE * 2;
        worldY = gp.TILE_SIZE * 2;
        speed = 4;
        name = role.name;
        maxHP = role.pv;
        hp = maxHP;
        maxMP = role.pm;
        mp = maxMP;
        attack = role.att;
        defense = role.def;
    }

    public void setItems() {
        inventory.add(new PotionRouge());
        inventory.add(new PotionBleu());
        inventory.add(new Bombe());


    }

    public void addItem(ArrayList<Item> items) {
        inventory.addAll(items);


    }

    public void getPlayerImage() {
        try {
            image = ImageIO.read(new File(name+".png"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void update() {
        if (keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed) {

            if (keyH.upPressed) direction = "up";
            if (keyH.downPressed) direction = "down";
            if (keyH.leftPressed) direction = "left";
            if (keyH.rightPressed) direction = "right";

            // 1. D'ABORD LES COLLISIONS
            collisionOn = false;
            gp.cChecker.checkTile(this);

            // Vérifie les PNJ (Bloque le joueur si collisionOn passe à true)
            gp.cChecker.checkEntity(this, gp.npcs);

            // Vérifie les Monstres
            gp.cChecker.checkEntity(this, gp.monsters);

            gp.cChecker.checkEntity(this,gp.coffres);

            // 2. ENSUITE LE MOUVEMENT (Si pas bloqué)
            // On ajoute !keyH.enterPressed pour ne pas bouger si on essaie de parler
            if (!collisionOn && !keyH.enterPressed) {
                if (keyH.upPressed) worldY -= speed;
                if (keyH.downPressed) worldY += speed;
                if (keyH.leftPressed) worldX -= speed;
                if (keyH.rightPressed) worldX += speed;
            }

            gp.checkRandomEncounter();
        }

        // 3. INTERACTION (Touche Entrée)
        // Permet de parler au PNJ en face sans lui foncer dedans
        if(gp.keyH.enterPressed) {

            // Calcul de la case devant le joueur
            int attackAreaX = this.solidArea.x;
            int attackAreaY = this.solidArea.y;

            switch(direction) {
                case "up": attackAreaY -= gp.TILE_SIZE; break;
                case "down": attackAreaY += gp.TILE_SIZE; break;
                case "left": attackAreaX -= gp.TILE_SIZE; break;
                case "right": attackAreaX += gp.TILE_SIZE; break;
            }

            // Déplacement temporaire de la hitbox
            Rectangle oldSolidArea = this.solidArea;
            this.solidArea = new Rectangle(0,0,32,32);
            this.solidArea.x = attackAreaX;
            this.solidArea.y = attackAreaY;

            // Vérification
            int tempNpcIndex = gp.cChecker.checkEntity(this, gp.npcs);
            int monsterIndex = gp.cChecker.checkEntity(this, gp.monsters);// Si tu veux interagir avec les mobs aussi
            int tempCoffreIndex = gp.cChecker.checkEntity(this, gp.coffres);

            // Reset de la hitbox
            this.solidArea = oldSolidArea;
            this.solidArea.x = solidAreaDefaultX;
            this.solidArea.y = solidAreaDefaultY;

            // Action
            if(tempNpcIndex != 999) {
                gp.gameState = gp.dialogueState;
                npcIndex = tempNpcIndex;
                gp.npcs[npcIndex].speak();
            }
            if(tempCoffreIndex != 999) {
                gp.gameState = gp.coffreState;
                coffreIndex = tempCoffreIndex;
                gp.coffres[coffreIndex].speak();
            }

            gp.keyH.enterPressed = false; // Anti-spam
        }
    }

    public void interactNPC(int i) {
        // Cette méthode peut être gardée si tu veux l'appeler autrement,
        // mais la logique est maintenant dans le bloc if(enterPressed) ci-dessus.
        if(i != 999) {
            if(gp.keyH.enterPressed) {
                gp.gameState = gp.dialogueState;
                gp.npcs[i].speak();
                gp.keyH.enterPressed = false;
            }
        }
    }

    public void draw(Graphics2D g2) {
        if(image != null) {
            g2.drawImage(image, screenX, screenY, gp.TILE_SIZE, gp.TILE_SIZE, null);
        }
    }
}