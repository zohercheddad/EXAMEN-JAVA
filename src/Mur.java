import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Mur extends GameObject {
    public Mur(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    @Override
    public void createToken(double x, double y) {
        Rectangle r = new Rectangle(getWidth(), getHeight());
        r.setFill(Color.DARKOLIVEGREEN);
        r.setStroke(Color.BLACK);

        Group g = new Group(r);
        g.setLayoutX(x);
        g.setLayoutY(y);

        setToken(g);
    }
}
