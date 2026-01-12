import javafx.scene.Group;
import javafx.scene.paint.Color;

import javafx.scene.shape.Circle;

public class Coeur extends Item {

    private static final int BONUS_VIE = 1000;

    public Coeur(double x, double y) {
        super(x, y, 30, 30,BONUS_VIE);
    }

    @Override
    public void createToken(double x, double y) {
        Group g = new Group();

        // Deux cercles pour le haut du cœur
        Circle left = new Circle(10, 10, 10, Color.RED);
        Circle right = new Circle(20, 10, 10, Color.RED);

        // Triangle inversé (simplifié avec un cercle étiré)
        Circle bottom = new Circle(15, 22, 12, Color.RED);

        g.getChildren().addAll(left, right, bottom);

        g.setLayoutX(x);
        g.setLayoutY(y);

        this.token = g;
    }


   public void appliquerEffet(Joueur joueur) {

        if (!isEnable()) return;


        joueur.ajouterVie(BONUS_VIE);
        disable(); // désactive + cache le cœur
    }
}
