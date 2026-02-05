import javax.swing.JPanel;
import java.awt.*;
import java.util.Random;

public class GamePanel extends JPanel implements Runnable {

    final int TILE_SIZE = 48;
    final int maxScreenCol = 16;
    final int maxScreenRow = 12;
    final int SCREEN_WIDTH = TILE_SIZE * maxScreenCol;
    final int SCREEN_HEIGHT = TILE_SIZE * maxScreenRow;
    int FPS = 120;

    public int battleCooldown = 0;

    public KeyHandler keyH = new KeyHandler(this);
    public TileManager tileM = new TileManager(this);
    public CollisionChecker cChecker = new CollisionChecker(this);
    public UI ui = new UI(this);
    public BattleSystem battle = new BattleSystem(this);

    Thread gameThread;

    public Player player = new Player(this, keyH);
    public Enemy enemy ;
    public Enemy dragon ;

    public int gameState;
    public final int playState = 1;
    public final int combatState = 2;
    public final int dialogueState = 3;
    public final int coffreState = 4;

    public final int maxWorldCol = 34;
    public final int maxWorldRow = 20;

    public Enemy[] monsters = new Enemy[4];
    public Entity[] npcs = new Entity[10];
    Entity[] coffres = new Entity[5];
    Random r = new Random();

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

        monsters[0] = new Enemy(this,Monstre.SLIME);
        monsters[1] = new Enemy(this,Monstre.SQUELLETTE);
        monsters[2] = new Enemy(this,Monstre.GOBLIN);
        monsters[3] = new Enemy(this,Monstre.DRAGON);

        enemy = monsters[r.nextInt(2)];
        dragon = monsters[3];

        npcs[0] = new NPC_OldMan(this);
        npcs[0].worldX = TILE_SIZE * 10;
        npcs[0].worldY = TILE_SIZE * 12;
        coffres[0] = new Coffre(this);
        coffres[0].worldX = TILE_SIZE * 28;
        coffres[0].worldY = TILE_SIZE * 6;

        gameState = playState;
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double nextDrawTime = System.nanoTime() + drawInterval;

        while (gameThread != null) {
            update();
            repaint();
            try {
                double remainingTime = nextDrawTime - System.nanoTime();
                remainingTime = remainingTime / 1000000;
                if (remainingTime < 0) remainingTime = 0;
                Thread.sleep((long) remainingTime);
                nextDrawTime += drawInterval;
            } catch (InterruptedException e) { e.printStackTrace(); }
        }
    }

    public void update() {
        if (battleCooldown > 0) {
            battleCooldown--;
        }
        if (gameState == playState) {
            player.update();

            // MODIF : Suppression du bloc qui forçait npc[0].speak()
            // La gestion des PNJ est maintenant faite dans Player.update() via la touche Entrée
            int pnjIndex = cChecker.checkEntity(player,npcs);
            if(pnjIndex!=999){
                npcs[pnjIndex].speak();
            }
            // Gestion spéciale du Dragon (Combat automatique au contact)
            int monsterIndex = cChecker.checkEntity(player, monsters);
            if (monsterIndex != 999) {
                if (monsterIndex == 3 && monsters[3].hp > 0 && battleCooldown == 0) {
                    System.out.println("Tu touches le Dragon !");
                    enemy = monsters[3];
                    battle.startBattle();
                }
            }
            int coffreIndex = cChecker.checkEntity(player,coffres);
            if (coffreIndex != 999 ) {
                coffres[coffreIndex].speak();
                if(coffres[coffreIndex] instanceof Coffre) {
                    player.addItem(((Coffre) coffres[coffreIndex]).inventory);
                }

            }
        }
    }

    public void checkRandomEncounter() {
        if(battleCooldown > 0) return;

        int playerCol = (player.worldX + TILE_SIZE / 2) / TILE_SIZE;
        int playerRow = (player.worldY + TILE_SIZE / 2) / TILE_SIZE;
        int tileNum = tileM.mapTileNum[playerCol][playerRow];

        if (tileNum == 0 || tileNum == 4) {
            if ((int)(Math.random() * 500) + 1 <= 2) {
                enemy = monsters[r.nextInt(3)];
                battle.startBattle();
            }
        }
    }

    public void combatInput(int code) {
        battle.handleInput(code);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (gameState == playState || gameState == dialogueState || gameState == coffreState) { // Affiche le jeu même pendant le dialogue
            tileM.draw(g2);

            for(int i = 0; i < npcs.length; i++) {
                if(npcs[i] != null) npcs[i].draw(g2);
            }
            if(coffres[0] != null) coffres[0].draw(g2);
            player.draw(g2);

            if(dragon != null ) dragon.draw(g2);
        }

        // L'UI gère tout l'affichage par-dessus le jeu
        ui.draw(g2);

        g2.dispose();
    }
}