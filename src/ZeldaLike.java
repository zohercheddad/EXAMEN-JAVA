import javafx.animation.AnimationTimer;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import java.util.Random;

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
    /*private Joueur joueurDetect;// Un deuxième joueur pour tester / collision / debug*/
    private  Rectangle [] murs;

    @Override
    public void start(Stage primaryStage) {
        monde = new Pane();
        Scene scene = new Scene(monde, LARGEUR, HAUTEUR);

        primaryStage.setTitle("Zelda Like - Itération 1");
        primaryStage.setScene(scene);
        primaryStage.show();

        // MUR
        int EPPAISSEUR_MUR = 40;

        Rectangle murHaut = new Rectangle(0,0 ,LARGEUR,EPPAISSEUR_MUR);
        Rectangle murBas = new Rectangle(0,HAUTEUR-EPPAISSEUR_MUR ,LARGEUR,EPPAISSEUR_MUR);
        Rectangle murDroit= new Rectangle(LARGEUR - EPPAISSEUR_MUR, 0, EPPAISSEUR_MUR, HAUTEUR);
        murDroit.setFill(Color.DARKBLUE);
        Rectangle murGauche = new Rectangle(0, 0 ,EPPAISSEUR_MUR,HAUTEUR);
        murGauche.setFill(Color.DARKBLUE);
        Rectangle murCentre = new Rectangle(300,250,200,50);
        murCentre.setFill(Color.YELLOWGREEN);

        Rectangle[] Tabmurs = {murHaut,murBas, murGauche, murDroit,murCentre}; // stocker les mur ds un Tab

        for (Rectangle murs : Tabmurs) {
            murs.setStroke(Color.DARKSALMON); //contour
            murs.setStrokeWidth(5);// epaisseur du contour
            monde.getChildren().add(murs);}

        System.out.println("Mur droit X = " + murDroit.getX());
        System.out.println("Mur droit Y = " + murDroit.getY());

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
                    if (quelPosition(link)) {
                        System.out.println("→ Orientation verticale  détectée");
                    } else {
                        System.out.println("→ Orientation  horizontale détectée");
                    }
                    System.out.println("---------------------------------------------------");


                    break;

                case RIGHT:
                    System.out.println("Flèche droite appuyée");
                    joueur.deplacer(5, 0);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(90);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    if (detectDroit(murDroit)) {System.out.println("Collision droite !");}
                    if (quelPosition(link)) {
                        System.out.println("→ Orientation verticale  détectée");
                    } else {
                        System.out.println("→ Orientation  horizontale détectée");
                    }
                    System.out.println("---------------------------------------------------");
                    break;

                case UP:
                    System.out.println("Flèche haut appuyée");
                    joueur.deplacer(0, -5);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(0);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    if (detectDroit(murDroit)) {System.out.println("Collision droite !");}
                    if (quelPosition(link)) {
                        System.out.println("→ Orientation verticale  détectée");
                       // System.out.println("largeurREEL :"+link.getLargeurREEl);
                    } else {
                        System.out.println("→ Orientation  horizontale détectée");
                    }
                    System.out.println("---------------------------------------------------");
                    break;

                case DOWN:
                    System.out.println("Flèche bas appuyée");
                    joueur.deplacer(0, 5);
                    System.out.println("Position joueur : x=" + joueur.getX() + " y=" + joueur.getY());
                    link.setRotate(180);
                    System.out.println("Orientation : " + link.getRotate() + "°");
                    if (quelPosition(link)) {
                        System.out.println("→ Orientation verticale  détectée");
                    } else {
                        System.out.println("→ Orientation  horizontale détectée");
                    }
                    System.out.println("---------------------------------------------------");
                    break;
            }
        }); //ATTENTION a la fermeture setOnKeyPressed
    }
    public boolean quelPosition(Group link) {
        double angle = link.getRotate();
        if (angle == 90 || angle == 270) {
            System.out.println("vertical");
            return true;
        } else {
            System.out.println("horizontal");
            return false;
        }
    }



    private boolean detectDroit(Rectangle droit){
        double posJoueurX = joueur.getLink().getLayoutX();
        double posJoueurH = joueur.getHeight();
        double posJoueurW = joueur.getWidth();


        double largeurREEL;
        double angle =joueur.getLink().getRotate();
        if (angle==0||angle==180){
            largeurREEL= joueur.getWidth();}else{largeurREEL= joueur.getHeight();
        }
        double hauteurREEL;
        if(angle==180||angle==0){
            hauteurREEL =joueur.getHeight();}else {hauteurREEL=joueur.getWidth();
        }
        double posMur = droit.getX();

        if (joueur.getX() + largeurREEL> posMur){
            return true;}else{
            return false;
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}