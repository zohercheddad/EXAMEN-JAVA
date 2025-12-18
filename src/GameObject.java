import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

public abstract class GameObject {

    public void setX(double x){this.token.setLayoutX(x);}
    public void setY(double y){this.token.setLayoutY(y);}
    public double getY(){return token.getLayoutY();}
    public double getX(){return token.getLayoutX();}
    double width;
    double height;
    private Group token;
    boolean enable = true;
    public GameObject(double x, double y, double width, double height){
        createToken(x,y,width,height);
        this.width = width;
        this.height = height;
    }
    void createToken(double x, double y) {
        System.out.println("Méthode créateToken du joueur appelée");
        // double width;
        //double height;
        Ellipse corp= new Ellipse(0,0, width/2, height/2);
        Circle tete = new Circle(0,0,15);
        Circle main = new Circle(32,-10,6);
        Rectangle sword = new Rectangle(25,-13 ,15,3);
        sword.setFill(Color.WHITE);
        corp.setFill(Color.DARKOLIVEGREEN);
        this.token = new Group(corp, tete, main, sword);
        this.token.setLayoutX(x);
        this.token.setLayoutY(y);
    }
    void createToken(double x, double y, double width,double height) {
        System.out.println("Méthode créateToken du joueur appelée");
       // double width;
        //double height;
        Ellipse corp= new Ellipse(0,0, width/2, height/2);
        Circle tete = new Circle(0,0,15);
        Circle main = new Circle(32,-10,6);
        Rectangle sword = new Rectangle(25,-13 ,15,3);
        sword.setFill(Color.WHITE);
        corp.setFill(Color.DARKOLIVEGREEN);
        this.token = new Group(corp, tete, main, sword);
        this.token.setLayoutX(x);
        this.token.setLayoutY(y);
    }
    public void addToPane(Pane pane) {
        pane.getChildren().add(this.token);
    }
}
