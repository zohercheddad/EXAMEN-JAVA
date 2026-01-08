import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Coin extends Item {

    // =========================
    // Attributs (PRIVATE)
    // =========================
    private int value = 1;

    // =========================
    // Constructeur
    // =========================
    public Coin(double x, double y) {
        super(x, y, 20, 20,1);//vitesse a 1
    }

    // =========================
    // Accesseurs
    // =========================
    @Override
    public int getValue() {
        return value;
    }
}


