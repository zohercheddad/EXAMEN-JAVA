import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

/**
 * Classe Joueur
 * -------------
 * Représente le joueur contrôlé par le clavier.
 * Hérite de Character.
 */
public class Joueur extends Character {

    // =========================
    // Attributs (PRIVATE)
    // =========================
    private int live = 10;      // points de vie du joueur
    private int points = 0;     // score du joueur


    // =========================
    // Constructeur
    // =========================
    /**
     * Constructeur du joueur
     * @param x position X initiale
     * @param y position Y initiale
     */
    public Joueur(double x, double y) {
        // largeur = 80, hauteur = 20, vitesse = 5
        super(x, y, 80, 20, 5);
    }


    // =========================
    // Accesseurs
    // =========================
    public int getLive() {
        return live;
    }

    public int getPoints() {
        return points;
    }

    /**
     * Ajoute de la vie au joueur
     * @param value nombre de points de vie à ajouter
     */
    public void ajouterVie(int value) {
        live += value;
    }


    // =========================
    // Méthodes métier
    // =========================

    /**
     * Ramassage d’un item
     */
    public void drop(Item i) {
        i.disable();
        points += i.getValue();
    }

    /**
     * Réception de dégâts
     * @param damage nombre de points retirés
     */
    public void receiveDamages(int damage) {
        // Empêche les points de vie négatifs
        live = Math.max(0, live - damage);

        // Recul selon l’orientation actuelle
        switch ((int) getRotation()) {
            case 0:   setY(getY() + 10); break;   // nord
            case 90:  setX(getX() - 10); break;   // est
            case 180: setY(getY() - 10); break;   // sud
            case 270: setX(getX() + 10); break;   // ouest
        }
    }


    // =========================
    // Gestion des collisions
    // =========================

    /*@Override
    public void onCollideWith(GameObject go) {

        // Collision avec un item
        if (go instanceof Item) {
            drop((Item) go);
        }
        // Collision avec un monstre
        else if (go instanceof Monster) {
            receiveDamages(2);
        }

        // Repositionnement après collision
        repositionAbout(go);
    }
*/
    @Override
    public void onCollideWith(GameObject go) {

        if (go instanceof Coeur) {
            ajouterVie(1000);
            go.disable();
        }
        else if (go instanceof Item) {
            drop((Item) go);
        }
        else if (go instanceof Monster) {
            receiveDamages(2);
        }

        repositionAbout(go);
    }


    /**
     * Repositionne le joueur correctement
     * après une collision
     */
    private void repositionAbout(GameObject go) {

        // Largeur réelle selon l’orientation
        double actualWidth =
                (getRotation() == 0 || getRotation() == 180)
                        ? getWidth()
                        : getHeight();

        // Hauteur réelle selon l’orientation
        double actualHeight =
                (getRotation() == 0 || getRotation() == 180)
                        ? getHeight()
                        : getWidth();

        if (collideLeft(go)) {
            setX(go.getXRight() + actualWidth / 2 + 1);
        }
        else if (collideRight(go)) {
            setX(go.getXLeft() - actualWidth / 2 - 1);
        }
        else if (collideTop(go)) {
            setY(go.getYBottom() + actualHeight / 2 + 1);
        }
        else if (collideBottom(go)) {
            setY(go.getYTop() - actualHeight / 2 - 1);
        }
    }


    // =========================
    // Création graphique
    // =========================
    /**
     * Création du visuel du joueur
     * Méthode imposée par GameObject
     */
    @Override
    public void createToken(double x, double y) {


        Ellipse corps = new Ellipse(0, 0, getWidth() / 2, getHeight() / 2);
        Circle tete = new Circle(0,  0, 15);
        tete.setFill(Color.BEIGE);
        Circle main = new Circle(32, -10, 6);
        Rectangle sword = new Rectangle(25, -13, 15, 3);

        sword.setFill(Color.WHITE);
        corps.setFill(Color.DARKOLIVEGREEN);
        tete.setFill(Color.DARKORANGE);
        main.setFill(Color.DEEPPINK);
        sword.setFill(Color.DARKSLATEBLUE);
        System.out.println(getHeight());

        // Assemblage du joueur
        Group g = new Group(corps, tete, main, sword);

        // Positionnement dans la scène
        g.setLayoutX(x);
        g.setLayoutY(y);

        // Enregistrement du visuel (encapsulation respectée)
        setToken(g);
    }
}