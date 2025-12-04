import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

public class Joueur {

    private double width =80;
    private double height =20;

    public int vitesse =3;



    public Joueur() {this.link = createTopDownLink(1.0);}
    public Joueur(double x,double y){
        this.link =createTopDownLink(1);
        this.setX(x);
        this.setY(y);
    }

    public void setX(double x){this.link.setLayoutX(x);}
    public double getY(){return link.getLayoutY();}

    public void setY(double y){this.link.setLayoutY(y);}
    public double getX(){return link.getLayoutX();}



    // Représentation graphique complète du joueur (sprite).
    // Il est stocké ici afin que la classe Joueur puisse gérer sa position et ses déplacements.
    private Group link;// Ce Group contient toutes les formes créées par createTopDownLink()

    public Group createTopDownLink(double scale) {
        Ellipse corp= new Ellipse(0,0, width/2, height/2);
        Circle tete = new Circle(0,0,15);
        Circle main = new Circle(32,-10,6);
        Rectangle sword = new Rectangle(25,-13 ,15,3);
        sword.setFill(Color.WHITE);
        corp.setFill(Color.DARKOLIVEGREEN);
        tete.setFill(Color.DARKORANGE);
        main.setFill(Color.DEEPPINK);
        sword.setFill(Color.DARKSLATEBLUE);

        Group g = new Group(corp, tete, main, sword);

        return g;}

        public void deplacer(double dx, double dy){
            double LirePositionX =  link.getLayoutX();//lit la position X du nœud dans son conteneur.
            double LirepositionY = link.getLayoutY();//personnage à 200 pixels du bord gauche ET 300 pixels du bord haut ds ZeldaLike

            double calculNewPositionX = LirePositionX + dx;
            double calculNewPositionY = LirepositionY + dy;

            // Applique la position corrigée
            link.setLayoutX(calculNewPositionX);
            link.setLayoutY(calculNewPositionY);}





    public Group getLink() {return link;}

    public double getWidth() {return width;}

    public double getHeight() {return height;}
    public double getRotation(){return this.link.getRotate();}

}