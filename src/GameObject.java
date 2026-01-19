import javafx.scene.Group;       // Conteneur JavaFX : regroupe plusieurs formes (Rectangle, Circle, etc.)
import javafx.scene.layout.Pane; // Monde JavaFX (on y ajoute les tokens)

/**
 * Classe abstraite : base commune de tous les objets du jeu (Mur, Joueur, Monster, Item, ...)
 * Représente tout élément présent sur la carte.
 */
public abstract class GameObject {

    // =========================
    // Attributs
    // =========================
    private double width;   // Largeur logique de l'objet
    private double height;  // Hauteur logique de l'objet

    // Représentation visuelle (JavaFX). Doit être initialisée dans createToken(...)
    private Group token;

    // Actif par défaut : visible + pris en compte pour les collisions
    private boolean enable = true;

    // =========================
    // Constructeur
    // =========================
    /**
     * Construit un GameObject avec position et dimensions.
     * Force la création du token graphique via createToken(x,y).
     *
     * @param x Position X initiale (centre de l'objet)
     * @param y Position Y initiale (centre de l'objet)
     * @param width Largeur de l'objet
     * @param height Hauteur de l'objet
     */
    public GameObject(double x, double y, double width, double height) {
        this.width = width;
        this.height = height;
        createToken(x, y); // Contrat : la classe fille doit y construire et affecter token
    }

    // =========================
    // Accesseurs / Mutateurs
    // =========================

    public double getWidth()  { return width; }
    public double getHeight() { return height; }

    /**
     * Position X : pas d'attribut x -> on récupère la position via token.layoutX
     * Opérateur ternaire : condition ? valeur_si_vrai : valeur_si_faux
     */
    public double getX() {
        return (token == null) ? 0 : token.getLayoutX();
    }

    /**
     * Position Y : pas d'attribut y -> on récupère la position via token.layoutY
     */
    public double getY() {
        return (token == null) ? 0 : token.getLayoutY();
    }

    /**
     * Modifie la position X.
     * Sécurité : évite NullPointerException si setX est appelé avant createToken
     */
    public void setX(double x) {
        if (token != null) token.setLayoutX(x);
    }

    /**
     * Modifie la position Y.
     * Sécurité : évite NullPointerException si setY est appelé avant createToken
     */
    public void setY(double y) {
        if (token != null) token.setLayoutY(y);
    }

    public boolean isEnable() {
        return enable;
    }

    /**
     * Désactive / active l'objet.
     * Synchronise la logique (enable) et l'affichage (visible/invisible).
     */
    public void setEnable(boolean enable) {
        this.enable = enable;
        if (token != null) token.setVisible(enable);
    }

    public Group getToken() {
        return token;
    }

    /**
     * Accessible aux classes filles uniquement (Mur/Joueur/Monster/Item) pour initialiser token.
     */
    protected void setToken(Group token) {
        this.token = token;
    }

    // =========================
    // Méthodes "moteur" : bornes de collision (AABB)
    // =========================
    /**
     * Convention : (x,y) est le centre logique de l'objet
     * Les bornes sont donc : centre +/- largeur/2, hauteur/2
     *
     * AABB = Axis-Aligned Bounding Box (boîte de collision alignée sur les axes)
     */

    public double getXLeft()   { return getX() - width / 2.0; }
    public double getXRight()  { return getX() + width / 2.0; }
    public double getYTop()    { return getY() - height / 2.0; }
    public double getYBottom() { return getY() + height / 2.0; }

    // =========================
    // Méthode utilitaire : ajout au monde
    // =========================
    /**
     * Ajoute la représentation visuelle (token) au Pane JavaFX.
     *
     * @param pane Le monde JavaFX dans lequel ajouter l'objet
     * @throws IllegalStateException si token n'a pas été initialisé (fail fast)
     */
    public void addToPane(Pane pane) {
        if (token == null) {
            // Fail fast : erreur claire si une classe fille oublie d'initialiser le token
            throw new IllegalStateException("token est null : createToken doit initialiser token");
        }
        pane.getChildren().add(token);
    }

    // =========================
    // Contrat POO
    // =========================
    /**
     * Méthode abstraite : oblige chaque classe fille à définir sa représentation visuelle.
     * Doit construire le Group graphique et appeler setToken(group).
     *
     * @param x Position X initiale
     * @param y Position Y initiale
     */
    public abstract void createToken(double x, double y);
}
