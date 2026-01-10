import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

public abstract class GameObject {

    //ToDO: attention: pour plus de lisibilité, mets dans l'ordre: tes arguments, ton/tes constructeurs, tes accesseurs puis tes méthodes.
//Todo: Attention aux règles d'encapsulation


    // =========================
    // Attributs (PRIVATE)
    // =========================
    private double width;
    private double height;
    Group token;
    private boolean enable = true;
    //// ========================= ////


    // =========================
    // Constructeur
    // =========================
    public GameObject(double x, double y, double width, double height) {
        this.width = width;
        this.height = height;
        createToken(x, y);
    }
    //// ========================= ////

    // =========================
    // Accesseurs
    // =========================
    public double getX() { return token.getLayoutX(); }
    public double getY() { return token.getLayoutY(); }

    public void setX(double x) { token.setLayoutX(x); }
    public void setY(double y) { token.setLayoutY(y); }

    public double getRotation() { return token.getRotate(); }
    public void setRotation(double rotation) { token.setRotate(rotation); }

    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public double getXLeft()   { return getX() - width / 2; }
    public double getXRight()  { return getX() + width / 2; }
    public double getYTop()    { return getY() - height / 2; }
    public double getYBottom() { return getY() + height / 2; }

    public boolean isEnable() {return enable;}

    public void setToken(Group token) {
        this.token = token;
    }
    //// ========================= ////

    /*
    // =========================
    // Méthodes
    // =========================
    private void createToken(double x, double y) {
        Ellipse corps = new Ellipse(0, 0, width / 2, height / 2);
        Circle tete = new Circle(0, 0, 15);
        Circle main = new Circle(32, -10, 6);
        Rectangle sword = new Rectangle(25, -13, 15, 3);

        sword.setFill(Color.WHITE);
        corps.setFill(Color.DARKOLIVEGREEN);

        token = new Group(corps, tete, main, sword);
        token.setLayoutX(x);
        token.setLayoutY(y);
    }
*/
    public void disable() {
        enable = false;
        token.setVisible(false);
    }

    public void addToPane(Pane pane) {
        pane.getChildren().add(token);
    }

    public abstract void createToken(double x, double y);
    //// ========================= ////
}




