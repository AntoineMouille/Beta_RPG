import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.awt.Color;


public class TileManager {

    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {
        this.gp = gp;
        tile = new Tile[10];
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];

        getTileImage();
        loadMap("map01.txt"); // Le "/" signifie qu'on cherche à la racine du dossier src (ou res)
    }

    public void getTileImage() {
        // Ici, on configure la couleur DANS la tuile directement.

        // 0 = HERBE
        tile[0] = new Tile();
        tile[0].collision = false;
        tile[0].color = new Color(34, 139, 34); // Vert

        // 1 = MUR / ARBRE
        tile[1] = new Tile();
        tile[1].collision = true;
        tile[1].color = Color.DARK_GRAY; // Gris

        // 2 = EAU
        tile[2] = new Tile();
        tile[2].collision = true;
        tile[2].color = Color.BLUE; // Bleu

        // 3 = TERRE
        tile[3] = new Tile();
        tile[3].collision = false;
        tile[3].color = new Color(139, 69, 19); // Marron

        // 4 = SABLE
        tile[4] = new Tile();
        tile[4].collision = false;
        tile[4].color = Color.YELLOW; // Jaune

        // 5 = PARQUET
        tile[5] = new Tile();
        tile[5].collision = false;
        tile[5].color = new Color(210, 180, 140); // Beige
    }

    public void loadMap(String filePath) {
        try {
            // Utilisation de InputStream (Compatible Mac/Windows/Linux/Jar)
            InputStream is = getClass().getResourceAsStream(filePath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            int col = 0;
            int row = 0;

            while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
                String line = br.readLine();

                while (col < gp.maxWorldCol) {
                    String numbers[] = line.split(" ");
                    int num = Integer.parseInt(numbers[col]);
                    mapTileNum[col][row] = num;
                    col++;
                }
                if (col == gp.maxWorldCol) {
                    col = 0;
                    row++;
                }
            }
            br.close();

        } catch (Exception e) {
            e.printStackTrace(); // Affiche l'erreur si le fichier n'est pas trouvé
        }
    }

    public void draw(Graphics2D g2) {
        int col = 0;
        int row = 0;

        while (col < gp.maxWorldCol && row < gp.maxWorldRow) {

            int tileNum = mapTileNum[col][row];

            int worldX = col * gp.TILE_SIZE;
            int worldY = row * gp.TILE_SIZE;

            // Caméra : On calcule la position par rapport au joueur
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = worldY - gp.player.worldY + gp.player.screenY;

            // OPTIMISATION RENDER (On ne dessine que ce qui est à l'écran)
            if(worldX + gp.TILE_SIZE > gp.player.worldX - gp.player.screenX &&
                    worldX - gp.TILE_SIZE < gp.player.worldX + gp.player.screenX &&
                    worldY + gp.TILE_SIZE > gp.player.worldY - gp.player.screenY &&
                    worldY - gp.TILE_SIZE < gp.player.worldY + gp.player.screenY) {

                // REGARDE COMME C'EST PROPRE :
                // On a plus besoin de if(tileNum == 0)...
                // On prend juste la couleur stockée dans la tuile !

                if(tile[tileNum] != null) { // Petite sécurité
                    g2.setColor(tile[tileNum].color);
                    g2.fillRect(screenX, screenY, gp.TILE_SIZE, gp.TILE_SIZE);
                }
            }
            col++;
            if (col == gp.maxWorldCol) {
                col = 0;
                row++;
            }
        }
    }
}