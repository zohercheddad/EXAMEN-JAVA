
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

/**
 * Joueur = personnage contrôlé par le clavier.
 * Hérite de Character : a donc une vitesse, un système de collision, et un déplacement.
 *
 * Responsabilités :
 * - Gestion des points de vie
 * - Gestion du score (points)
 * - Ramassage des items (pièces, rubis)
 * - Réception de dégâts avec effet de recul
 */
public class Joueur extends Character {

    // =========================
    // État du joueur
    // =========================
    private int live = 100;     // Points de vie (10 par défaut)
    private int points = 0;    // Score du joueur

    // =========================
    // Constructeur
    // =========================
    /**
     * Crée un joueur avec position initiale.
     * Dimensions : 80×20 (largeur × hauteur)
     * Vitesse : 3 pixels/frame
     *
     * @param x Position X initiale (centre)
     * @param y Position Y initiale (centre)
     */
    public Joueur(double x, double y) {
        super(x, y, 80, 20, 3); // width=80, height=20, vitesse=3
    }

    // =========================
    // Getters pour le HUD (Main.java)
    // =========================

    public int getLive() {
        return live;
    }

    public int getPoints() {
        return points;
    }

    public double getRotation() {
        return getToken().getRotate();
    }

    // =========================
    // Token Joueur (représentation visuelle)
    // =========================

    @Override
    public void createToken(double x, double y) {
        System.out.println("Méthode createToken du joueur appelée");

        // Corps du joueur (ellipse)
        Ellipse corp = new Ellipse(0, 0, getWidth() / 2, getHeight() / 2);
        corp.setFill(Color.DARKOLIVEGREEN);

        // Tête
        Circle tete = new Circle(0, 0, 15);

        // Main
        Circle main = new Circle(32, -10, 6);

        // Épée
        Rectangle sword = new Rectangle(25, -13, 15, 3);
        sword.setFill(Color.WHITE);

        // Assemblage de toutes les formes
        Group g = new Group(corp, tete, main, sword);
        g.setLayoutX(x);
        g.setLayoutY(y);

        setToken(g); // IMPORTANT : initialise token (sinon null)
    }

    // =========================
    // Gestion des items
    // =========================

    /**
     * Ramasse un item : le désactive et ajoute sa valeur au score.
     *
     * @param i L'item à ramasser (Coin ou Ruby)
     */
    public void drop(Item i) {
        i.disable();            // Désactive l'item (invisible + plus de collision)
        points += i.getValue(); // Ajoute la valeur de l'item au score
    }

    // =========================
    // Gestion des dégâts
    // =========================

    /**
     * Fait subir des dégâts au joueur avec effet de recul.
     *
     * Comportement :
     * 1. Retire x points de vie (ne descend jamais sous 0)
     * 2. Fait reculer le joueur de 10 pixels dans la direction opposée à son regard
     *
     * @param x Nombre de points de vie à retirer
     */
    public void reciveDamages(int x) {
        // Retrait des points de vie (minimum 0)
        live = Math.max(0, live - x);

        // Effet de recul : 10 pixels dans la direction opposée
        double r = getRotation();

        if (r == 0) {
            // Regarde Nord (haut) → recule vers le bas
            setY(getY() + 10);
        }
        else if (r == 180) {
            // Regarde Sud (bas) → recule vers le haut
            setY(getY() - 10);
        }
        else if (r == 90) {
            // Regarde Est (droite) → recule vers la gauche
            setX(getX() - 10);
        }
        else if (r == 270) {
            // Regarde Ouest (gauche) → recule vers la droite
            setX(getX() + 10);
        }
    }

    // =========================
    // Gestion des collisions (implémentation de Character)
    // =========================

    /**
     * Comportement spécifique du joueur lors d'une collision.
     *
     * Note importante : Le repositionnement est déjà géré par Character.move().
     * Cette méthode gère uniquement les comportements additionnels.
     *
     * Comportements :
     * - Si collision avec un Item → ramasser l'item (drop)
     * - Si collision avec autre chose (mur, monstre) → rien (déjà repositionné)
     *
     * @param go L'objet avec lequel il y a eu collision
     */
    @Override
    public void onCollideWith(GameObject go) {
        if (go instanceof Item) {
            drop((Item) go);
        }
        // Pas besoin de repositionner : Character.move() s'en est déjà occupé !
    }
}