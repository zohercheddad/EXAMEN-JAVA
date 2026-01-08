import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;


public class Joueur extends Character {

    // =========================
    // Attributs (PRIVATE)
    // =========================
    private int live = 10;
    private int points = 0;

    // =========================
    // Constructeur
    // =========================
    public Joueur(double x, double y) {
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

    // =========================
    // Méthodes
    // =========================
    public void drop(Item i) {
        i.disable();
        points += i.getValue();
    }

    public void receiveDamages(int damage) {
        live = Math.max(0, live - damage);

        switch ((int) getRotation()) {
            case 0:   setY(getY() + 10); break;
            case 90:  setX(getX() - 10); break;
            case 180: setY(getY() - 10); break;
            case 270: setX(getX() + 10); break;
        }
    }

    @Override
    public void onCollideWith(GameObject go) {

        if (go instanceof Item) {
            drop((Item) go);
        }
        else if (go instanceof Monster) {
            receiveDamages(2);
        }

        repositionAbout(go);
    }

    private void repositionAbout(GameObject go) {

        double actualWidth =
                (getRotation() == 0 || getRotation() == 180)
                        ? getWidth()
                        : getHeight();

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
}
