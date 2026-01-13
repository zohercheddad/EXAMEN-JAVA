import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;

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
        // comportement par défaut rien
    }

    @Override
   public void createToken(double x, double y) {
        System.out.println("createToken MazeExplorer invoqué");

        Circle body = new Circle(20);
        body.setFill(Color.RED);
       body.setStroke(Color.BLACK);
       body.setStrokeWidth(2.5);

        Circle eye = new Circle(7);
        eye.setFill(Color.LIMEGREEN);
        eye.setCenterY(-16);

        Circle pupile = new Circle(3);
        pupile.setFill(Color.BLACK);
        pupile.setCenterY(-19);


        Group g = new Group(body, eye,pupile);


        for (int k = 0; k < 6; k++) {
            if (k % 2 == 0) {
                Ellipse queue = new Ellipse(0, k * 10 +20, 3, 5);
                queue.setFill(Color.LIMEGREEN);
                queue.setStroke(Color.RED);
                queue.setStrokeWidth(1.5);
                g.getChildren().add(queue);

            } else {
                Ellipse queue  = new Ellipse(0, k * 10 +20, 3, 5);
                queue.setFill(Color.RED);
                queue.setStroke(Color.LIMEGREEN);
                queue.setStrokeWidth(1.5);
                g.getChildren().add(queue);
            }
        }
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
