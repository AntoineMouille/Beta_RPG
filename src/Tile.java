import java.awt.image.BufferedImage;
import java.awt.Color; // Ajout de l'import Color

public class Tile {

    public BufferedImage image;
    public boolean collision = false;

    // On ajoute ça pour gérer l'affichage temporaire sans images
    public Color color;
}