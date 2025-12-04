/*import javafx.animation.AnimationTimer;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import java.util.Random;*/

import javafx.application.Application;
import javafx.scene.Scene;
//me manque scene input keyCode
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.Group;//de trop chez moi








public class ZeldaLike extends Application {

    private static final int LARGEUR = 800;
    private static final int HAUTEUR = 600;
    private Pane monde;
    private Joueur joueur; //attribut visible partout// Le joueur principal (sprite affiché à l’écran)
    private Joueur joueurDetect;// Un deuxième joueur pour tester / collision / debug

    @Override
    public void start(Stage primaryStage) {
        monde = new Pane();
        Scene scene = new Scene(monde, LARGEUR, HAUTEUR);

        primaryStage.setTitle("Zelda Like - Itération 1");
        primaryStage.setScene(scene);
        primaryStage.show();

        // MUR
        int EPPAISSEUR_MUR = 40;

        Rectangle haut = new Rectangle(0,0 ,LARGEUR,EPPAISSEUR_MUR);
        Rectangle bas = new Rectangle(0,HAUTEUR-EPPAISSEUR_MUR ,LARGEUR,EPPAISSEUR_MUR);
        Rectangle droit= new Rectangle(LARGEUR - EPPAISSEUR_MUR, 0, EPPAISSEUR_MUR, HAUTEUR);
        droit.setFill(Color.DARKBLUE);
        Rectangle gauche = new Rectangle(0, 0 ,EPPAISSEUR_MUR,HAUTEUR);
        gauche.setFill(Color.DARKBLUE);
        Rectangle centre = new Rectangle(300,250,200,50);
        centre.setFill(Color.YELLOWGREEN);

        Rectangle[] Tabmurs = {haut, bas, gauche, droit,centre}; // stocker les mur ds un Tab

        for (Rectangle mur : Tabmurs) {
            mur.setStroke(Color.DARKSALMON); //contour
            mur.setStrokeWidth(5);// epaisseur du contour
            monde.getChildren().add(mur);}

        System.out.println("Mur droit X = " + droit.getX());
        System.out.println("Mur droit Y = " + droit.getY());

        joueur = new Joueur();//initialisation
        // Joueur joueur = new Joueur();// joueur local
        //Group link = joueur.createTopDownLink(1.0);
        Group link = joueur.getLink();
        link.setLayoutX(720);//pt de depart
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
                    if (detectDroit(droit)) {System.out.println("Collision droite !");}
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

        private boolean detectDroit(Rectangle droit){
        double posJoueurX = joueur.getLink().getLayoutX();
        double posJoueurH = joueur.getHeight();
        double posJoueurW = joueur.getWidth();

        double posMur = droit.getX();

        if (posJoueurX + posJoueurH>= posMur){
            return true;}else{
            return false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}