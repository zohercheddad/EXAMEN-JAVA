import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Classe Mur
 * ----------
 * Représente un obstacle fixe.
 * Hérite de GameObject.
 */
public class Mur extends GameObject {

    // =========================
    // Constructeur
    // =========================
    /**
     * @param x position X du centre du mur
     * @param y position Y du centre du mur
     * @param width largeur du mur
     * @param height hauteur du mur
     */
    public Mur(double x, double y, double width, double height) {
        super(x, y, width, height);
    }


    // =========================
    // Création graphique
    // =========================
    /**
     * Création du visuel du mur
     * Méthode imposée par GameObject
     */
    @Override
    public void createToken(double x, double y) {

        // Rectangle centré sur (0,0)
        Rectangle rect = new Rectangle(
                -getWidth() / 2,
                -getHeight() / 2,
                getWidth(),
                getHeight()
        );

        // Couleur du mur
        rect.setFill(Color.DARKOLIVEGREEN);

        // Groupe graphique
        Group g = new Group(rect);

        // Positionnement dans la scène
        g.setLayoutX(x);
        g.setLayoutY(y);

        // Enregistrement du visuel (encapsulation)
        setToken(g);
    }
}

