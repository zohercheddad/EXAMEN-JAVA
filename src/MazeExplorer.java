import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;

public class MazeExplorer extends Character {

    // =========================
    // Attributs
    // =========================
    private List<Point2D> learnedPath = new ArrayList<>();
    private int pathIndex = 0;
    private boolean learning = true;   // pour l’instant, on ne l’utilise pas vraiment


    // =========================
    // Constructeur
    // =========================
    public MazeExplorer(double x, double y) {
        super(x, y, 40, 40, 3); // même constructeur que Monster
    }
    @Override
    public void onCollideWith(GameObject go) {
        // comportement par défaut  rien
    }

    @Override
   public void createToken(double x, double y) {
        System.out.println("createToken MazeExplorer appelé");

        Circle body = new Circle(20);
        body.setFill(Color.RED);

        Circle eye = new Circle(5);
        eye.setFill(Color.LIMEGREEN);
        eye.setCenterY(-5);

        Group g = new Group(body, eye);
        g.setLayoutX(x);
        g.setLayoutY(y);

        this.token = g;
    }

    // =========================
    // Déplacement principal
    // =========================
 /*   @Override
    public void resolveMove(List<GameObject> gos) {
        // Pour l’instant : même comportement qu’un Monster normal
        super.resolveMove(gos);
    }
*/
    // (on ajoutera plus tard l’IA : explorer() / suivreChemin())
}
