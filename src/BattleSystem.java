import java.util.Random;

public class BattleSystem {

    GamePanel gp;

    // Variables déplacées du GamePanel
    public int subState = 0; // 0: Main, 1: Magic
    public int commandNum = 0;
    public String combatMessage = "";
    public int itemTopSlot=0;




    public BattleSystem(GamePanel gp) {
        this.gp = gp;
    }

    public void startBattle() {
        gp.gameState = gp.combatState;
        gp.enemy.hp = gp.enemy.maxHP;
        itemTopSlot=0;
        subState = 0;
        commandNum = 0;
        combatMessage="un "+gp.enemy.name+" apparait";


        gp.keyH.upPressed = false;
        gp.keyH.downPressed = false;
        gp.keyH.leftPressed = false;
        gp.keyH.rightPressed = false;
    }

    public void handleInput(int code) {
        if (gp.player.hp <= 0) {
            if (code==81 || code == 37){
                commandNum=0;
            }
            if (code == 68 || code == 39){
                commandNum=1;
            }
        }

        if (subState == 0) {
            // Navigation
            if (code == 90 || code == 38) { // Z/UP
                if (commandNum == 2) commandNum = 0;
                if (commandNum == 1) commandNum = 3;
            }
            if (code == 83 || code == 40) { // S/DOWN
                if (commandNum == 0) commandNum = 2;
                if (commandNum == 3) commandNum = 1;
            }
            if (code == 81 || code == 37) { // Q/LEFT
                if (commandNum == 3) commandNum = 0;
                if (commandNum == 1) commandNum = 2;
            }
            if (code == 68 || code == 39) { // D/RIGHT
                if (commandNum == 0) commandNum = 3;
                if (commandNum == 2) commandNum = 1;
            }

            // Validation
            if (code == 32 || code == 10) { // ESPACE/ENTER
                executeAction();
            }
        }
        else if (subState == 1) {
            // Navigation Magie
            //gauche Q/Left
            if (code == 81 || code == 37){
                if (commandNum == 1) commandNum = 0;
                if (commandNum == 2) commandNum = 3;
            }
            //droite D/Right
            if (code == 68 || code == 39) {
                if (commandNum == 0) commandNum = 1;
                if (commandNum == 3) commandNum = 2;
            }
            //bas S/down
            if (code == 40 || code == 83) {
                if(commandNum == 0) commandNum = 3;
                if(commandNum == 1) commandNum = 2;
            }
            //up Z/Up
            if (code == 90 || code == 38) {
                if (commandNum == 2) commandNum = 1;
                if (commandNum == 3) commandNum = 0;
            }
            if (code == 32 || code == 10) executeMagicAction();
        }else if (subState == 2) {
            if (code == 90 || code == 38) {
                commandNum--;
                if (commandNum < 0) commandNum = gp.player.inventory.size();
                if (commandNum < itemTopSlot && commandNum >= 0) itemTopSlot--; //modif
            }
            if (code == 83 || code == 40) {
                commandNum++;
                if (commandNum > gp.player.inventory.size()) commandNum = 0;
                if (commandNum > itemTopSlot + 4 && commandNum < gp.player.inventory.size()) itemTopSlot++; //modif
                if (commandNum == 0) itemTopSlot = 0; //modif
            }
            if (code == 81 || code == 37) {
                subState = 0;
                commandNum = 2;
            }

            // Validation (Utiliser l'objet) avec ESPACE ou ENTREE
            if (code == 32 || code == 10) {

                // 1. Récupérer l'objet sélectionné
                Item selectedItem = gp.player.inventory.get(commandNum);



                // 2. Utiliser l'objet (Appelle la méthode use() qu'on a créée à l'étape 2)
                selectedItem.use(gp);

                // 3. Retirer l'objet de l'inventaire (On l'a consommé)
                gp.player.inventory.remove(commandNum);

                // 4. Fin du tour (l'ennemi attaque)
                enemyTurn();

                // 5. Retour au menu principal
                subState = 0;
                commandNum = 0;

            }
        }
    }

    public void executeAction() {
        if (commandNum == 0) { // ATTAQUE
            int dmg = gp.player.attack;
            int def = gp.enemy.defense;
            gp.enemy.hp -= dmg/def;
            combatMessage = "Tu infliges " + dmg/def + " dégâts !";
            enemyTurn();
        }
        else if (commandNum == 1) { // FUIR
            combatMessage = "Fuite !";

            gp.battleCooldown = 120;
            gp.gameState = gp.playState;


        }
        else if (commandNum == 2) { // menu item
            if(gp.player.inventory.size() > 0) {
                subState = 2;
                commandNum = 0;
                itemTopSlot = 0;
            } else {
                combatMessage = "Ton sac est vide !";
            }
        }
        else if (commandNum == 3) { // MENU SORT
            subState = 1;
            commandNum = 0;
        }
    }

    public void executeMagicAction() {
        if (commandNum == 0) { // FEU
            if (gp.player.mp >= 5) {
                gp.player.mp -= 5;
                int dmg = gp.player.attack * 3;
                gp.enemy.hp -= dmg;
                combatMessage = "Boule de Feu ! " + dmg + " dégâts !";
                enemyTurn();
                subState = 0;
                commandNum = 0;
            } else {
                combatMessage = "Pas assez de Mana !";
            }
        }
        else if (commandNum == 1) {//sort de soin
            if (gp.player.mp > 2 || gp.player.hp <= gp.player.maxHP) {
                gp.player.mp -= 2;
                gp.player.hp += 5;
                if(gp.player.hp >= gp.player.maxHP) gp.player.hp = gp.player.maxHP;
                combatMessage = "Soin ! +5 PV";
                enemyTurn();
            } else {
                combatMessage = "MP insuffisant ou PV max !";
            }
        }
        else if (commandNum == 2) { // RETOUR
            subState = 0;
            commandNum = 3;
            combatMessage="un "+gp.enemy.name+" apparait";
        }
        else if (commandNum == 3) {// soin mana
            if (gp.player.mp < gp.player.maxMP || gp.player.mp > 2) {
                gp.player.mp += 2;
                gp.player.hp -= 2;
                if(gp.player.mp >= gp.player.maxMP) gp.player.mp = gp.player.maxMP;
                combatMessage = "Soin ! +2 MANA -2 PV";
                enemyTurn();
            } else {
                combatMessage = "PV insuffisant ou MP max !";
            }
        }
    }

    public void executeItemAction() {
        if (commandNum == 0) {
            if (gp.player.hp<gp.player.maxHP) {
                gp.player.hp+=5;
                if(gp.player.hp>=gp.player.maxHP) gp.player.hp = gp.player.maxHP;
                combatMessage = "Potion ! +5 PV";
                enemyTurn();
            }else{
                combatMessage = "PV Max !";
            }
        }else if (commandNum == 1) {
            if (gp.player.mp<gp.player.maxMP) {
                gp.player.mp+=5;
                if(gp.player.mp>=gp.player.maxMP) gp.player.mp = gp.player.maxMP;
                combatMessage = "Potion ! +5 PM";
                enemyTurn();
            }else{
                combatMessage = "PM Max !";
            }
        }else if (commandNum == 2) {
            combatMessage="un "+gp.enemy.name+" apparait";
            subState = 0;
            commandNum = 0;

        }else if (commandNum == 3) {
            gp.enemy.hp-=10;
            combatMessage = "bombe ! +10 DEGATS";
            enemyTurn();
        }
    }

    public void enemyTurn() {
        if (gp.enemy.hp <= 0) {
            gp.enemy.hp = 0;
            combatMessage = "Victoire !";
            gp.gameState = gp.playState;
        } else {
            int dmg = gp.enemy.attack;
            int def = gp.player.defense;
            gp.player.hp -= dmg/def;
            combatMessage += " Aïe ! -" + dmg/def + " PV !";
        }
    }

    public void deathAction() {
        if(commandNum == 0) {
            //TODO methode respawn
        }else if (commandNum == 1) {
            //TODO methode ferme ecran
        }
    }
}