import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.util.Random;


public class ZeldaLike extends Application {

    private static final int LARGEUR = 800;
    private static final int HAUTEUR = 600;
    private Pane monde;



    @Override
    public void start(Stage primaryStage) {
        monde = new Pane();
        Scene scene = new Scene(monde, LARGEUR, HAUTEUR);

        primaryStage.setTitle("Zelda Like - Itération 1");
        primaryStage.setScene(scene);
        primaryStage.show();

        // MUR
        int EPPAISSEUR_MUR = 50;

        Rectangle haut = new Rectangle(0,0 ,LARGEUR,EPPAISSEUR_MUR);
        Rectangle bas = new Rectangle(0,HAUTEUR-EPPAISSEUR_MUR ,LARGEUR,EPPAISSEUR_MUR);
        Rectangle droit= new Rectangle(LARGEUR - EPPAISSEUR_MUR, EPPAISSEUR_MUR, EPPAISSEUR_MUR, HAUTEUR);
        droit.setFill(Color.DARKBLUE);
        Rectangle gauche = new Rectangle(0, EPPAISSEUR_MUR,EPPAISSEUR_MUR,HAUTEUR);
        gauche.setFill(Color.DARKBLUE);

        Rectangle[] Tabmurs = {haut, bas, gauche, droit,}; // stocker les mur ds un Tab

        for (Rectangle mur : Tabmurs) {
            mur.setStroke(Color.DARKSALMON); //contour
            mur.setStrokeWidth(5);// epaisseur du contour
            monde.getChildren().add(mur);}

        System.out.println("Mur droit X = " + droit.getX());
        System.out.println("Mur droit Y = " + droit.getY());

/*public boolean detectDroit(droit){
    if (joueur.getX()>= 750)
        return True; }  £%+`*/

        Joueur joueur = new Joueur();
        //Group link = joueur.createTopDownLink(1.0);
        Group link = joueur.getLink();
        link.setLayoutX(200);//pt de depart
        link.setLayoutY(300);
        monde.getChildren().add(link);

        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case LEFT:
                    System.out.println("Flèche gauche appuyée");
                    joueur.deplacer(-5, 0);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(270);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    System.out.println("---------------------------------------------------");
                    break;

                case RIGHT:
                    System.out.println("Flèche droite appuyée");
                    joueur.deplacer(5, 0);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(90);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    System.out.println("---------------------------------------------------");
                    break;

                case UP:
                    System.out.println("Flèche haut appuyée");
                    joueur.deplacer(0, -5);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(0);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    System.out.println("---------------------------------------------------");
                    break;

                case DOWN:
                    System.out.println("Flèche bas appuyée");
                    joueur.deplacer(0, 5);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(180);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    System.out.println("---------------------------------------------------");
                    break;
            }
        }); //ATTENTION a la fermeture setOnKeyPressed
    }


    public static void main(String[] args) {
        launch(args);
    }
}