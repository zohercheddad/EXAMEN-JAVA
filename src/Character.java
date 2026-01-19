import java.util.List;

/**
 * Character = tout personnage mobile (Joueur ou Monster).
 * Hérite de GameObject : a donc un token, des dimensions, et des bornes AABB.
 *
 * Responsabilités :
 * - Gestion de la vitesse de déplacement
 * - Détection des collisions avec prise en compte de la rotation
 * - Repositionnement automatique en cas de collision
 * - Délégation du comportement spécifique via onCollideWith()
 */
public abstract class Character extends GameObject {

    // =========================
    // Attribut
    // =========================
    /**
     * Vitesse "de base" utilisée par le clavier / IA pour générer dx/dy.
     * Exemple : vitesse=3 → le personnage se déplace de 3 pixels par frame
     */
    private int vitesse;

    // =========================
    // Constructeur
    // =========================
    /**
     * Construit un personnage mobile avec position, dimensions et vitesse.
     *
     * @param x Position X initiale (centre)
     * @param y Position Y initiale (centre)
     * @param width Largeur du personnage
     * @param height Hauteur du personnage
     * @param vitesse Vitesse de déplacement (en pixels/frame)
     */
    public Character(double x, double y, double width, double height, int vitesse) {
        super(x, y, width, height); // Initialise la partie GameObject (dimensions + createToken)
        setVitesse(vitesse);        // Initialise la vitesse (avec validation)
    }

    // =========================
    // Accesseurs / Mutateurs
    // =========================

    public int getVitesse() {
        return vitesse;
    }

    /**
     * Modifie la vitesse avec validation.
     *
     * @param vitesse Nouvelle vitesse (doit être >= 0)
     * @throws IllegalArgumentException si vitesse < 0
     */
    public void setVitesse(int vitesse) {
        if (vitesse < 0) {
            throw new IllegalArgumentException("vitesse doit être >= 0");
        }
        this.vitesse = vitesse;
    }

    // =========================
    // Méthodes "collision" : rotation-aware
    // =========================

    /**
     * Calcule la demi-largeur de collision en tenant compte de la rotation.
     *
     * Rotation 0° ou 180° (Nord/Sud) : largeur normale
     * Rotation 90° ou 270° (Est/Ouest) : largeur = hauteur (inversion)
     *
     * Pourquoi ? Un personnage de 80×20 qui tourne à 90° occupe 20×80 !
     *
     * @return Demi-largeur effective pour les collisions
     */
    private double demiLargeurCollision() {
        double r = getToken().getRotate();
        return (r == 0 || r == 180) ? getWidth() / 2.0 : getHeight() / 2.0;
    }

    /**
     * Calcule la demi-hauteur de collision en tenant compte de la rotation.
     *
     * Rotation 0° ou 180° (Nord/Sud) : hauteur normale
     * Rotation 90° ou 270° (Est/Ouest) : hauteur = largeur (inversion)
     *
     * @return Demi-hauteur effective pour les collisions
     */
    private double demiHauteurCollision() {
        double r = getToken().getRotate();
        return (r == 0 || r == 180) ? getHeight() / 2.0 : getWidth() / 2.0;
    }

    /**
     * Redéfinit les bornes AABB du personnage en tenant compte de la rotation.
     *
     * Important : Ces méthodes SURCHARGENT celles de GameObject pour gérer
     * l'inversion des dimensions lors des rotations à 90° et 270°.
     */
    @Override
    public double getXLeft()   { return getX() - demiLargeurCollision(); }

    @Override
    public double getXRight()  { return getX() + demiLargeurCollision(); }

    @Override
    public double getYTop()    { return getY() - demiHauteurCollision(); }

    @Override
    public double getYBottom() { return getY() + demiHauteurCollision(); }

    // =========================
    // Déplacement + résolution des collisions
    // =========================

    /**
     * Déplace le personnage et gère les collisions de manière centralisée.
     *
     * Stratégie (amélioration de l'approche prof) :
     * 1) Applique le mouvement demandé (translation + rotation)
     * 2) Teste les collisions avec tous les objets du monde
     * 3) En cas de collision : repositionne automatiquement au bord de l'objet
     * 4) Appelle onCollideWith(go) pour les comportements spécifiques (dégâts, items, etc.)
     *
     * Avantage : Le repositionnement fonctionne pour TOUS les personnages (Joueur ET Monstres)
     * sans dupliquer le code dans chaque classe.
     *
     * @param dx Translation horizontale demandée (ex: +3 droite, -3 gauche)
     * @param dy Translation verticale demandée (ex: +3 bas, -3 haut)
     * @param rotation Orientation du sprite (0=Nord, 90=Est, 180=Sud, 270=Ouest)
     * @param gos Liste de tous les GameObject du monde (murs, items, monstres...)
     */
    public void move(double dx, double dy, double rotation, List<GameObject> gos) {

        // 1) Appliquer la translation + rotation
        setX(getX() + dx);
        setY(getY() + dy);
        getToken().setRotate(rotation);

        // Récupération des demi-dimensions (ajustées selon rotation)
        double demiW = demiLargeurCollision();
        double demiH = demiHauteurCollision();

        // 2) Vérifier collisions + 3) Repositionner au bord + 4) Appeler le comportement spécifique
        for (GameObject go : gos) {
            // Traiter uniquement les objets valides (pas soi-même et objets actifs)
            if (go != this && go.isEnable()) {

                // Test de collision par côté + repositionnement immédiat
                if (collideLeft(go)) {
                    setX(go.getXRight() + demiW);   // Se place à droite du bord droit de go
                    onCollideWith(go);              // Comportement spécifique (changeDirection, dégâts, etc.)

                } else if (collideRight(go)) {
                    setX(go.getXLeft() - demiW);    // Se place à gauche du bord gauche de go
                    onCollideWith(go);

                } else if (collideTop(go)) {
                    setY(go.getYBottom() + demiH);  // Se place sous le bord bas de go
                    onCollideWith(go);

                } else if (collideBottom(go)) {
                    setY(go.getYTop() - demiH);     // Se place au-dessus du bord haut de go
                    onCollideWith(go);
                }
            }
        }
    }

    // =========================
    // Tests de collision "par côté"
    // =========================

    /**
     * Teste si le CÔTÉ GAUCHE du personnage touche l'objet.
     *
     * Conditions :
     * - Le centre vertical du personnage est dans la plage verticale de l'objet
     * - Le bord gauche du personnage est dans la zone horizontale de l'objet
     *
     * @param elem L'objet à tester (mur, item, monstre...)
     * @return true si collision par la gauche
     */
    public boolean collideLeft(GameObject elem) {
        if (!elem.isEnable()) return false;

        double xGauchePerso = getXLeft();
        return getY() >= elem.getYTop()
                && getY() <= elem.getYBottom()
                && xGauchePerso <= elem.getXRight()
                && xGauchePerso >= elem.getXLeft();
    }

    /**
     * Teste si le CÔTÉ DROIT du personnage touche l'objet.
     *
     * @param elem L'objet à tester
     * @return true si collision par la droite
     */
    public boolean collideRight(GameObject elem) {
        if (!elem.isEnable()) return false;

        return getY() >= elem.getYTop()
                && getY() <= elem.getYBottom()
                && getXRight() >= elem.getXLeft()
                && getXRight() <= elem.getXRight();
    }

    /**
     * Teste si le CÔTÉ HAUT du personnage touche l'objet.
     *
     * @param elem L'objet à tester
     * @return true si collision par le haut
     */
    public boolean collideTop(GameObject elem) {
        if (!elem.isEnable()) return false;

        return getX() >= elem.getXLeft()
                && getX() <= elem.getXRight()
                && getYTop() <= elem.getYBottom()
                && getYTop() >= elem.getYTop();
    }

    /**
     * Teste si le CÔTÉ BAS du personnage touche l'objet.
     *
     * @param elem L'objet à tester
     * @return true si collision par le bas
     */
    public boolean collideBottom(GameObject elem) {
        if (!elem.isEnable()) return false;

        return getX() >= elem.getXLeft()
                && getX() <= elem.getXRight()
                && getYBottom() >= elem.getYTop()
                && getYBottom() <= elem.getYBottom();
    }

    // =========================
    // Contrat POO
    // =========================

    /**
     * Méthode abstraite : définit le comportement spécifique en cas de collision.
     *
     * IMPORTANT : Le repositionnement est déjà géré par move() !
     * Cette méthode sert uniquement aux comportements additionnels.
     *
     * Exemples d'implémentation :
     * - Joueur : ramasse un item (si c'est un Item)
     * - Monster : change de direction + inflige des dégâts (si c'est le joueur)
     *
     * @param go L'objet avec lequel il y a eu collision
     */
    public abstract void onCollideWith(GameObject go);
}