# Documentation technique — Système de personnage (ZeldaLike EPFC)



Hyrule Kingdom Crest
![Hyrule Kingdom Crest.jpg](../../Hyrule%20Kingdom%20Crest.jpg)





Ce document décrit la création du personnage, la structure de la classe Joueur,
la construction du sprite (Group), les getters/setters, la gestion du déplacement
et l’intégration avec `setOnKeyPressed` dans la classe principale `ZeldaLike`.

---

## 1. Création du personnage

Le joueur est représenté par une classe `Joueur` qui encapsule :

- un sprite graphique (`Group link`)
- la logique de construction du personnage (`createTopDownLink`)
- la gestion de la position (`getX`, `getY`)
- le déplacement (`deplacer`)

Cette classe est responsable de son état interne.

### Attributs principaux

```java
private double width = 80, height = 20;
private Group link; // Sprite interne du joueur
2. Construction graphique du personnage (sprite)

Le joueur est composé de plusieurs formes JavaFX :

Ellipse (corps)

Circle (tête)

Circle (main)

Rectangle (épée)

Le tout regroupé dans un seul Group.

Méthode : création du sprite
public Group createTopDownLink(double scale)


Cette méthode :

Crée les différentes formes

Applique leur couleur

Les regroupe dans un Group

Retourne le sprite complet

3. Stockage du sprite dans l’attribut link

Le constructeur de Joueur génère automatiquement le sprite et le stocke dans link.

public Joueur() {
    this.link = createTopDownLink(1.0);
}


Principe :

"Quand on crée un joueur, on crée immédiatement son sprite et on le stocke dans link."

Cela garantit que chaque joueur possède son sprite et que la classe peut gérer sa position.

4. Getter du sprite (pour l’affichage dans ZeldaLike)
public Group getLink() {
    return link;
}


Ce getter permet à la classe principale (ZeldaLike) d’ajouter le sprite du joueur dans la scène.

5. Lecture de la position (getX / getY)

Le joueur expose deux getters permettant de lire sa position dans la scène :

public double getX() {
    return link.getLayoutX();
}

public double getY() {
    return link.getLayoutY();
}


Ils sont utilisés notamment pour les logs (debug).

6. Déplacement du personnage

La méthode deplacer(dx, dy) effectue les actions suivantes :

Lire la position actuelle (getLayoutX, getLayoutY)

Calculer la nouvelle position (ancienne + déplacement)

Appliquer cette nouvelle position au sprite via setLayoutX, setLayoutY

Méthode complète :
public void deplacer(double dx, double dy) {
    double posX = link.getLayoutX();
    double posY = link.getLayoutY();

    double newX = posX + dx;
    double newY = posY + dy;

    link.setLayoutX(newX);
    link.setLayoutY(newY);
}

7. Intégration dans la classe ZeldaLike
7.1. Création du joueur
Joueur joueur = new Joueur();
Group link = joueur.getLink();

7.2. Point de départ du joueur
link.setLayoutX(200);
link.setLayoutY(300);

7.3. Ajout dans la scène
monde.getChildren().add(link);

8. Gestion des touches directionnelles (clavier)

Dans ZeldaLike, la scène intercepte les événements clavier :

scene.setOnKeyPressed(event -> {
    switch (event.getCode()) {
        case LEFT:
            joueur.deplacer(-5, 0);
            break;
        case RIGHT:
            joueur.deplacer(5, 0);
            break;
        case UP:
            joueur.deplacer(0, -5);
            break;
        case DOWN:
            joueur.deplacer(0, 5);
            break;
    }
});


Cette logique appelle directement joueur.deplacer(), qui modifie la position du sprite interne.

9. Implémentation complète de l’orientation du joueur (setRotate)

l’ellipse du corps est horizontale,
la tête est en haut du corps,
la main + épée sont à droite mais dans un sprite “vu du dessus”,
la direction naturelle est haut.
   - Définitions retenues :
       * 0° -> Orientation HAUT (sprite dessiné par défaut dans cette direction)
       * 90° -> Orientation DROITE
       * 180° -> Orientation BAS
       * 270° -> Orientation GAUCHE
   - Les rotations sont appliquées dans ZeldaLike lors de la détection des touches
   - Fonction getRotate() ajoutée pour afficher l’orientation en debug

11.1 LES 4 DETECTIONS 

Le joueur doit être global, sinon NullPointerException.
La collision = une comparaison de coordonnées.
Group utilise getLayoutX() / getLayoutY().
Le mur utilise getX() / getY().
Une méthode de collision renvoie true/false

public boolean detectDroit(Rectangle murDroit) {
    double posJoueur = joueur.getLink().getLayoutX(); // X du joueur
    double posMur = murDroit.getX();                  // X du mur
    if (posJoueur >= posMur) {
        return true;
    } else {
        return false;
    }
}
ou
public boolean detectDroit(Rectangle droit){return joueur.getLink().getLayoutX() > droit.getX();}

le print se fait encore ds le setOnkeys 
case RIGHT:
        ...
        if (detectDroit(droit)) {
            System.out.println("Collision droite !");
        }
        break;

11 3 AABB — Détection de collision (Wiki)

Définition rapide

AABB (Axis-Aligned Bounding Box) = collision entre deux rectangles alignés sur les axes.
On teste si leurs zones se chevauchent sur X et Y.

Pseudocode AABB
fonction AABB(A, B):

    // Test horizontal
    overlapX = (A.x < B.x + B.largeur) ET
               (A.x + A.largeur > B.x)

    // Test vertical
    overlapY = (A.y < B.y + B.hauteur) ET
               (A.y + A.hauteur > B.y)

    si overlapX ET overlapY alors
        retourner vrai
    sinon
        retourner faux

Java — Version simple
public boolean aabb(Rectangle A, Rectangle B) {

    boolean overlapX =
        A.getX() < B.getX() + B.getWidth() &&
        A.getX() + A.getWidth() > B.getX();

    boolean overlapY =
        A.getY() < B.getY() + B.getHeight() &&
        A.getY() + A.getHeight() > B.getY();

    return overlapX && overlapY;
}

JavaFX — Version avec Group (joueur)
public boolean aabbJoueur(Rectangle mur) {

    double x  = joueur.getLink().getLayoutX();
    double y  = joueur.getLink().getLayoutY();
    double w  = joueur.getWidth();
    double h  = joueur.getHeight();

    double mx = mur.getX();
    double my = mur.getY();
    double mw = mur.getWidth();
    double mh = mur.getHeight();

    boolean overlapX = x < mx + mw && x + w > mx;
    boolean overlapY = y < my + mh && y + h > my;

    return overlapX && overlapY;
}
Résumé 

AABB = collision rectangle vs rectangle.
Nécessite un overlap sur X ET sur Y.
Ultra simple, ultra rapide, parfait pour jeux 2D.
Fonctionne pour murs, ennemis, objets, etc.

### 🚧 Système de collision droite (prototype)

Ajout d'une première version de la détection de collision du côté droit du joueur.  
La méthode `collisionDroite(Rectangle mur)` utilise :

- la position `LayoutX` et `LayoutY` du sprite,
- la largeur ou hauteur selon l’orientation (rotation 0°, 90°, 180°, 270°),
- un test d’alignement vertical,
- un test d’intersection avec la zone du mur.

Cette version ne bloque pas encore le déplacement, elle sert uniquement à détecter l’impact pour le debug et l’évolution future vers un système AABB complet.






x. Conclusion : Structure correcte et cohérente

Joueur gère son propre sprite

ZeldaLike gère l’affichage et l’entrée clavier

Le sprite affiché est le même que celui déplacé

La structure est prête pour l’ajout de monstres, PNJ, collisions, IA…