import java.awt.*;

public class UI {

    GamePanel gp;
    Font arial_40, arial_80, arial_20B;
    public String currentDialogue = "";

    public UI(GamePanel gp) {
        this.gp = gp;
        // On charge les polices une seule fois pour la performance !
        arial_40 = new Font("Arial", Font.PLAIN, 40);
        arial_80 = new Font("Arial", Font.BOLD, 80);
        arial_20B = new Font("Arial", Font.BOLD, 20);
    }

    public void draw(Graphics2D g2) {
        if (gp.gameState == gp.combatState) {
            drawCombatScreen(g2);
        }
        if (gp.gameState == gp.dialogueState) {
            drawDialogueScreen(g2);
        }
        if (gp.gameState == gp.coffreState) {
            drawDialogueScreen(g2);
        }
    }

    public void drawCombatScreen(Graphics2D g2) {
        // 1. Fond noir
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, gp.SCREEN_WIDTH, gp.SCREEN_HEIGHT);

        // 2. Dessin des entités
        if(gp.enemy.image != null) g2.drawImage(gp.enemy.image, 500, 100, gp.TILE_SIZE * 3, gp.TILE_SIZE * 3, null);
        if(gp.player.image != null) g2.drawImage(gp.player.image, 200, 100, gp.TILE_SIZE * 3, gp.TILE_SIZE * 3, null);

        // 3. Interface Texte
        g2.setFont(arial_40);

        // Stats
        g2.setColor(Color.WHITE);
        g2.drawString(gp.enemy.name, 500, 80);
        g2.drawString(gp.player.name, 200, 80);

        g2.setFont(arial_20B);
        g2.setColor(Color.RED);
        g2.drawString("PV: " + gp.enemy.hp + "/" + gp.enemy.maxHP, 500, 270);
        g2.setColor(Color.GREEN);
        g2.drawString("PV: " + gp.player.hp + "/" + gp.player.maxHP, 200, 270);
        g2.setColor(Color.BLUE);
        g2.drawString("PM: " + gp.player.mp + "/" + gp.player.maxMP, 200, 300);

        // Menus
        drawCombatMenu(g2);

        // Messages (affichés en jaune en bas)
        g2.setColor(Color.YELLOW);
        g2.drawString(gp.battle.combatMessage, 100, 450);

        // Game Over
        if(gp.player.hp <= 0) {
            drawDeathScreen(g2);
        }
    }

    public void drawDeathScreen(Graphics2D g2) {
        g2.setFont(arial_40);
        g2.setColor(Color.BLACK);
        g2.fillRect(50,50,750,750);
        g2.setColor(Color.RED);
        g2.setFont(arial_80);
        g2.drawString("GAME OVER", 150, 300);
        g2.setFont(arial_20B);
        g2.setColor(Color.GREEN);
        g2.drawString("RESPAWN",300,400);
        g2.drawString("QUIT",450,400);
        if(gp.battle.commandNum==0){
            g2.drawString(">",280,400);
        }else if(gp.battle.commandNum==1){
            g2.drawString(">",430,400);
        }
    }

    public void drawCombatMenu(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(arial_20B);

        // --- MENU PRINCIPAL ---
        if (gp.battle.subState == 0) {
            g2.drawString("ATTAQUER", 100, 500);
            g2.drawString("SORT", 300, 500);
            g2.drawString("ITEM", 100, 550);
            g2.drawString("FUIR", 300, 550);

            if (gp.battle.commandNum == 0) g2.drawString(">", 70, 500);
            if (gp.battle.commandNum == 3) g2.drawString(">", 270, 500);
            if (gp.battle.commandNum == 2) g2.drawString(">", 70, 550);
            if (gp.battle.commandNum == 1) g2.drawString(">", 270, 550);

            // On affiche le message ici aussi pour qu'il soit visible tout le temps

        }

        // --- MENU SORT ---
        if (gp.battle.subState == 1) {
            gp.battle.combatMessage = "";
            g2.drawString("FEU (5 MP)", 100, 500);
            g2.drawString("SOIN (2 MP)", 400, 500);
            g2.drawString("MANA+ (2 PV)",100,550);
            g2.drawString("RETOUR", 400, 550);

            if(gp.battle.commandNum == 0) g2.drawString(">", 70, 500);
            if(gp.battle.commandNum == 1) g2.drawString(">", 370, 500);
            if(gp.battle.commandNum == 2) g2.drawString(">", 370, 550);
            if(gp.battle.commandNum == 3) g2.drawString(">", 70, 550);

            g2.setColor(Color.YELLOW);
            g2.drawString(gp.battle.combatMessage, 100, 450);
        }

        // --- MENU INVENTAIRE (SCROLLING) ---
        if (gp.battle.subState == 2) {
            int slotX = 80;
            int slotY = 100;

            gp.battle.combatMessage="";

            // Dessiner une petite fenêtre pour l'inventaire
            g2.setColor(Color.BLACK);
            g2.fillRect(50, 55, 280, 380);
            g2.setColor(Color.WHITE);
            g2.drawRect(50, 55, 280, 380);

            // Boucle pour afficher les items
            for(int i = 0; i < gp.player.inventory.size(); i++) {

                // IMPORTANT : Utilise bien 'itemSlotTop' (ou 'itemTopSlot' selon ta variable dans BattleSystem)
                // Ici j'utilise itemSlotTop pour correspondre au code précédent
                if(i >= gp.battle.itemTopSlot && i < gp.battle.itemTopSlot + 5) {

                    String text = gp.player.inventory.get(i).name;
                    int finalY = slotY + ((i - gp.battle.itemTopSlot) * 40);
                    g2.drawString(text, slotX, finalY);

                    // Si c'est l'objet sélectionné
                    if(gp.battle.commandNum == i) {
                        g2.drawString(">", 60, finalY);

                        // Afficher la description directement (sans effacer le message global)
                        g2.setFont(new Font("Arial", Font.BOLD, 20));
                        g2.setColor(Color.BLUE);
                        g2.drawString(gp.player.inventory.get(i).description, 80, 460);
                        g2.setFont(arial_20B);
                        g2.setColor(Color.white);
                    }
                }
            }

            // Affichage du bouton RETOUR fixe en bas
            g2.drawString("RETOUR (Q or LEFT)", 80, 380);




        }
    }
    public void drawDialogueScreen(Graphics2D g2) {
        // Fenêtre en bas de l'écran
        int x = gp.TILE_SIZE * 2;
        int y = gp.TILE_SIZE / 2;
        int width = gp.SCREEN_WIDTH - (gp.TILE_SIZE * 4);
        int height = gp.TILE_SIZE * 4;

        y = gp.SCREEN_HEIGHT - (gp.TILE_SIZE * 5);

        // Fond
        Color c = new Color(0, 0, 0, 210);
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35);

        // Bordure
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x+5, y+5, width-10, height-10, 25, 25);

        // Texte
        g2.setFont(gp.ui.arial_40);
        x += gp.TILE_SIZE;
        y += gp.TILE_SIZE;

        for(String line : currentDialogue.split("\n")) {
            g2.drawString(line, x, y);
            y += 40;
        }
    }
}