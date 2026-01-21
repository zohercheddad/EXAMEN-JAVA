# 📘 Explication détaillée de la classe `GameObject`

## 🎯 Vue d'ensemble

La classe **`GameObject`** est la **pierre angulaire** de notre architecture orientée objet. C'est une **classe abstraite** qui représente **tout élément présent sur la carte** du jeu : murs, joueur, monstres, pièces, rubis, etc.

### Pourquoi une classe abstraite ?

Une classe abstraite est comme un **contrat** ou un **modèle** que toutes les classes enfants doivent respecter. Elle :
- ✅ **Mutualise** le code commun (position, dimensions, collision)
- ✅ **Impose** des règles aux classes filles (obligation d'implémenter `createToken`)
- ✅ **Structure** le projet de manière professionnelle

> 💡 **Analogie** : GameObject est comme le "plan architectural" d'une maison. Chaque maison (Joueur, Monstre, Mur) suivra ce plan de base, mais personnalisera sa décoration (son apparence visuelle).

---

## 🏗️ Architecture de la classe

```
GameObject (abstraite)
    ├── Attributs communs (position, dimensions, visibilité)
    ├── Méthodes concrètes (getters, setters, collisions)
    └── Méthode abstraite (createToken) → à implémenter par les enfants
```

---

## 📦 Les Attributs

### 1️⃣ `private double width` et `private double height`

**Rôle** : Stockent les **dimensions logiques** de l'objet.

```java
private double width;   // Largeur de l'objet
private double height;  // Hauteur de l'objet
```

**Pourquoi "logiques" ?**
- Ces dimensions servent aux **calculs de collision**
- Elles peuvent différer de la taille visuelle réelle du sprite
- Exemple : Un joueur peut avoir un sprite de 80×20 px, mais une boîte de collision légèrement plus petite

**Encapsulation** :
- `private` = invisible de l'extérieur
- Accessibles uniquement via `getWidth()` et `getHeight()`
- Protection contre les modifications accidentelles

---

### 2️⃣ `private Group token`

**Rôle** : C'est la **représentation visuelle JavaFX** de l'objet.

```java
private Group token;
```

#### Qu'est-ce qu'un `Group` ?

Un `Group` est un **conteneur JavaFX** qui peut regrouper plusieurs formes géométriques :
- Rectangles (`Rectangle`)
- Cercles (`Circle`)
- Ellipses (`Ellipse`)
- Polygones (`Polygon`)
- etc.

#### Pourquoi un `Group` et pas une forme simple ?

Certains objets sont **composés de plusieurs formes** :

**Exemple : Le Joueur**
```java
Ellipse corp  = new Ellipse(...);  // Corps
Circle tete   = new Circle(...);   // Tête
Circle main   = new Circle(...);   // Main
Rectangle sword = new Rectangle(...); // Épée

Group g = new Group(corp, tete, main, sword); // Assemblage
```

Le `Group` permet de **manipuler toutes ces formes comme une seule entité** :
- Déplacer le joueur = déplacer le groupe entier
- Tourner le joueur = tourner le groupe entier
- Rendre invisible = cacher toutes les formes d'un coup

#### Position du `token`

La position du `Group` est stockée dans :
- `token.getLayoutX()` → position X
- `token.getLayoutY()` → position Y

**C'est pour ça qu'on n'a PAS d'attributs `x` et `y` dans la classe !**

---

### 3️⃣ `private boolean enable`

**Rôle** : Indique si l'objet est **actif** ou **désactivé**.

```java
private boolean enable = true; // Actif par défaut
```

#### Qu'est-ce que "actif" signifie ?

| État | Visible à l'écran | Peut entrer en collision |
|------|-------------------|-------------------------|
| **Actif** (`true`) | ✅ Oui | ✅ Oui |
| **Désactivé** (`false`) | ❌ Non | ❌ Non |

#### Cas d'usage pratique

Quand le joueur ramasse une pièce :
1. La pièce est **désactivée** (`setEnable(false)`)
2. Elle devient **invisible** à l'écran
3. Le joueur ne peut **plus la ramasser** (pas de collision)

**Synchronisation visuelle** :
```java
public void setEnable(boolean enable) {
    this.enable = enable;              // État logique
    if (token != null) 
        token.setVisible(enable);      // État visuel (JavaFX)
}
```

---

## 🏗️ Le Constructeur

```java
public GameObject(double x, double y, double width, double height) {
    this.width = width;
    this.height = height;
    createToken(x, y); // ⚠️ Appel de la méthode abstraite
}
```

### Étapes d'initialisation

1. **Stockage des dimensions** : `width` et `height` sont sauvegardés
2. **Création du visuel** : Appel de `createToken(x, y)`
    - ⚠️ C'est une méthode **abstraite** → implémentée dans les classes filles
    - Chaque type d'objet définit son propre visuel

### Pourquoi appeler `createToken()` dans le constructeur ?

**Principe de conception : "Fail Fast"**
- Si une classe fille oublie d'implémenter `createToken()`, le compilateur **refuse de compiler**
- Garantit que **tous** les objets ont un visuel dès leur création
- Évite les `NullPointerException` plus tard

---

## 🔧 Accesseurs et Mutateurs

### Position X et Y

#### Pourquoi pas d'attributs `x` et `y` ?

**Réponse** : La position est **déjà stockée dans le `token` JavaFX** !

```java
public double getX() { 
    return (token == null) ? 0 : token.getLayoutX(); 
}

public double getY() { 
    return (token == null) ? 0 : token.getLayoutY(); 
}
```

#### Décryptage de l'opérateur ternaire

**Format** : `condition ? valeur_si_vrai : valeur_si_faux`

**Traduction** :
```java
// Version compacte
return (token == null) ? 0 : token.getLayoutX();

// Équivalent if-else
if (token == null) {
    return 0;
} else {
    return token.getLayoutX();
}
```

**Pourquoi ce test ?**

Protection contre les appels prématurés :
1. Le constructeur appelle `createToken(x, y)`
2. Si une classe fille appelle `getX()` **avant** de faire `setToken()` → `token` est encore `null`
3. Sans le test, on aurait une **`NullPointerException`** 💥
4. Avec le test, on retourne simplement `0` (valeur par défaut sécurisée)

---

### Setters de position

```java
public void setX(double x) { 
    if (token != null) token.setLayoutX(x); 
}

public void setY(double y) { 
    if (token != null) token.setLayoutY(y); 
}
```

**Protection similaire** :
- Si `token` n'existe pas encore, on ne fait rien (pas de crash)
- Sinon, on met à jour la position dans JavaFX

---

### Getter/Setter du token

```java
public Group getToken() { 
    return token; 
}

protected void setToken(Group token) {
    this.token = token;
}
```

**⚠️ Notez le `protected` sur `setToken` !**

| Modificateur | Qui peut appeler ? |
|--------------|-------------------|
| `public` | Tout le monde |
| `protected` | Seulement les classes filles (Joueur, Monster, etc.) |
| `private` | Seulement la classe elle-même |

**Pourquoi `protected` ?**
- Seules les classes filles doivent initialiser leur propre `token`
- Le reste du programme n'a **pas besoin** de modifier le token
- **Principe d'encapsulation** : on limite l'accès au strict nécessaire

---

## 🎯 Méthodes de collision (AABB)

### Qu'est-ce qu'une AABB ?

**AABB** = **Axis-Aligned Bounding Box** (Boîte de collision alignée sur les axes)

C'est un **rectangle invisible** qui entoure l'objet et sert à détecter les collisions.

```
                                            getYTop()
                                                ↓
                                        ┌───────────────┐
                                        │  Centreobjet  │
                        getXLeft() →    │    (x, y)     │    ← getXRight()
                                        │      *        │
                                        │               │
                                        └───────────────┘
                                                ↑
                                            getYBottom()                             
```

### Les 4 bornes

```java
public double getXLeft()   { return getX() - width / 2.0; }
public double getXRight()  { return getX() + width / 2.0; }
public double getYTop()    { return getY() - height / 2.0; }
public double getYBottom() { return getY() + height / 2.0; }
```

#### Convention importante : **Le centre comme référence**

Dans notre jeu, `(x, y)` représente le **centre** de l'objet, pas le coin supérieur gauche !

**Exemple concret** :

```java
Joueur joueur = new Joueur(100, 100); // Centre en (100, 100)
// width = 80, height = 20

joueur.getX();        // → 100 (centre X)
joueur.getY();        // → 100 (centre Y)

joueur.getXLeft();    // → 100 - 80/2 = 60
joueur.getXRight();   // → 100 + 80/2 = 140
joueur.getYTop();     // → 100 - 20/2 = 90
joueur.getYBottom();  // → 100 + 20/2 = 110
```

**Pourquoi diviser par 2.0 et pas 2 ?**
- `2.0` est un **double** (nombre à virgule)
- Force Java à faire une **division décimale** au lieu d'une division entière
- Évite les erreurs d'arrondi

---

## 🌍 Ajout au monde JavaFX

```java
public void addToPane(Pane pane) {
    if (token == null) {
        throw new IllegalStateException(
            "token est null : createToken doit initialiser token"
        );
    }
    pane.getChildren().add(token);
}
```

### Décryptage

1. **Vérification de sécurité** :
    - Si `token` est `null` → **erreur immédiate** avec message clair
    - Principe **"Fail Fast"** : mieux vaut un crash explicite qu'un bug silencieux

2. **Ajout au `Pane`** :
    - `pane.getChildren()` = liste des éléments visuels du monde
    - `.add(token)` = ajoute notre objet à cette liste
    - L'objet devient **visible** à l'écran

### Utilisation dans `Main.java`

```java
for (GameObject g : gos) {
    g.addToPane(monde); // Ajoute chaque objet au monde
}
```

---

## 🎨 La méthode abstraite `createToken()`

```java
public abstract void createToken(double x, double y);
```

### Qu'est-ce qu'une méthode abstraite ?

**Définition** : Une méthode **sans corps** (sans implémentation) qui **oblige** les classes filles à la définir.

**Analogie** : C'est comme un formulaire vierge que chaque enfant doit remplir à sa manière.

### Pourquoi abstraite ?

Chaque type d'objet a une **apparence différente** :

- Un **Mur** = simple rectangle marron
- Un **Joueur** = corps + tête + épée
- Un **Monstre** = corps + yeux + queue
- Une **Pièce** = cercle doré

**GameObject ne peut pas savoir** comment dessiner ces objets → il délègue cette responsabilité aux classes filles.

### Contrat POO

En déclarant `createToken()` comme abstraite, GameObject dit :

> "Je ne sais pas comment tu vas te dessiner, mais **tu DOIS te dessiner** ! Débrouille-toi, mais respecte la signature : `createToken(double x, double y)`"

---

## 🧩 Exemple d'utilisation complète

### 1️⃣ Création d'un objet (dans `Main.java`)

```java
Joueur joueur = new Joueur(100, 100);
```

**Ce qui se passe en coulisses** :

```
1. Constructeur de Joueur appelé
   ↓
2. Appel du constructeur de Character (parent)
   ↓
3. Appel du constructeur de GameObject (grand-parent)
   ↓
4. GameObject stocke width=80, height=20
   ↓
5. GameObject appelle createToken(100, 100)
   ↓
6. createToken du JOUEUR s'exécute (polymorphisme!)
   ↓
7. Le joueur construit son Group (corps, tête, épée)
   ↓
8. Le joueur fait setToken(group)
   ↓
9. token est maintenant initialisé ✅
```

### 2️⃣ Ajout au monde

```java
joueur.addToPane(monde);
```

**Résultat** : Le joueur apparaît à l'écran en position (100, 100)

### 3️⃣ Déplacement

```java
joueur.setX(150);
joueur.setY(200);
```

**Résultat** : Le `token` JavaFX est déplacé → le joueur se déplace visuellement

### 4️⃣ Détection de collision

```java
if (joueur.getXRight() >= mur.getXLeft()) {
    // Le côté droit du joueur touche le côté gauche du mur !
}
```

---

## 🎓 Concepts POO illustrés

### 1. **Encapsulation**

Tous les attributs sont `private` → on contrôle l'accès via des méthodes

**Avantages** :
- ✅ Impossible de mettre `width = -50` (on peut valider dans le setter)
- ✅ Synchronisation automatique entre logique et affichage
- ✅ Modification du fonctionnement interne sans casser le code externe

### 2. **Abstraction**

GameObject cache la complexité JavaFX aux classes utilisatrices.

**L'utilisateur manipule** :
```java
joueur.setX(100); // Simple et clair
```

**Ce qui se passe vraiment** :
```java
token.setLayoutX(100); // Détail d'implémentation caché
```

### 3. **Polymorphisme**

Grâce à `createToken()` abstraite, chaque classe dessine son propre visuel :

```java
GameObject obj1 = new Joueur(100, 100);
GameObject obj2 = new Monster(200, 200);
GameObject obj3 = new Mur(300, 300, 40, 100);

// Même appel, comportements différents !
obj1.createToken(x, y); // Dessine un joueur
obj2.createToken(x, y); // Dessine un monstre
obj3.createToken(x, y); // Dessine un mur
```

### 4. **Principe DRY** (Don't Repeat Yourself)

Au lieu de dupliquer le code de collision dans Joueur, Monster, Item, etc., on le centralise dans GameObject.

**1 seule implémentation → 1 seul endroit à corriger en cas de bug !**

---

## 🚀 Points clés à retenir

| Concept | Explication |
|---------|-------------|
| **Classe abstraite** | Modèle de base pour tous les objets du jeu |
| **token (Group)** | Représentation visuelle JavaFX, peut contenir plusieurs formes |
| **enable** | Active/désactive l'objet (visuel + collision) |
| **AABB** | Boîte de collision rectangulaire alignée sur les axes |
| **createToken()** | Méthode abstraite = obligation pour les enfants de définir leur visuel |
| **Pas d'attributs x/y** | Position stockée directement dans le token JavaFX |
| **protected setToken()** | Accessible seulement aux classes filles |
| **Fail Fast** | Erreurs immédiates et claires plutôt que bugs silencieux |

---

## 💬 Questions fréquentes

### ❓ Pourquoi pas de méthode `update()` ?

GameObject est purement **statique** (position, taille, visuel). Le comportement dynamique (déplacement, IA) est géré dans les classes **Character** et **Monster**.

### ❓ Pourquoi `token` n'est pas `final` ?

Il est initialisé dans `createToken()`, appelée depuis le constructeur, mais **après** `super()`. Java n'autorise pas `final` dans ce cas.

### ❓ Peut-on changer `width` et `height` après création ?

Non, il n'y a **pas de setters** pour ces attributs. Les dimensions sont définies à la création et ne changent jamais. C'est un **choix de conception** : la taille d'un objet est considérée comme immuable.

### ❓ Pourquoi `getXLeft()` n'est pas `private` ?

Elle doit être **accessible de l'extérieur** pour les calculs de collision entre différents objets. Par exemple, dans `Character`, on appelle `go.getXLeft()` pour tester si on touche l'autre objet.

---

# 📘 Explication détaillée de la classe `Character`

## 🎯 Vue d'ensemble

La classe **`Character`** représente **tout personnage mobile** du jeu : le joueur et les monstres. C'est une **classe abstraite** qui hérite de `GameObject` et ajoute les fonctionnalités de **déplacement** et de **gestion des collisions intelligente**.

### Hiérarchie d'héritage

```
GameObject (abstraite)
    ↓
Character (abstraite)
    ↓
    ├── Joueur (concrète)
    └── Monster (concrète)
```

### Pourquoi une classe Character ?

Au lieu de dupliquer le code de déplacement dans `Joueur` ET `Monster`, on le **mutualise** dans `Character`. Principe DRY : **Don't Repeat Yourself** !

> 💡 **Analogie** : GameObject est le "plan architectural", Character ajoute les "roues et le moteur", et Joueur/Monster personnalisent le "pilotage".

---

## 📦 L'attribut vitesse

```java
private int vitesse;
```

### Rôle

C'est la **vitesse de déplacement** du personnage, exprimée en **pixels par frame**.

**Exemples concrets** :
- `vitesse = 3` → Le personnage se déplace de 3 pixels à chaque touche appuyée
- `vitesse = 5` → Déplacement plus rapide (5 pixels/frame)
- `vitesse = 1` → Déplacement lent (1 pixel/frame)

### Pourquoi `int` et pas `double` ?

Les déplacements en pixels sont généralement **entiers** pour éviter :
- ❌ Des positions flottantes type `x = 100.73849` (antialiasing bizarre)
- ❌ Des arrondis qui s'accumulent au fil du temps

### Validation dans le setter

```java
public void setVitesse(int vitesse) {
    if (vitesse < 0) {
        throw new IllegalArgumentException("vitesse doit être >= 0");
    }
    this.vitesse = vitesse;
}
```

**Protection** : Impossible de mettre une vitesse négative (qui ferait reculer le personnage de manière imprévisible).

> ⚠️ **Note** : Une vitesse de 0 est autorisée (personnage immobile/paralysé).

---

## 🔄 Le système rotation-aware

### Le problème

Imaginez un joueur de dimensions **80×20** (largeur × hauteur) :

```
Rotation 0° (Nord)     Rotation 90° (Est)
┌────────────┐         ┌──┐
│            │         │  │
│     👤     │         │👤│
│            │         │  │
└────────────┘         │  │
  80px × 20px          │  │
                       └──┘
                      20px × 80px
```

**Quand le personnage tourne à 90° ou 270°, ses dimensions visuelles s'inversent !**

### La solution : demi-largeur et demi-hauteur dynamiques

```java
private double demiLargeurCollision() {
    double r = getToken().getRotate();
    return (r == 0 || r == 180) ? getWidth() / 2.0 : getHeight() / 2.0;
}

private double demiHauteurCollision() {
    double r = getToken().getRotate();
    return (r == 0 || r == 180) ? getHeight() / 2.0 : getWidth() / 2.0;
}
```

#### Décryptage avec un exemple

**Joueur** : `width = 80`, `height = 20`

| Rotation | Orientation | `demiLargeurCollision()` | `demiHauteurCollision()` |
|----------|-------------|-------------------------|-------------------------|
| **0°**   | Nord ↑      | `80 / 2 = 40`           | `20 / 2 = 10`           |
| **90°**  | Est →       | `20 / 2 = 10` ⚠️        | `80 / 2 = 40` ⚠️        |
| **180°** | Sud ↓       | `80 / 2 = 40`           | `20 / 2 = 10`           |
| **270°** | Ouest ←     | `20 / 2 = 10` ⚠️        | `80 / 2 = 40` ⚠️        |

**Remarquez l'inversion** aux rotations 90° et 270° !

### Pourquoi `private` ?

Ces méthodes sont des **détails d'implémentation**. Seule la classe `Character` en a besoin pour calculer ses bornes. Personne d'autre ne doit les appeler → `private`.

---

## 🎯 Surcharge des bornes AABB

```java
@Override 
public double getXLeft()   { return getX() - demiLargeurCollision(); }

@Override 
public double getXRight()  { return getX() + demiLargeurCollision(); }

@Override 
public double getYTop()    { return getY() - demiHauteurCollision(); }

@Override 
public double getYBottom() { return getY() + demiHauteurCollision(); }
```

### Qu'est-ce que `@Override` ?

C'est une **annotation** qui indique qu'on **redéfinit** (surcharge) une méthode de la classe parente (`GameObject`).

**Avantages** :
- ✅ Le compilateur vérifie qu'on surcharge bien une méthode existante
- ✅ Protection contre les fautes de frappe (`getXLefT()` → erreur de compilation)
- ✅ Clarté du code : on voit immédiatement qu'il y a héritage

### Pourquoi redéfinir ces méthodes ?

**GameObject** calcule les bornes avec `width` et `height` **fixes** :
```java
// Dans GameObject
public double getXLeft() { return getX() - width / 2.0; }
```

**Character** doit tenir compte de la **rotation** :
```java
// Dans Character
@Override
public double getXLeft() { return getX() - demiLargeurCollision(); }
//                                          ^^^^^^^^^^^^^^^^^^^^^^
//                                          Ajusté selon rotation !
```

### Exemple visuel

**Joueur à (100, 100), width=80, height=20**

#### Rotation 0° (Nord)
```
getXLeft()  = 100 - 40 = 60
getXRight() = 100 + 40 = 140
getYTop()   = 100 - 10 = 90
getYBottom()= 100 + 10 = 110

        90
        ↓
   ┌─────────┐
60 │    •    │ 140
   └─────────┘
        ↑
       110
```

#### Rotation 90° (Est)
```
getXLeft()  = 100 - 10 = 90  ⚠️ Inversé !
getXRight() = 100 + 10 = 110
getYTop()   = 100 - 40 = 60  ⚠️ Inversé !
getYBottom()= 100 + 40 = 140

      60
      ↓
    ┌───┐
90  │ • │ 110
    │   │
    └───┘
      ↑
     140
```

**Sans cette surcharge, les collisions seraient fausses quand le personnage tourne !**

---

## 🚀 La méthode centrale : `move()`

### Signature

```java
public void move(double dx, double dy, double rotation, List<GameObject> gos)
```

#### Paramètres

| Paramètre | Type | Signification | Exemples |
|-----------|------|---------------|----------|
| `dx` | `double` | Déplacement horizontal | `+3` (droite), `-3` (gauche), `0` (immobile) |
| `dy` | `double` | Déplacement vertical | `+3` (bas), `-3` (haut), `0` (immobile) |
| `rotation` | `double` | Orientation en degrés | `0` (Nord), `90` (Est), `180` (Sud), `270` (Ouest) |
| `gos` | `List<GameObject>` | Tous les objets du monde | Murs, items, autres personnages |

### Algorithme en 4 étapes

```java
public void move(double dx, double dy, double rotation, List<GameObject> gos) {
    // ═══════════════════════════════════════════════════════════
    // ÉTAPE 1 : APPLIQUER LE MOUVEMENT
    // ═══════════════════════════════════════════════════════════
    setX(getX() + dx);              // Nouvelle position X
    setY(getY() + dy);              // Nouvelle position Y
    getToken().setRotate(rotation); // Nouvelle orientation

    // Calcul des demi-dimensions (ajustées selon rotation)
    double demiW = demiLargeurCollision();
    double demiH = demiHauteurCollision();

    // ═══════════════════════════════════════════════════════════
    // ÉTAPES 2-3-4 : COLLISION + REPOSITIONNEMENT + COMPORTEMENT
    // ═══════════════════════════════════════════════════════════
    for (GameObject go : gos) {
        if (go == this) continue;        // Pas de collision avec soi-même
        if (!go.isEnable()) continue;    // Objets désactivés = pas de collision

        if (collideLeft(go)) {
            setX(go.getXRight() + demiW);  // Repositionner
            onCollideWith(go);              // Comportement spécifique
        } 
        else if (collideRight(go)) {
            setX(go.getXLeft() - demiW);
            onCollideWith(go);
        } 
        else if (collideTop(go)) {
            setY(go.getYBottom() + demiH);
            onCollideWith(go);
        } 
        else if (collideBottom(go)) {
            setY(go.getYTop() - demiH);
            onCollideWith(go);
        }
    }
}
```

---

## 🎬 Exemple d'exécution étape par étape

### Situation initiale

```
Joueur en (100, 100), regarde Nord (rotation=0)
Vitesse = 3
Mur vertical en X=140

   60        140        
    ↓         ↓
┌────────┐ ┏━━━┓
│ Joueur │ ┃Mur┃
│   👤   │ ┃   ┃
└────────┘ ┗━━━┛
    ↑
   100
```

### L'utilisateur appuie sur **→ (Droite)**

```java
joueur.move(3, 0, 90, gos);
//          ↑  ↑  ↑
//          dx dy rotation
```

#### Étape 1 : Application du mouvement

```java
setX(100 + 3);  // X devient 103
setY(100 + 0);  // Y reste 100
getToken().setRotate(90);  // Tourne vers l'Est
```

**Position après mouvement** :
```
   63        140
    ↓         ↓
   ┌────────┐┏━━━┓
   │ Joueur ││Mur┃  ⚠️ COLLISION !
   │   👤→  ││   ┃
   └────────┘┗━━━┛
       ↑
      103
```

#### Étape 2 : Détection de collision

```java
demiW = demiLargeurCollision();  // rotation=90 → height/2 = 20/2 = 10
demiH = demiHauteurCollision();  // rotation=90 → width/2 = 80/2 = 40

// Bornes du joueur (rotation 90°) :
getXLeft()  = 103 - 10 = 93
getXRight() = 103 + 10 = 113  ⚠️ Dépasse le mur !
getYTop()   = 100 - 40 = 60
getYBottom()= 100 + 40 = 140

// Bornes du mur :
mur.getXLeft()  = 140
mur.getXRight() = 160
```

**Test `collideRight(mur)` :**
```java
getY() >= mur.getYTop()      → 100 >= ... → true ✅
getY() <= mur.getYBottom()   → 100 <= ... → true ✅
getXRight() >= mur.getXLeft()→ 113 >= 140 → false ❌
```

Hmm, pas de collision détectée ? 🤔

**Attendez !** En réalité, le joueur **entre dans le mur** progressivement. Au prochain frame, il sera plus à droite et **alors** la collision sera détectée !

#### Étape 3 : Repositionnement (au prochain frame où collision = true)

```java
if (collideRight(mur)) {
    setX(mur.getXLeft() - demiW);  // X = 140 - 10 = 130
    onCollideWith(mur);
}
```

**Position finale** :
```
   120       140
    ↓         ↓
   ┌────────┐┏━━━┓
   │ Joueur │┃Mur┃  ✅ Recalé au bord !
   │   👤→  │┃   ┃
   └────────┘┗━━━┛
       ↑
      130
```

**C'est ce `130` que vous voyez dans la console !** 🎯

Ce n'est **pas une erreur**, c'est juste la **position X finale** du joueur après repositionnement au bord du mur.

#### Étape 4 : Comportement spécifique

```java
// Dans Joueur.onCollideWith()
if (go instanceof Item) {
    drop((Item) go);  // Pas un Item ici
} 
// Rien d'autre à faire, le repositionnement est déjà fait !
```

---

## 🎯 Les méthodes de collision par côté

### Structure commune

Toutes les 4 méthodes ont la **même structure** :

```java
public boolean collideXXX(GameObject elem) {
    if (!elem.isEnable()) return false;  // Sécurité
    
    // Conditions de collision spécifiques au côté
    return condition1
        && condition2
        && condition3
        && condition4;
}
```

### Détail : `collideLeft()`

```java
public boolean collideLeft(GameObject elem) {
    if (!elem.isEnable()) return false;
    
    double xGauchePerso = getXLeft();
    return getY() >= elem.getYTop()           // (1)
        && getY() <= elem.getYBottom()        // (2)
        && xGauchePerso <= elem.getXRight()   // (3)
        && xGauchePerso >= elem.getXLeft();   // (4)
}
```

#### Explication visuelle

**Collision par la GAUCHE** = Le côté gauche du personnage touche l'objet

```
Personnage            Objet
    •──────┐         ┏━━━━┓
    │      │    ⚠️   ┃    ┃
    └──────┘         ┗━━━━┛
    ↑                ↑    ↑
  xGauchePerso   getXLeft getXRight
```

**Conditions** :

1. `getY() >= elem.getYTop()` : Le centre du perso est **au-dessus ou au niveau** du haut de l'objet
2. `getY() <= elem.getYBottom()` : Le centre du perso est **en-dessous ou au niveau** du bas de l'objet
3. `xGauchePerso <= elem.getXRight()` : Le bord gauche du perso est **à gauche ou au niveau** du bord droit de l'objet
4. `xGauchePerso >= elem.getXLeft()` : Le bord gauche du perso est **à droite ou au niveau** du bord gauche de l'objet

**Les 4 conditions doivent être vraies simultanément pour qu'il y ait collision !**

### Schéma récapitulatif des 4 côtés

```
        collideTop()
             ↓
      ╔═════════════╗
      ║             ║
  ←   ║      •      ║   → collideRight()
collideLeft()       ║
      ║             ║
      ╚═════════════╝
             ↑
      collideBottom()
```

### Pourquoi tester `!elem.isEnable()` ?

Un objet **désactivé** (comme une pièce déjà ramassée) ne doit **plus** causer de collision.

**Exemple** :
```java
Coin coin = new Coin(200, 300);
joueur.drop(coin);  // Désactive la pièce

// Maintenant, même si le joueur traverse la position (200, 300),
// collideLeft(coin) retournera FALSE car coin.isEnable() = false
```

---

## 🎨 La méthode abstraite `onCollideWith()`

```java
public abstract void onCollideWith(GameObject go);
```

### Pourquoi abstraite ?

Chaque type de personnage réagit **différemment** aux collisions :

| Personnage | Collision avec Mur | Collision avec Item | Collision avec autre personnage |
|------------|-------------------|---------------------|--------------------------------|
| **Joueur** | Déjà repositionné par `move()` | Ramasse l'item (`drop`) | Subit des dégâts |
| **Monster** | Change de direction | Ignore | Inflige des dégâts si c'est le joueur |

**Character ne peut pas deviner** ces comportements → délégation aux classes filles.

### Implémentations concrètes

#### Dans `Joueur`

```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);  // Ramasser l'item
    }
    // Pas besoin de repositionner : déjà fait par Character.move() !
}
```

#### Dans `Monster`

```java
@Override
public void onCollideWith(GameObject go) {
    changeDirection();  // Rebondir
    
    if (go instanceof Joueur) {
        ((Joueur) go).reciveDamages(2);  // Attaquer le joueur
    }
}
```

---

## 🧩 Principes POO illustrés

### 1. **Héritage**

Character **hérite** de GameObject et **ajoute** des fonctionnalités :

```
GameObject
├── position (x, y)
├── dimensions (width, height)
├── token (visuel)
└── enable (actif/désactivé)

Character (AJOUTE)
├── vitesse
├── move()
├── collisions rotation-aware
└── onCollideWith() [abstrait]
```

### 2. **Abstraction**

Character est abstraite car :
- ❌ On ne crée **jamais** de `new Character()` (pas de sens)
- ✅ On crée des `new Joueur()` ou `new Monster()`

**Un Character est un concept abstrait, pas un objet concret.**

### 3. **Polymorphisme**

```java
List<Character> personnages = new ArrayList<>();
personnages.add(new Joueur(100, 100));
personnages.add(new Monster(200, 200));

for (Character c : personnages) {
    c.move(3, 0, 90, gos);  // Même appel...
    // Mais onCollideWith() aura un comportement différent !
}
```

### 4. **Encapsulation**

Les méthodes `demiLargeurCollision()` et `demiHauteurCollision()` sont **private** :
- ✅ Détail d'implémentation caché
- ✅ Peut être modifié sans casser le code externe
- ✅ Simplifie l'interface publique de la classe

### 5. **Template Method Pattern**

`move()` est un **modèle** (template) qui définit le **squelette** de l'algorithme :
1. Appliquer le mouvement
2. Détecter les collisions
3. Repositionner
4. Appeler `onCollideWith()` ← **point d'extension** pour les classes filles

---

## 🚨 Pièges courants et solutions

### Piège 1 : Oublier la rotation dans les dimensions

```java
// ❌ FAUX - Dimensions fixes
@Override
public double getXLeft() { return getX() - getWidth() / 2.0; }

// ✅ CORRECT - Dimensions ajustées selon rotation
@Override
public double getXLeft() { return getX() - demiLargeurCollision(); }
```

**Conséquence** : Collisions fausses quand le personnage tourne à 90°/270°.

### Piège 2 : Tester `go == this` après les collisions

```java
// ❌ FAUX - Test trop tard
for (GameObject go : gos) {
    if (collideLeft(go)) {
        if (go == this) continue;  // Trop tard, déjà calculé !
        // ...
    }
}

// ✅ CORRECT - Test au début
for (GameObject go : gos) {
    if (go == this) continue;  // Évite les calculs inutiles
    if (collideLeft(go)) {
        // ...
    }
}
```

### Piège 3 : Oublier de tester `isEnable()`

```java
// ❌ FAUX - Collision avec objets désactivés
if (collideLeft(elem)) {
    // Une pièce ramassée peut encore bloquer !
}

// ✅ CORRECT - Tester isEnable() dans les méthodes de collision
public boolean collideLeft(GameObject elem) {
    if (!elem.isEnable()) return false;
    // ...
}
```

### Piège 4 : Double repositionnement

```java
// ❌ FAUX - Repositionner dans move() ET dans onCollideWith()
// Character.move()
if (collideLeft(go)) {
    setX(go.getXRight() + demiW);  // Repositionnement 1
    onCollideWith(go);
}

// Joueur.onCollideWith()
public void onCollideWith(GameObject go) {
    repositionAbout(go);  // Repositionnement 2 (doublon !)
}

// ✅ CORRECT - Repositionner une seule fois dans move()
// Joueur.onCollideWith()
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);
    }
    // Pas de repositionnement ici !
}
```

---

## 🎓 Points clés à retenir

| Concept | Explication |
|---------|-------------|
| **Vitesse** | Pixels de déplacement par frame (généralement 1-5) |
| **Rotation-aware** | Les dimensions de collision s'inversent à 90°/270° |
| **demiLargeurCollision()** | Largeur ajustée : width/2 (0°/180°) ou height/2 (90°/270°) |
| **move()** | Applique mouvement → détecte collisions → repositionne → appelle onCollideWith |
| **collideXXX()** | Teste la collision d'un côté spécifique avec 4 conditions |
| **onCollideWith()** | Méthode abstraite pour les comportements spécifiques (ramasser, rebondir, etc.) |
| **Repositionnement** | Fait dans `move()`, pas dans `onCollideWith()` (éviter doublon) |
| **@Override** | Indique qu'on redéfinit une méthode de GameObject |

---

## 💬 Questions fréquentes

### ❓ Pourquoi ne pas annuler le mouvement au lieu de repositionner ?

**Annuler** = remettre à l'ancienne position → effet "téléportation" brutal
**Repositionner** = placer au bord → mouvement fluide, sensation naturelle

### ❓ Pourquoi tester 4 côtés au lieu d'une collision globale ?

Pour **repositionner correctement** ! Si on sait que la collision est par la GAUCHE, on recale à DROITE de l'objet.

### ❓ Que se passe-t-il si le personnage est coincé entre 2 murs ?

La boucle traite les collisions **séquentiellement** :
1. Collision avec mur1 → repositionnement
2. Collision avec mur2 → repositionnement
3. Le personnage finit "coincé" entre les deux (comportement attendu)

### ❓ Pourquoi `double` pour dx/dy mais `int` pour vitesse ?

- `vitesse` (int) = valeur de base stable
- `dx/dy` (double) = permet des calculs plus complexes si besoin (ex: vitesse × 0.5 pour ralentissement)

### ❓ C'est quoi le "130" dans la console ?

C'est la **position X finale** du joueur après repositionnement au bord d'un mur. Ce n'est **pas une erreur**, juste une trace de debug quelque part dans votre code (probablement un `System.out.println()`).

---

## 📚 Liens avec les autres classes

### Character utilise :
- **GameObject** : hérite de position, dimensions, token, bornes AABB
- **List\<GameObject\>** : pour tester les collisions avec tous les objets

### Character est utilisé par :
- **Joueur** : implémente `onCollideWith()` pour ramasser items
- **Monster** : implémente `onCollideWith()` pour rebondir et attaquer

### Prochaines classes à étudier :
1. **Joueur** : Gestion des vies, score, items, dégâts
2. **Monster** : IA simple (déplacement automatique, changement de direction)

---

## 🎉 Conclusion

**Character** est le **cœur du système de déplacement** de votre jeu. En mutualisant la logique de collision et de repositionnement, vous :

✅ **Évitez** la duplication de code
✅ **Facilitez** la maintenance (1 bug = 1 seul endroit à corriger)
✅ **Uniformisez** le comportement de tous les personnages
✅ **Respectez** les principes POO (héritage, abstraction, polymorphisme)

Cette architecture solide vous permet d'ajouter facilement de nouveaux types de personnages (Boss, PNJ, animaux...) sans réécrire la logique de collision !

# 📘 Explication détaillée de la classe `Character`

## 🎯 Vue d'ensemble

La classe **`Character`** représente **tout personnage mobile** du jeu : le joueur et les monstres. C'est une **classe abstraite** qui hérite de `GameObject` et ajoute les fonctionnalités de **déplacement** et de **gestion des collisions intelligente**.

### Hiérarchie d'héritage

```
GameObject (abstraite)
    ↓
Character (abstraite)
    ↓
    ├── Joueur (concrète)
    └── Monster (concrète)
```

### Pourquoi une classe Character ?

Au lieu de dupliquer le code de déplacement dans `Joueur` ET `Monster`, on le **mutualise** dans `Character`. Principe DRY : **Don't Repeat Yourself** !

> 💡 **Analogie** : GameObject est le "plan architectural", Character ajoute les "roues et le moteur", et Joueur/Monster personnalisent le "pilotage".

---

## 📦 L'attribut vitesse

```java
private int vitesse;
```

### Rôle

C'est la **vitesse de déplacement** du personnage, exprimée en **pixels par frame**.

**Exemples concrets** :
- `vitesse = 3` → Le personnage se déplace de 3 pixels à chaque touche appuyée
- `vitesse = 5` → Déplacement plus rapide (5 pixels/frame)
- `vitesse = 1` → Déplacement lent (1 pixel/frame)

### Pourquoi `int` et pas `double` ?

Les déplacements en pixels sont généralement **entiers** pour éviter :
- ❌ Des positions flottantes type `x = 100.73849` (antialiasing bizarre)
- ❌ Des arrondis qui s'accumulent au fil du temps

### Validation dans le setter

```java
public void setVitesse(int vitesse) {
    if (vitesse < 0) {
        throw new IllegalArgumentException("vitesse doit être >= 0");
    }
    this.vitesse = vitesse;
}
```

**Protection** : Impossible de mettre une vitesse négative (qui ferait reculer le personnage de manière imprévisible).

> ⚠️ **Note** : Une vitesse de 0 est autorisée (personnage immobile/paralysé).

---

## 🔄 Le système rotation-aware

### Le problème

Imaginez un joueur de dimensions **80×20** (largeur × hauteur) :

```
Rotation 0° (Nord)     Rotation 90° (Est)
┌────────────┐         ┌──┐
│            │         │  │
│     👤     │         │👤│
│            │         │  │
└────────────┘         │  │
  80px × 20px          │  │
                       └──┘
                      20px × 80px
```

**Quand le personnage tourne à 90° ou 270°, ses dimensions visuelles s'inversent !**

### La solution : demi-largeur et demi-hauteur dynamiques

```java
private double demiLargeurCollision() {
    double r = getToken().getRotate();
    return (r == 0 || r == 180) ? getWidth() / 2.0 : getHeight() / 2.0;
}

private double demiHauteurCollision() {
    double r = getToken().getRotate();
    return (r == 0 || r == 180) ? getHeight() / 2.0 : getWidth() / 2.0;
}
```

#### Décryptage avec un exemple

**Joueur** : `width = 80`, `height = 20`

| Rotation | Orientation | `demiLargeurCollision()` | `demiHauteurCollision()` |
|----------|-------------|-------------------------|-------------------------|
| **0°**   | Nord (haut) | `80 / 2 = 40`           | `20 / 2 = 10`           |
| **90°**  | Est (droite)| `20 / 2 = 10` (inverse) | `80 / 2 = 40` (inverse) |
| **180°** | Sud (bas)   | `80 / 2 = 40`           | `20 / 2 = 10`           |
| **270°** | Ouest (gauche)| `20 / 2 = 10` (inverse)| `80 / 2 = 40` (inverse) |

**Remarquez l'inversion** aux rotations 90° et 270°.

### Pourquoi `private` ?

Ces méthodes sont des **détails d'implémentation**. Seule la classe `Character` en a besoin pour calculer ses bornes. Personne d'autre ne doit les appeler, d'où le modificateur `private`.

---

## 🎯 Surcharge des bornes AABB

```java
@Override 
public double getXLeft()   { return getX() - demiLargeurCollision(); }

@Override 
public double getXRight()  { return getX() + demiLargeurCollision(); }

@Override 
public double getYTop()    { return getY() - demiHauteurCollision(); }

@Override 
public double getYBottom() { return getY() + demiHauteurCollision(); }
```

### Qu'est-ce que `@Override` ?

C'est une **annotation** qui indique qu'on **redéfinit** (surcharge) une méthode de la classe parente (`GameObject`).

### Avantages de @Override

- Le compilateur vérifie qu'on surcharge bien une méthode existante
- Protection contre les fautes de frappe (`getXLefT()` provoquera une erreur de compilation)
- Clarté du code : on voit immédiatement qu'il y a héritage

### Pourquoi redéfinir ces méthodes ?

**GameObject** calcule les bornes avec `width` et `height` **fixes** :
```java
// Dans GameObject
public double getXLeft() { return getX() - width / 2.0; }
```

**Character** doit tenir compte de la **rotation** :
```java
// Dans Character
@Override
public double getXLeft() { return getX() - demiLargeurCollision(); }
//                                          ^^^^^^^^^^^^^^^^^^^^^^
//                                          Ajusté selon rotation !
```

### Exemple visuel

**Joueur à (100, 100), width=80, height=20**

#### Rotation 0° (Nord)
```
getXLeft()  = 100 - 40 = 60
getXRight() = 100 + 40 = 140
getYTop()   = 100 - 10 = 90
getYBottom()= 100 + 10 = 110

        90
        ↓
   ┌─────────┐
60 │    •    │ 140
   └─────────┘
        ↑
       110
```

#### Rotation 90° (Est)
```
getXLeft()  = 100 - 10 = 90  ⚠️ Inversé !
getXRight() = 100 + 10 = 110
getYTop()   = 100 - 40 = 60  ⚠️ Inversé !
getYBottom()= 100 + 40 = 140

      60
      ↓
    ┌───┐
90  │ • │ 110
    │   │
    └───┘
      ↑
     140
```

**Sans cette surcharge, les collisions seraient fausses quand le personnage tourne !**

---

## 🚀 La méthode centrale : `move()`

### Signature

```java
public void move(double dx, double dy, double rotation, List<GameObject> gos)
```

#### Paramètres

| Paramètre | Type | Signification | Exemples |
|-----------|------|---------------|----------|
| `dx` | `double` | Déplacement horizontal | `+3` (droite), `-3` (gauche), `0` (immobile) |
| `dy` | `double` | Déplacement vertical | `+3` (bas), `-3` (haut), `0` (immobile) |
| `rotation` | `double` | Orientation en degrés | `0` (Nord), `90` (Est), `180` (Sud), `270` (Ouest) |
| `gos` | `List<GameObject>` | Tous les objets du monde | Murs, items, autres personnages |

### Algorithme en 4 étapes

```java
public void move(double dx, double dy, double rotation, List<GameObject> gos) {
    // ETAPE 1 : APPLIQUER LE MOUVEMENT
    setX(getX() + dx);              // Nouvelle position X
    setY(getY() + dy);              // Nouvelle position Y
    getToken().setRotate(rotation); // Nouvelle orientation

    // Calcul des demi-dimensions (ajustées selon rotation)
    double demiW = demiLargeurCollision();
    double demiH = demiHauteurCollision();

    // ETAPES 2-3-4 : COLLISION + REPOSITIONNEMENT + COMPORTEMENT
    for (GameObject go : gos) {
        // Traiter uniquement les objets valides (pas soi-même et objets actifs)
        if (go != this && go.isEnable()) {
            
            if (collideLeft(go)) {
                setX(go.getXRight() + demiW);  // Repositionner
                onCollideWith(go);              // Comportement spécifique
            } 
            else if (collideRight(go)) {
                setX(go.getXLeft() - demiW);
                onCollideWith(go);
            } 
            else if (collideTop(go)) {
                setY(go.getYBottom() + demiH);
                onCollideWith(go);
            } 
            else if (collideBottom(go)) {
                setY(go.getYTop() - demiH);
                onCollideWith(go);
            }
        }
    }
}
```

### Note importante sur les conditions

Dans la boucle `for`, nous utilisons une condition positive pour traiter les objets :

```java
if (go != this && go.isEnable()) {
    // Traiter les collisions
}
```

**Ceci est strictement équivalent à :**

```java
if (go == this) continue;
if (!go.isEnable()) continue;
// Traiter les collisions
```

**Les deux versions sont correctes et produisent exactement le même résultat :**

| Version | Description | Avantage |
|---------|-------------|----------|
| **Avec `continue`** | "Si invalide, passe au suivant" | Plus compact, utilisé en industrie |
| **Avec condition positive** | "Si valide, traite-le" | Plus intuitif pour les débutants |

Le mot-clé `continue` signifie "arrête l'itération actuelle et passe à l'élément suivant de la boucle". En utilisant `continue`, on évite d'imbriquer le code dans un `if`, mais le résultat est identique.

---

## 🎬 Exemple d'exécution étape par étape

### Situation initiale

```
Joueur en (100, 100), regarde Nord (rotation=0)
Vitesse = 3
Mur vertical en X=140

   60        140        
    ↓         ↓
┌────────┐ ┏━━━┓
│ Joueur │ ┃Mur┃
│   👤   │ ┃   ┃
└────────┘ ┗━━━┛
    ↑
   100
```

### L'utilisateur appuye sur (Droite)

```java
joueur.move(3, 0, 90, gos);
//          ^  ^  ^
//          dx dy rotation
```

#### Étape 1 : Application du mouvement

```java
setX(100 + 3);  // X devient 103
setY(100 + 0);  // Y reste 100
getToken().setRotate(90);  // Tourne vers l'Est
```

**Position apres mouvement** :
```
   63        140
    ↓         ↓
   ┌────────┐┏━━━┓
   │ Joueur ││Mur┃  COLLISION DETECTEE
   │   👤→  ││   ┃
   └────────┘┗━━━┛
       ↑
      103
```

#### Étape 2 : Détection de collision

```java
demiW = demiLargeurCollision();  // rotation=90 → height/2 = 20/2 = 10
demiH = demiHauteurCollision();  // rotation=90 → width/2 = 80/2 = 40

// Bornes du joueur (rotation 90°) :
getXLeft()  = 103 - 10 = 93
getXRight() = 103 + 10 = 113  (Depasse le mur)
getYTop()   = 100 - 40 = 60
getYBottom()= 100 + 40 = 140

// Bornes du mur :
mur.getXLeft()  = 140
mur.getXRight() = 160
```

**Test `collideRight(mur)` :**
```java
getY() >= mur.getYTop()      (100 >= ...) true
getY() <= mur.getYBottom()   (100 <= ...) true
getXRight() >= mur.getXLeft()(113 >= 140) false
```

Hmm, pas de collision detectee ? Attendez !

En realite, le joueur **entre dans le mur** progressivement. Au prochain frame, il sera plus a droite et **alors** la collision sera detectee.

#### Etape 3 : Repositionnement (au prochain frame ou collision = true)

```java
if (collideRight(mur)) {
    setX(mur.getXLeft() - demiW);  // X = 140 - 10 = 130
    onCollideWith(mur);
}
```

**Position finale** :
```
   120       140
    ↓         ↓
   ┌────────┐┏━━━┓
   │ Joueur │┃Mur┃  Recale au bord
   │   👤→  │┃   ┃
   └────────┘┗━━━┛
       ↑
      130
```

**C'est ce `130` que vous voyez dans la console.**

Ce n'est **pas une erreur**, c'est juste la **position X finale** du joueur apres repositionnement au bord du mur.

#### Etape 4 : Comportement specifique

```java
// Dans Joueur.onCollideWith()
if (go instanceof Item) {
    drop((Item) go);  // Pas un Item ici
} 
// Rien d'autre à faire, le repositionnement est déjà fait !
```

---

## Les methodes de collision par cote

### Structure commune

Toutes les 4 méthodes ont la **même structure** :

```java
public boolean collideXXX(GameObject elem) {
    if (!elem.isEnable()) return false;  // Sécurité
    
    // Conditions de collision spécifiques au côté
    return condition1
        && condition2
        && condition3
        && condition4;
}
```

### Détail : `collideLeft()`

```java
public boolean collideLeft(GameObject elem) {
    if (!elem.isEnable()) return false;
    
    double xGauchePerso = getXLeft();
    return getY() >= elem.getYTop()           // (1)
        && getY() <= elem.getYBottom()        // (2)
        && xGauchePerso <= elem.getXRight()   // (3)
        && xGauchePerso >= elem.getXLeft();   // (4)
}
```

#### Explication visuelle

**Collision par la GAUCHE** = Le côté gauche du personnage touche l'objet

```
Personnage            Objet
    •──────┐         ┏━━━━┓
    │      │    ⚠️   ┃    ┃
    └──────┘         ┗━━━━┛
    ↑                ↑    ↑
  xGauchePerso   getXLeft getXRight
```

**Conditions** :

1. `getY() >= elem.getYTop()` : Le centre du perso est **au-dessus ou au niveau** du haut de l'objet
2. `getY() <= elem.getYBottom()` : Le centre du perso est **en-dessous ou au niveau** du bas de l'objet
3. `xGauchePerso <= elem.getXRight()` : Le bord gauche du perso est **à gauche ou au niveau** du bord droit de l'objet
4. `xGauchePerso >= elem.getXLeft()` : Le bord gauche du perso est **à droite ou au niveau** du bord gauche de l'objet

**Les 4 conditions doivent être vraies simultanément pour qu'il y ait collision !**

### Schéma récapitulatif des 4 côtés

```
        collideTop()
             ↓
      ╔═════════════╗
      ║             ║
  ←   ║      •      ║   → collideRight()
collideLeft()       ║
      ║             ║
      ╚═════════════╝
             ↑
      collideBottom()
```

### Pourquoi tester `!elem.isEnable()` ?

Un objet **desactive** (comme une piece deja ramassee) ne doit **plus** causer de collision.

**Exemple** :
```java
Coin coin = new Coin(200, 300);
joueur.drop(coin);  // Desactive la piece

// Maintenant, meme si le joueur traverse la position (200, 300),
// collideLeft(coin) retournera FALSE car coin.isEnable() = false
```

---

## La methode abstraite `onCollideWith()`

```java
public abstract void onCollideWith(GameObject go);
```

### Pourquoi abstraite ?

Chaque type de personnage réagit **différemment** aux collisions :

| Personnage | Collision avec Mur | Collision avec Item | Collision avec autre personnage |
|------------|-------------------|---------------------|--------------------------------|
| **Joueur** | Deja repositionne par `move()` | Ramasse l'item (`drop`) | Subit des degats |
| **Monster** | Change de direction | Ignore | Inflige des degats si c'est le joueur |

**Character ne peut pas deviner** ces comportements, il delegue donc aux classes filles.

### Implementations concretes

#### Dans `Joueur`

```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);  // Ramasser l'item
    }
    // Pas besoin de repositionner : deja fait par Character.move()
}
```

#### Dans `Monster`

```java
@Override
public void onCollideWith(GameObject go) {
    changeDirection();  // Rebondir
    
    if (go instanceof Joueur) {
        ((Joueur) go).reciveDamages(2);  // Attaquer le joueur
    }
}
```

---

## Principes POO illustres

### 1. **Heritage**

Character **herite** de GameObject et **ajoute** des fonctionnalites :

```
GameObject
├── position (x, y)
├── dimensions (width, height)
├── token (visuel)
└── enable (actif/désactivé)

Character (AJOUTE)
├── vitesse
├── move()
├── collisions rotation-aware
└── onCollideWith() [abstrait]
```

### 2. **Abstraction**

Character est abstraite car :
- On ne cree **jamais** de `new Character()` (pas de sens)
- On cree des `new Joueur()` ou `new Monster()`

**Un Character est un concept abstrait, pas un objet concret.**

### 3. **Polymorphisme**

```java
List<Character> personnages = new ArrayList<>();
personnages.add(new Joueur(100, 100));
personnages.add(new Monster(200, 200));

for (Character c : personnages) {
    c.move(3, 0, 90, gos);  // Même appel...
    // Mais onCollideWith() aura un comportement différent !
}
```

### 4. **Encapsulation**

Les methodes `demiLargeurCollision()` et `demiHauteurCollision()` sont **private** :
- Detail d'implementation cache
- Peut etre modifie sans casser le code externe
- Simplifie l'interface publique de la classe

### 5. **Template Method Pattern**

`move()` est un **modele** (template) qui definit le **squelette** de l'algorithme :
1. Appliquer le mouvement
2. Detecter les collisions
3. Repositionner
4. Appeler `onCollideWith()` (point d'extension pour les classes filles)

---

## Pieges courants et solutions

### Piege 1 : Oublier la rotation dans les dimensions

```java
// FAUX - Dimensions fixes
@Override
public double getXLeft() { return getX() - getWidth() / 2.0; }

// CORRECT - Dimensions ajustees selon rotation
@Override
public double getXLeft() { return getX() - demiLargeurCollision(); }
```

**Consequence** : Collisions fausses quand le personnage tourne a 90 ou 270 degres.

### Piege 2 : Tester `go == this` apres les collisions

```java
// FAUX - Test trop tard
for (GameObject go : gos) {
    if (collideLeft(go)) {
        if (go == this) continue;  // Trop tard, deja calcule
        // ...
    }
}

// CORRECT - Test au debut
for (GameObject go : gos) {
    if (go != this && go.isEnable()) {  // Evite les calculs inutiles
        if (collideLeft(go)) {
            // ...
        }
    }
}
```

### Piege 3 : Oublier de tester `isEnable()`

```java
// FAUX - Collision avec objets desactives
if (collideLeft(elem)) {
    // Une piece ramassee peut encore bloquer
}

// CORRECT - Tester isEnable() dans les methodes de collision
public boolean collideLeft(GameObject elem) {
    if (!elem.isEnable()) return false;
    // ...
}
```

### Piege 4 : Double repositionnement

```java
// FAUX - Repositionner dans move() ET dans onCollideWith()
// Character.move()
if (collideLeft(go)) {
    setX(go.getXRight() + demiW);  // Repositionnement 1
    onCollideWith(go);
}

// Joueur.onCollideWith()
public void onCollideWith(GameObject go) {
    repositionAbout(go);  // Repositionnement 2 (doublon)
}

// CORRECT - Repositionner une seule fois dans move()
// Joueur.onCollideWith()
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);
    }
    // Pas de repositionnement ici
}
```

---

## Points cles a retenir

| Concept | Explication |
|---------|-------------|
| **Vitesse** | Pixels de deplacement par frame (generalement 1-5) |
| **Rotation-aware** | Les dimensions de collision s'inversent a 90 et 270 degres |
| **demiLargeurCollision()** | Largeur ajustee : width/2 (0/180°) ou height/2 (90/270°) |
| **move()** | Applique mouvement puis detecte collisions puis repositionne puis appelle onCollideWith |
| **collideXXX()** | Teste la collision d'un cote specifique avec 4 conditions |
| **onCollideWith()** | Methode abstraite pour les comportements specifiques (ramasser, rebondir, etc.) |
| **Repositionnement** | Fait dans `move()`, pas dans `onCollideWith()` (eviter doublon) |
| **@Override** | Indique qu'on redefinit une methode de GameObject |

---

## Questions frequentes

### Pourquoi ne pas annuler le mouvement au lieu de repositionner ?

**Annuler** = remettre a l'ancienne position donne un effet "teleportation" brutal
**Repositionner** = placer au bord donne un mouvement fluide, sensation naturelle

### Pourquoi tester 4 cotes au lieu d'une collision globale ?

Pour **repositionner correctement**. Si on sait que la collision est par la GAUCHE, on recale a DROITE de l'objet.

### Que se passe-t-il si le personnage est coince entre 2 murs ?

La boucle traite les collisions **sequentiellement** :
1. Collision avec mur1 puis repositionnement
2. Collision avec mur2 puis repositionnement
3. Le personnage finit "coince" entre les deux (comportement attendu)

### Pourquoi `double` pour dx/dy mais `int` pour vitesse ?

- `vitesse` (int) = valeur de base stable
- `dx/dy` (double) = permet des calculs plus complexes si besoin (ex: vitesse fois 0.5 pour ralentissement)

### C'est quoi le "130" dans la console ?

C'est la **position X finale** du joueur apres repositionnement au bord d'un mur. Ce n'est **pas une erreur**, juste une trace de debug quelque part dans votre code (probablement un `System.out.println()`).

---

## Liens avec les autres classes

### Character utilise :
- **GameObject** : herite de position, dimensions, token, bornes AABB
- **List de GameObject** : pour tester les collisions avec tous les objets

### Character est utilise par :
- **Joueur** : implemente `onCollideWith()` pour ramasser items
- **Monster** : implemente `onCollideWith()` pour rebondir et attaquer

### Prochaines classes a etudier :
1. **Joueur** : Gestion des vies, score, items, degats
2. **Monster** : IA simple (deplacement automatique, changement de direction)

---

## Conclusion

**Character** est le **coeur du systeme de deplacement** de votre jeu. En mutualisant la logique de collision et de repositionnement, vous :

- Evitez la duplication de code
- Facilitez la maintenance (1 bug = 1 seul endroit a corriger)
- Uniformisez le comportement de tous les personnages
- Respectez les principes POO (heritage, abstraction, polymorphisme)

Cette architecture solide vous permet d'ajouter facilement de nouveaux types de personnages (Boss, PNJ, animaux...) sans reecrire la logique de collision.

# Explication détaillée de la classe `Joueur`

## Vue d'ensemble

La classe **`Joueur`** représente le **personnage contrôlé par le joueur** via le clavier. C'est une classe **concrète** qui hérite de `Character` et implémente tous les comportements spécifiques au joueur : gestion de la vie, du score, ramassage d'items, et réception de dégâts.

### Hiérarchie d'héritage

```
GameObject (abstraite)
    |
    v
Character (abstraite)
    |
    v
Joueur (concrète) <-- Vous êtes ici
```

### Pourquoi une classe Joueur ?

Le joueur a des **comportements uniques** que les monstres n'ont pas :
- Accumulation de points (score)
- Gestion de points de vie affichés dans le HUD
- Ramassage d'items
- Réception de dégâts avec effet visuel de recul

> Analogie : GameObject est la "fondation", Character ajoute les "roues", et Joueur ajoute le "tableau de bord et les contrôles".

---

## Les attributs

### Attribut `live` (points de vie)

```java
private int live = 10;
```

#### Rôle

C'est le nombre de **points de vie** du joueur. Quand il tombe à 0, c'est le **Game Over**.

**Caractéristiques** :
- Valeur initiale : 10
- Valeur minimum : 0 (ne peut jamais être négatif)
- Valeur maximum : Pas de limite dans le code actuel (peut être étendu)

#### Modification

La vie ne peut diminuer qu'avec la méthode `reciveDamages(int x)` qui garantit que `live >= 0`.

**Exemple d'utilisation** :
```java
Joueur joueur = new Joueur(100, 100);
System.out.println(joueur.getLive());  // Affiche : 10

// Le joueur se fait attaquer par un monstre
joueur.reciveDamages(2);
System.out.println(joueur.getLive());  // Affiche : 8

// Attaque massive
joueur.reciveDamages(100);
System.out.println(joueur.getLive());  // Affiche : 0 (pas -92 !)
```

---

### Attribut `points` (score)

```java
private int points = 0;
```

#### Rôle

C'est le **score** du joueur, qui augmente quand il ramasse des items.

**Valeurs des items** :
- Pièce (`Coin`) : +1 point
- Rubis (`Ruby`) : +3 points

#### Modification

Le score augmente via la méthode `drop(Item i)` qui ajoute `i.getValue()` au total.

**Exemple d'utilisation** :
```java
Joueur joueur = new Joueur(100, 100);
System.out.println(joueur.getPoints());  // Affiche : 0

Coin piece = new Coin(200, 200);
joueur.drop(piece);
System.out.println(joueur.getPoints());  // Affiche : 1

Ruby rubis = new Ruby(300, 300);
joueur.drop(rubis);
System.out.println(joueur.getPoints());  // Affiche : 4 (1 + 3)
```

---

## Le constructeur

```java
public Joueur(double x, double y) {
    super(x, y, 80, 20, 3);
}
```

### Décryptage des paramètres

| Paramètre | Valeur | Signification |
|-----------|--------|---------------|
| `x` | Variable | Position X initiale (centre du joueur) |
| `y` | Variable | Position Y initiale (centre du joueur) |
| `80` | Fixe | Largeur du joueur (sprite horizontal) |
| `20` | Fixe | Hauteur du joueur (sprite horizontal) |
| `3` | Fixe | Vitesse de déplacement (3 pixels/frame) |

### Appel de `super()`

Le mot-clé `super()` appelle le **constructeur de la classe parente** (`Character`), qui lui-même appelle le constructeur de `GameObject`.

**Chaîne d'appels** :
```
Joueur(100, 100)
    |
    v
Character(100, 100, 80, 20, 3)
    |
    v
GameObject(100, 100, 80, 20)
    |
    v
createToken(100, 100)  // Exécute la version dans Joueur !
```

### Pourquoi ces dimensions ?

Le joueur a un sprite **horizontal** (80×20) :
- Largeur 80 : Le joueur est "long" horizontalement
- Hauteur 20 : Le joueur est "fin" verticalement

**Visualisation** :
```
Rotation 0° (Nord)          Rotation 90° (Est)
┌──────────────────┐        ┌────┐
│      Joueur      │        │    │
└──────────────────┘        │Joue│
    80px × 20px             │ur  │
                            │    │
                            └────┘
                           20px × 80px
```

Quand le joueur tourne à 90° ou 270°, les dimensions de collision **s'inversent** automatiquement grâce à `Character`.

---

## Les getters pour le HUD

### `getLive()`

```java
public int getLive() { 
    return live; 
}
```

**Utilisation dans Main.java** :
```java
hudVie.setText("Vie : " + joueur.getLive());
```

Permet d'afficher en temps réel les points de vie du joueur à l'écran.

---

### `getPoints()`

```java
public int getPoints() { 
    return points; 
}
```

**Utilisation dans Main.java** :
```java
hudPoints.setText("Points : " + joueur.getPoints());
```

Permet d'afficher en temps réel le score du joueur à l'écran.

---

### `getRotation()`

```java
public double getRotation() { 
    return getToken().getRotate(); 
}
```

**Rôle** : Récupère l'orientation actuelle du joueur (0, 90, 180, 270).

**Utilisation** :
- Dans le clavier (`Main.java`) pour conserver la rotation actuelle
- Dans `reciveDamages()` pour calculer le recul dans la bonne direction

**Exemple** :
```java
double r = joueur.getRotation();

if (r == 0)   { /* Regarde vers le nord */ }
if (r == 90)  { /* Regarde vers l'est */ }
if (r == 180) { /* Regarde vers le sud */ }
if (r == 270) { /* Regarde vers l'ouest */ }
```

---

## La méthode `createToken()`

```java
@Override
public void createToken(double x, double y) {
    System.out.println("Méthode createToken du joueur appelée");

    // Corps du joueur (ellipse)
    Ellipse corp = new Ellipse(0, 0, getWidth() / 2, getHeight() / 2);
    corp.setFill(Color.DARKOLIVEGREEN);
    
    // Tête
    Circle tete = new Circle(0, 0, 15);
    
    // Main
    Circle main = new Circle(32, -10, 6);
    
    // Épée
    Rectangle sword = new Rectangle(25, -13, 15, 3);
    sword.setFill(Color.WHITE);

    // Assemblage de toutes les formes
    Group g = new Group(corp, tete, main, sword);
    g.setLayoutX(x);
    g.setLayoutY(y);

    setToken(g);
}
```

### Composition du joueur

Le joueur est composé de **4 formes géométriques** :

#### 1. Le corps (Ellipse)

```java
Ellipse corp = new Ellipse(0, 0, getWidth() / 2, getHeight() / 2);
```

**Paramètres** :
- `0, 0` : Centre au point (0, 0) **relatif au Group**
- `getWidth() / 2` : Rayon horizontal = 80/2 = 40
- `getHeight() / 2` : Rayon vertical = 20/2 = 10

**Résultat** : Une ellipse verte olive de 80×20 pixels.

#### 2. La tête (Circle)

```java
Circle tete = new Circle(0, 0, 15);
```

**Paramètres** :
- `0, 0` : Centre au milieu du corps
- `15` : Rayon de 15 pixels

**Résultat** : Un cercle noir de 30 pixels de diamètre.

#### 3. La main (Circle)

```java
Circle main = new Circle(32, -10, 6);
```

**Paramètres** :
- `32` : Décalé de 32 pixels à droite (vers l'avant du joueur)
- `-10` : Décalé de 10 pixels vers le haut
- `6` : Rayon de 6 pixels

**Résultat** : Un petit cercle noir représentant la main qui tient l'épée.

#### 4. L'épée (Rectangle)

```java
Rectangle sword = new Rectangle(25, -13, 15, 3);
sword.setFill(Color.WHITE);
```

**Paramètres** :
- `25, -13` : Position (coin supérieur gauche du rectangle)
- `15, 3` : Dimensions (15 pixels de long, 3 pixels de large)
- Couleur : Blanc

**Résultat** : Une fine barre blanche représentant l'épée.

### Assemblage dans un Group

```java
Group g = new Group(corp, tete, main, sword);
```

Toutes les formes sont regroupées dans un **seul conteneur** `Group`. Cela permet de :
- Déplacer tout le joueur d'un coup (`g.setLayoutX()`)
- Tourner tout le joueur d'un coup (`g.setRotate()`)
- Masquer tout le joueur d'un coup (`g.setVisible()`)

### Positionnement dans la scène

```java
g.setLayoutX(x);
g.setLayoutY(y);
```

Le Group est positionné à la position `(x, y)` demandée dans le monde JavaFX.

### Enregistrement du token

```java
setToken(g);
```

**CRITIQUE** : Cette ligne est **obligatoire** ! Elle stocke le Group dans l'attribut `token` hérité de `GameObject`.

Sans cette ligne, `token` reste `null` et le jeu crash avec une `NullPointerException`.

---

## La méthode `drop(Item i)`

```java
public void drop(Item i) {
    i.disable();            // Désactive l'item (invisible + plus de collision)
    points += i.getValue(); // Ajoute la valeur de l'item au score
}
```

### Étape par étape

#### Étape 1 : Désactivation de l'item

```java
i.disable();
```

Appelle la méthode `disable()` de la classe `Item`, qui fait :
```java
public void disable() {
    setEnable(false);  // Désactive l'objet
}
```

**Conséquences** :
- `token.setVisible(false)` : L'item disparaît de l'écran
- `isEnable()` retourne `false` : L'item ne cause plus de collision

#### Étape 2 : Ajout des points

```java
points += i.getValue();
```

Ajoute la valeur de l'item au score du joueur.

**Rappel des valeurs** :
- `Coin` : `getValue()` retourne 1
- `Ruby` : `getValue()` retourne 3

### Exemple complet

```java
Joueur joueur = new Joueur(100, 100);
Coin piece = new Coin(200, 200);

System.out.println(joueur.getPoints());  // 0
System.out.println(piece.isEnable());    // true

// Le joueur ramasse la pièce
joueur.drop(piece);

System.out.println(joueur.getPoints());  // 1
System.out.println(piece.isEnable());    // false
```

---

## La méthode `reciveDamages(int x)`

```java
public void reciveDamages(int x) {
    // Retrait des points de vie (minimum 0)
    live = Math.max(0, live - x);

    // Effet de recul : 10 pixels dans la direction opposée
    double r = getRotation();
    
    if (r == 0) {
        // Regarde Nord (haut) -> recule vers le bas
        setY(getY() + 10);
    } 
    else if (r == 180) {
        // Regarde Sud (bas) -> recule vers le haut
        setY(getY() - 10);
    } 
    else if (r == 90) {
        // Regarde Est (droite) -> recule vers la gauche
        setX(getX() - 10);
    } 
    else if (r == 270) {
        // Regarde Ouest (gauche) -> recule vers la droite
        setX(getX() + 10);
    }
}
```

### Étape 1 : Retrait des points de vie

```java
live = Math.max(0, live - x);
```

**Décryptage de `Math.max()`** :

`Math.max(a, b)` retourne le **plus grand** des deux nombres.

**Exemples** :
```java
// Cas normal
live = 10;
live = Math.max(0, 10 - 2);  // Math.max(0, 8) = 8

// Cas limite
live = 3;
live = Math.max(0, 3 - 5);   // Math.max(0, -2) = 0 (pas de vie négative !)
```

**Pourquoi cette protection ?**

Sans `Math.max()`, on pourrait avoir `live = -2`, ce qui n'a pas de sens dans un jeu. Le joueur est soit vivant (live > 0), soit mort (live = 0).

### Étape 2 : Effet de recul

Le joueur **recule de 10 pixels** dans la **direction opposée** à celle qu'il regarde.

#### Logique du recul

| Rotation | Direction du regard | Direction du recul | Code |
|----------|--------------------|--------------------|------|
| **0°**   | Nord (haut)        | Sud (bas)          | `setY(getY() + 10)` |
| **180°** | Sud (bas)          | Nord (haut)        | `setY(getY() - 10)` |
| **90°**  | Est (droite)       | Ouest (gauche)     | `setX(getX() - 10)` |
| **270°** | Ouest (gauche)     | Est (droite)       | `setX(getX() + 10)` |

#### Visualisation

**Joueur regarde vers le Nord (rotation = 0°)** :
```
Avant le dégât         Après le dégât
     ^                      ^
     |                      |
  ┌─────┐              ┌─────┐
  │  J  │              │     │
  └─────┘              │  J  │ <- Recule vers le bas
  Position Y           └─────┘
                       Position Y + 10
```

**Joueur regarde vers l'Est (rotation = 90°)** :
```
Avant le dégât         Après le dégât

  ┌─────┐ ->        ┌─────┐ ->
  │  J  │           │  J  │
  └─────┘           └─────┘
  Position X     Position X - 10 (recule vers la gauche)
```

### Pourquoi cet effet de recul ?

C'est un **feedback visuel** important pour le joueur :
1. Indique clairement qu'il a subi des dégâts
2. Crée une sensation d'impact
3. Éloigne temporairement le joueur de la source de danger

---

## La méthode `onCollideWith(GameObject go)`

```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);
    }
    // Pas besoin de repositionner : Character.move() s'en est déjà occupé
}
```

### Rôle de cette méthode

C'est l'**implémentation concrète** de la méthode abstraite `onCollideWith()` définie dans `Character`.

Elle définit ce que fait **spécifiquement le joueur** quand il entre en collision avec un objet.

### Logique de collision

#### Cas 1 : Collision avec un Item

```java
if (go instanceof Item) {
    drop((Item) go);
}
```

**Opérateur `instanceof`** : Teste si un objet est d'un type donné.

**Exemples** :
```java
Coin piece = new Coin(100, 100);
Ruby rubis = new Ruby(200, 200);
Mur mur = new Mur(300, 300, 40, 100);

piece instanceof Item     // true
rubis instanceof Item     // true
mur instanceof Item       // false

piece instanceof Coin     // true
piece instanceof Ruby     // false
```

**Comportement** : Si l'objet touché est un Item (Coin ou Ruby), le joueur le ramasse via `drop()`.

#### Cas 2 : Collision avec autre chose (mur, monstre)

```java
// Pas besoin de repositionner : Character.move() s'en est déjà occupé
```

**Important** : Le joueur ne fait rien de spécial car :
1. `Character.move()` a déjà repositionné le joueur au bord de l'objet
2. Les dégâts des monstres sont gérés dans `Monster.onCollideWith()`

### Exemple de flux complet

**Situation** : Le joueur se déplace vers la droite et touche une pièce.

```java
// Dans Main.java (gestion du clavier)
joueur.move(3, 0, 90, gos);  // dx=3, dy=0, rotation=90°

// Dans Character.move()
setX(getX() + 3);              // Déplacement
// ... collision détectée avec la pièce ...
onCollideWith(coin);           // Appelle Joueur.onCollideWith()

// Dans Joueur.onCollideWith()
if (coin instanceof Item) {    // true
    drop(coin);                // Ramasse la pièce
}
```

**Résultat** :
- La pièce disparaît
- Le score augmente de 1
- Le joueur continue sa route

---

## La méthode `repositionAbout(GameObject go)`

```java
private void repositionAbout(GameObject go) {
    // Dimensions de collision selon rotation (0/180 = normal, 90/270 = inversé)
    double actualWidth;
    if (getRotation() == 0 || getRotation() == 180) {
        actualWidth = getWidth();
    } else {
        actualWidth = getHeight();
    }
    
    double actualHeight;
    if (getRotation() == 0 || getRotation() == 180) {
        actualHeight = getHeight();
    } else {
        actualHeight = getWidth();
    }

    // Repositionnement selon le côté de collision
    if (collideLeft(go)) {
        double newX = go.getXRight() + actualWidth / 2 + 1;
        setX(newX);
    } 
    else if (collideRight(go)) {
        double newX = go.getXLeft() - actualWidth / 2 - 1;
        setX(newX);
    } 
    else if (collideTop(go)) {
        double newY = go.getYBottom() + actualHeight / 2 + 1;
        setY(newY);
    } 
    else if (collideBottom(go)) {
        double newY = go.getYTop() - actualHeight / 2 - 1;
        setY(newY);
    }
}
```

### Rôle de cette méthode

C'est une méthode **utilitaire** qui permet de **repositionner manuellement** le joueur au bord d'un objet en cas de collision.

### Pourquoi elle existe ?

#### Contexte pédagogique

Le professeur demande cette méthode dans l'énoncé pour que vous compreniez la **logique de repositionnement**.

#### Usage dans le projet

**Dans le fonctionnement normal** : Cette méthode **n'est pas appelée** car `Character.move()` gère déjà le repositionnement automatiquement.

**Cas d'usage potentiel** : Elle peut être utilisée pour un contrôle manuel si le joueur se retrouve coincé dans une situation complexe (bug, collision multiple, etc.).

### Logique de repositionnement

#### Étape 1 : Calcul des dimensions ajustées

```java
double actualWidth;
if (getRotation() == 0 || getRotation() == 180) {
    actualWidth = getWidth();
} else {
    actualWidth = getHeight();
}
```

**Rappel** : Quand le joueur tourne à 90° ou 270°, ses dimensions s'inversent.

| Rotation | `actualWidth` | `actualHeight` |
|----------|---------------|----------------|
| 0° ou 180° | `getWidth()` (80) | `getHeight()` (20) |
| 90° ou 270° | `getHeight()` (20) | `getWidth()` (80) |

#### Étape 2 : Repositionnement selon le côté

**Collision par la GAUCHE** :
```java
if (collideLeft(go)) {
    double newX = go.getXRight() + actualWidth / 2 + 1;
    setX(newX);
}
```

**Décomposition** :
- `go.getXRight()` : Bord droit de l'objet
- `+ actualWidth / 2` : Demi-largeur du joueur
- `+ 1` : Petit décalage de sécurité (évite de rester collé)

**Résultat** : Le joueur est placé juste à droite de l'objet, sans le toucher.

**Schéma** :
```
Avant                    Après
  Joueur   Mur          Joueur  Mur
    ┌─┐   ┏━━┓          ┌─┐   ┏━━┓
    │J│   ┃  ┃   ->     │J│   ┃  ┃
    └─┘   ┗━━┛          └─┘   ┗━━┛
    ^     ^                ^   ^
    |     |                |   |
  centre  XRight       newX   XRight
```

**Calcul de `newX`** :
```
newX = go.getXRight() + actualWidth/2 + 1
newX = 140 + 40 + 1
newX = 181
```

Les autres côtés suivent la même logique (droite, haut, bas).

### Pourquoi `+ 1` ?

Le `+ 1` est un **décalage de sécurité** pour éviter que le joueur reste "collé" au mur et que la collision soit détectée à nouveau au prochain frame.

---

## Principes POO illustrés

### 1. Heritage

Joueur **hérite** de Character, qui hérite de GameObject.

**Ce que Joueur hérite** :
- De GameObject : position, dimensions, token, enable
- De Character : vitesse, move(), collisions rotation-aware

**Ce que Joueur ajoute** :
- Attributs : live, points
- Méthodes : drop(), reciveDamages()
- Implémentation : onCollideWith()

### 2. Surcharge de méthode (Override)

```java
@Override
public void onCollideWith(GameObject go) {
    // Implémentation spécifique au joueur
}
```

Joueur **redéfinit** la méthode abstraite de Character pour implémenter son propre comportement.

### 3. Polymorphisme

```java
Character perso = new Joueur(100, 100);
perso.onCollideWith(item);  // Appelle la version JOUEUR, pas Character !
```

Même si la variable est de type `Character`, c'est bien la méthode de `Joueur` qui est exécutée (résolution dynamique à l'exécution).

### 4. Encapsulation

Les attributs `live` et `points` sont **private** :
- Impossible de faire `joueur.live = -50` depuis l'extérieur
- Accès contrôlé via getters
- Modification contrôlée via `reciveDamages()` et `drop()`

### 5. Operateur instanceof

```java
if (go instanceof Item) {
    // Traitement spécifique aux items
}
```

Permet de tester le type réel d'un objet à l'exécution et d'adapter le comportement en conséquence.

---

## Pieges courants et solutions

### Piege 1 : Oublier setToken()

```java
// FAUX
@Override
public void createToken(double x, double y) {
    Group g = new Group(...);
    g.setLayoutX(x);
    g.setLayoutY(y);
    // Oubli de setToken(g) !
}
```

**Consequence** : `token` reste `null`, crash avec `NullPointerException` quand on essaie d'afficher le joueur.

**CORRECT** :
```java
@Override
public void createToken(double x, double y) {
    Group g = new Group(...);
    g.setLayoutX(x);
    g.setLayoutY(y);
    setToken(g);  // OBLIGATOIRE
}
```

### Piege 2 : Vie negative

```java
// FAUX
public void reciveDamages(int x) {
    live = live - x;  // Peut devenir négatif !
}
```

**CORRECT** :
```java
public void reciveDamages(int x) {
    live = Math.max(0, live - x);  // Minimum 0
}
```

### Piege 3 : Mauvaise direction de recul

```java
// FAUX - Le joueur recule toujours vers le bas
public void reciveDamages(int x) {
    live = Math.max(0, live - x);
    setY(getY() + 10);  // Toujours la même direction
}
```

**CORRECT** : Adapter le recul selon la rotation (code complet fourni plus haut).

### Piege 4 : Oublier le cast avec instanceof

```java
// FAUX
if (go instanceof Item) {
    drop(go);  // Erreur de compilation : go est un GameObject, pas un Item !
}

// CORRECT
if (go instanceof Item) {
    drop((Item) go);  // Cast explicite vers Item
}
```

---

## Points cles a retenir

| Concept | Explication |
|---------|-------------|
| **live** | Points de vie (10 par defaut, minimum 0) |
| **points** | Score du joueur (augmente avec les items) |
| **drop()** | Ramasse un item : le desactive et ajoute des points |
| **reciveDamages()** | Retire des points de vie et fait reculer le joueur |
| **onCollideWith()** | Ramasse les items, ignore les murs (deja repositionne) |
| **createToken()** | Cree le visuel du joueur (corps, tete, main, epee) |
| **repositionAbout()** | Methode utilitaire pour controle manuel (rarement utilisee) |
| **instanceof** | Teste le type reel d'un objet a l'execution |
| **Math.max()** | Prend le maximum de deux valeurs (protection contre negatif) |

---

## Questions frequentes

### Pourquoi `live` est un `int` et pas un `double` ?

Les points de vie sont des **valeurs discretes** (1, 2, 3...), pas des valeurs continues (1.5, 2.7...). Un `int` est plus adapte.

### Pourquoi le recul est de 10 pixels exactement ?

C'est une valeur arbitraire choisie pour l'effet visuel. Vous pouvez la modifier selon vos preferences :
- Recul plus petit (5 pixels) : effet plus subtil
- Recul plus grand (20 pixels) : effet plus dramatique

### Peut-on augmenter la vie du joueur ?

Dans le code actuel, non. Mais vous pouvez facilement ajouter une methode :
```java
public void heal(int x) {
    live = Math.min(10, live + x);  // Maximum 10
}
```

### Pourquoi `drop()` au lieu de `collect()` ou `pickup()` ?

C'est un choix de nomenclature du professeur. "Drop" signifie ici "ramasser et faire tomber de l'inventaire" (desactiver).

### Que se passe-t-il si le joueur touche un monstre ?

Le monstre appelle `joueur.reciveDamages(2)` dans sa propre methode `onCollideWith()` (voir classe Monster).

---

## Liens avec les autres classes

### Joueur utilise :
- **Character** : herite de vitesse, move(), collisions
- **GameObject** : herite de position, dimensions, token
- **Item** : pour ramasser (Coin, Ruby)

### Joueur est utilise par :
- **Main** : creation du joueur, gestion du clavier, affichage HUD
- **Monster** : pour infliger des degats via `reciveDamages()`

### Prochaines classes a etudier :
1. **Monster** : IA simple, deplacement automatique, attaque
2. **Item, Coin, Ruby** : Objets ramassables
3. **Mur** : Obstacles statiques

---

## Code complet de la classe

```java
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;

/**
 * Joueur = personnage contrôlé par le clavier.
 * Hérite de Character : a donc une vitesse, un système de collision, et un déplacement.
 * 
 * Responsabilités :
 * -
📘 Explication détaillée de la classe Joueur
🎯 Vue d'ensemble
La classe Joueur représente le personnage contrôlé par le joueur via le clavier. C'est une classe concrète qui hérite de Character et implémente tous les comportements spécifiques au joueur : gestion de la vie, du score, ramassage d'items, et réception de dégâts.
Hiérarchie d'héritage
GameObject (abstraite)
    ↓
Character (abstraite)
    ↓
Joueur (concrète) ← Vous êtes ici !
Pourquoi une classe Joueur ?
Le joueur a des comportements uniques que les monstres n'ont pas :

✅ Accumulation de points (score)
✅ Gestion de points de vie affichés dans le HUD
✅ Ramassage d'items (pièces, rubis)
✅ Réception de dégâts avec effet visuel de recul


💡 Analogie : GameObject est la "fondation", Character ajoute les "roues et le moteur", et Joueur ajoute le "tableau de bord et les contrôles".


📦 Les Attributs
1️⃣ private int live = 100
Rôle : C'est le nombre de points de vie du joueur. Quand il tombe à 0, c'est le Game Over.
javaprivate int live = 100;  // Points de vie initiaux
Caractéristiques
PropriétéValeurExplicationValeur initiale100Le joueur démarre avec 100 PVValeur minimum0Ne peut jamais être négatif (protection via Math.max())Valeur maximumPas de limite actuellePourrait être étendu avec un système de soinTypeintNombre entier (pas de demi-vie comme 7.5)
Pourquoi private ?
Encapsulation : Empêche les modifications directes depuis l'extérieur.
java// ❌ IMPOSSIBLE depuis Main.java
joueur.live = -50;  // Erreur de compilation !

// ✅ CORRECT : via la méthode contrôlée
joueur.reciveDamages(10);  // Retire 10 PV de manière sécurisée
```

#### Cycle de vie de l'attribut
```
Création du joueur
    ↓
live = 100 (initialisation)
    ↓
Monstre attaque : reciveDamages(2)
    ↓
live = 98 (100 - 2)
    ↓
Attaque massive : reciveDamages(150)
    ↓
live = 0 (Math.max(0, 98 - 150) = 0, pas -52 !)
    ↓
Game Over (vérifié dans Main.java)
Exemple d'utilisation
javaJoueur joueur = new Joueur(100, 100);
System.out.println(joueur.getLive());  // Affiche : 100

// Le joueur se fait attaquer par un monstre
joueur.reciveDamages(2);
System.out.println(joueur.getLive());  // Affiche : 98

// Attaque massive
joueur.reciveDamages(200);
System.out.println(joueur.getLive());  // Affiche : 0 (pas -102 !)

2️⃣ private int points = 0
Rôle : C'est le score du joueur, qui augmente quand il ramasse des items.
javaprivate int points = 0;  // Score initial
Système de points
ItemValeurMéthode appeléeCoin (pièce)+1 pointi.getValue() retourne 1Ruby (rubis)+3 pointsi.getValue() retourne 3
Accumulation des points
Le score s'accumule à chaque ramassage via l'opérateur += :
javapoints += i.getValue();  // Équivalent à : points = points + i.getValue()
```

**Exemple de calcul** :
```
État initial : points = 0

Ramasse Coin → points += 1  → points = 0 + 1 = 1
Ramasse Coin → points += 1  → points = 1 + 1 = 2
Ramasse Ruby → points += 3  → points = 2 + 3 = 5
Ramasse Coin → points += 1  → points = 5 + 1 = 6
Ramasse Ruby → points += 3  → points = 6 + 3 = 9
Pourquoi int et pas double ?
Les points sont discrets (1, 2, 3...), pas continus (1.5, 2.7...). Un int est plus adapté et évite les erreurs d'arrondi.
Affichage dans le HUD
java// Dans Main.java (AnimationTimer)
hudPoints.setText("Points : " + joueur.getPoints());
Le score s'affiche en temps réel en haut à gauche de l'écran.
Exemple complet
javaJoueur joueur = new Joueur(100, 100);
System.out.println(joueur.getPoints());  // 0

Coin piece1 = new Coin(200, 200);
joueur.drop(piece1);
System.out.println(joueur.getPoints());  // 1

Coin piece2 = new Coin(300, 300);
joueur.drop(piece2);
System.out.println(joueur.getPoints());  // 2

Ruby rubis = new Ruby(400, 400);
joueur.drop(rubis);
System.out.println(joueur.getPoints());  // 5 (2 + 3)

🏗️ Le Constructeur
javapublic Joueur(double x, double y) {
    super(x, y, 80, 20, 3);
}
```

### Décryptage des paramètres

Le constructeur appelle le constructeur de la classe parente `Character` avec **5 arguments** :

| Paramètre | Valeur | Signification | Unité |
|-----------|--------|---------------|-------|
| `x` | Variable | Position X initiale (centre du joueur) | pixels |
| `y` | Variable | Position Y initiale (centre du joueur) | pixels |
| `80` | **Fixe** | **Largeur** du joueur (sprite horizontal) | pixels |
| `20` | **Fixe** | **Hauteur** du joueur (sprite horizontal) | pixels |
| `3` | **Fixe** | **Vitesse** de déplacement | pixels/frame |

### Pourquoi ces dimensions : 80×20 ?

Le joueur a un sprite **horizontal** (plus large que haut) :
```
Vue de dessus (rotation 0°)
┌──────────────────┐
│      Joueur      │  ← 20 pixels de hauteur
└──────────────────┘
  ← 80 pixels de largeur →
```

**Design volontaire** : Le joueur ressemble à un personnage vu de haut (corps allongé).

### Transformation selon la rotation

Grâce au système **rotation-aware** de `Character`, les dimensions de collision **s'inversent** automatiquement :

| Rotation | Orientation | Largeur effective | Hauteur effective | Visualisation |
|----------|-------------|-------------------|-------------------|---------------|
| **0°**   | Nord (↑)    | 80 px             | 20 px             | `─────────` (horizontal) |
| **90°**  | Est (→)     | 20 px ⚠️          | 80 px ⚠️          | `│` (vertical) |
| **180°** | Sud (↓)     | 80 px             | 20 px             | `─────────` (horizontal) |
| **270°** | Ouest (←)   | 20 px ⚠️          | 80 px ⚠️          | `│` (vertical) |

**Schéma visuel** :
```
Rotation 0° (Nord)          Rotation 90° (Est)
┌──────────────────┐        ┌────┐
│      Joueur      │        │Joue│
└──────────────────┘        │ur  │
    80px × 20px             │    │
                            └────┘
                           20px × 80px
```

### Chaîne d'appels du constructeur

Quand on fait `new Joueur(100, 100)`, voici ce qui se passe :
```
1. Joueur(100, 100)
   ↓
2. super(100, 100, 80, 20, 3)  // Appel de Character
   ↓
3. Character initialise vitesse = 3
   ↓
4. super(100, 100, 80, 20)      // Appel de GameObject
   ↓
5. GameObject stocke width=80, height=20
   ↓
6. createToken(100, 100)         // ⚠️ Version du JOUEUR !
   ↓
7. Le joueur construit son Group (corps, tête, épée)
   ↓
8. setToken(g)                   // Enregistre le token
   ↓
9. Joueur prêt à être affiché ! ✅
Point critique : C'est le polymorphisme qui fait que createToken() exécute la version du Joueur, pas celle de GameObject (qui est abstraite).
Pourquoi super() ?
Le mot-clé super() est obligatoire car :

✅ On hérite de Character → on doit initialiser la partie héritée
✅ Character hérite de GameObject → on doit initialiser la position et les dimensions
✅ GameObject est abstraite → on ne peut pas faire new GameObject(), mais on doit appeler son constructeur via super()


📊 Les Getters (pour le HUD)
1️⃣ getLive()
javapublic int getLive() { 
    return live; 
}
Rôle : Retourne le nombre de points de vie actuel.
Utilisation dans Main.java :
java// Dans l'AnimationTimer (boucle de jeu)
hudVie.setText("Vie : " + joueur.getLive());
```

**Affichage dynamique** :
```
Début du jeu :  "Vie : 100"
Après attaque : "Vie : 98"
Après attaque : "Vie : 96"
Game Over :     "Vie : 0"
Pourquoi un getter ?
Sans getter, impossible d'accéder à live (attribut private) depuis Main.java :
java// ❌ IMPOSSIBLE
int vie = joueur.live;  // Erreur de compilation : live est private !

// ✅ CORRECT
int vie = joueur.getLive();  // Accès contrôlé via le getter

2️⃣ getPoints()
javapublic int getPoints() { 
    return points; 
}
Rôle : Retourne le score actuel du joueur.
Utilisation dans Main.java :
java// Dans l'AnimationTimer (boucle de jeu)
hudPoints.setText("Points : " + joueur.getPoints());
```

**Affichage dynamique** :
```
Début du jeu :    "Points : 0"
Ramasse Coin :    "Points : 1"
Ramasse Ruby :    "Points : 4"
Ramasse Coin :    "Points : 5"

3️⃣ getRotation()
javapublic double getRotation() { 
    return getToken().getRotate(); 
}
Rôle : Récupère l'orientation actuelle du joueur en degrés.
Valeurs possibles
ValeurDirectionSymbole0Nord (haut)↑90Est (droite)→180Sud (bas)↓270Ouest (gauche)←
Pourquoi cette méthode ?
Utilisée dans 2 contextes :

Dans le clavier (Main.java) : Pour conserver la rotation actuelle si le joueur reste immobile

javadouble rotation = joueur.getRotation();  // Garde la direction actuelle

// Si le joueur appuie sur Z (haut), on change la rotation :
if (e.getCode() == KeyCode.Z) {
    dy -= v; 
    rotation = 0;  // ⬅️ Nouvelle direction : Nord
}

joueur.move(dx, dy, rotation, gos);

Dans reciveDamages() : Pour calculer le recul dans la direction opposée

javadouble r = getRotation();

if (r == 0) {
    // Regarde Nord → recule vers le Sud
    setY(getY() + 10);
}
Accès direct au token JavaFX
javareturn getToken().getRotate();
Décryptage :

getToken() : Récupère le Group JavaFX (hérité de GameObject)
.getRotate() : Appelle la méthode JavaFX qui retourne la rotation en degrés

Équivalent sans getter :
java// ❌ IMPOSSIBLE depuis Main.java
double rot = joueur.token.getRotate();  // token est private !

// ✅ CORRECT
double rot = joueur.getRotation();  // Accès encapsulé

🎨 La Méthode createToken()
java@Override
public void createToken(double x, double y) {
    System.out.println("Méthode createToken du joueur appelée");

    // Corps du joueur (ellipse)
    Ellipse corp = new Ellipse(0, 0, getWidth() / 2, getHeight() / 2);
    corp.setFill(Color.DARKOLIVEGREEN);
    
    // Tête
    Circle tete = new Circle(0, 0, 15);
    
    // Main
    Circle main = new Circle(32, -10, 6);
    
    // Épée
    Rectangle sword = new Rectangle(25, -13, 15, 3);
    sword.setFill(Color.WHITE);

    // Assemblage de toutes les formes
    Group g = new Group(corp, tete, main, sword);
    g.setLayoutX(x);
    g.setLayoutY(y);

    setToken(g);  // ⚠️ CRITIQUE : initialise token
}
```

### Vue d'ensemble : Composition du joueur

Le joueur est composé de **4 formes géométriques JavaFX** :
```
      🎯 Tête (Circle)
         ⚪
         │
    ┌───┴───┐
    │ Corps │  ← Ellipse verte
    └───────┘
         │
      ⚔️ Épée + Main

Forme 1 : Le Corps (Ellipse)
javaEllipse corp = new Ellipse(0, 0, getWidth() / 2, getHeight() / 2);
corp.setFill(Color.DARKOLIVEGREEN);
```

#### Paramètres de l'Ellipse

| Paramètre | Valeur | Signification |
|-----------|--------|---------------|
| `centerX` | `0` | Centre X **relatif au Group** (pas au monde !) |
| `centerY` | `0` | Centre Y **relatif au Group** |
| `radiusX` | `getWidth() / 2 = 40` | Rayon horizontal (80 / 2) |
| `radiusY` | `getHeight() / 2 = 10` | Rayon vertical (20 / 2) |

**Calcul des dimensions** :
```
getWidth() = 80  →  radiusX = 80 / 2 = 40
getHeight() = 20 →  radiusY = 20 / 2 = 10

Dimensions totales de l'ellipse :
Largeur = 2 × 40 = 80 pixels ✅
Hauteur = 2 × 10 = 20 pixels ✅
```

**Couleur** : `Color.DARKOLIVEGREEN` (vert olive foncé)

**Schéma** :
```
        (-40, -10)          (40, -10)
             ┌────────────────┐
             │   Ellipse      │  ← 20px de haut
             │   80×20        │
             └────────────────┘
        (-40, 10)           (40, 10)

Forme 2 : La Tête (Circle)
javaCircle tete = new Circle(0, 0, 15);
```

#### Paramètres du Circle

| Paramètre | Valeur | Signification |
|-----------|--------|---------------|
| `centerX` | `0` | Centrée horizontalement sur le corps |
| `centerY` | `0` | Centrée verticalement sur le corps |
| `radius` | `15` | Rayon de 15 pixels |

**Dimensions** : Diamètre = 2 × 15 = **30 pixels**

**Couleur par défaut** : Noir (pas de `setFill()` → couleur par défaut de JavaFX)

**Positionnement** :
```
        ⚪ ← Tête (30×30)
       (0, 0)
         │
    ┌───┴───┐
    │ Corps │
    └───────┘
La tête est centrée sur le corps, ce qui crée un effet de "personnage vu de haut".

Forme 3 : La Main (Circle)
javaCircle main = new Circle(32, -10, 6);
```

#### Paramètres du Circle

| Paramètre | Valeur | Signification |
|-----------|--------|---------------|
| `centerX` | `32` | Décalée de 32 pixels **à droite** (vers l'avant du joueur) |
| `centerY` | `-10` | Décalée de 10 pixels **vers le haut** |
| `radius` | `6` | Rayon de 6 pixels (petit cercle) |

**Dimensions** : Diamètre = 2 × 6 = **12 pixels**

**Pourquoi ce positionnement ?**

La main est placée **devant** le joueur (à droite) pour donner l'impression qu'il tient l'épée.

**Schéma** :
```
        Tête
         ⚪
         │
    ┌───┴───┐
    │ Corps │          ⚫ ← Main (32, -10)
    └───────┘           │
                        ⚔️ Épée

Forme 4 : L'Épée (Rectangle)
javaRectangle sword = new Rectangle(25, -13, 15, 3);
sword.setFill(Color.WHITE);
```

#### Paramètres du Rectangle

| Paramètre | Valeur | Signification |
|-----------|--------|---------------|
| `x` | `25` | Position X du coin supérieur gauche |
| `y` | `-13` | Position Y du coin supérieur gauche |
| `width` | `15` | Largeur de l'épée |
| `height` | `3` | Hauteur de l'épée (fine barre) |

**Couleur** : `Color.WHITE` (blanc)

**Schéma détaillé** :
```
                      (25, -13)
                         ↓
                    ┌─────────┐
                    │  Épée   │ ← 3px de haut
                    └─────────┘
                    ← 15px →
```

**Rendu final** :
```
        Tête
         ⚪
         │
    ┌───┴───┐
    │ Corps │          ⚫ Main
    └───────┘          │
                   ▬▬▬ ← Épée blanche (15×3)
L'épée dépasse légèrement du corps pour créer un effet d'arme visible.

Assemblage : Le Group
javaGroup g = new Group(corp, tete, main, sword);
Qu'est-ce qu'un Group ?
Un Group est un conteneur JavaFX qui regroupe plusieurs formes géométriques et les traite comme une seule entité.
Avantages du Group
OpérationSans GroupAvec GroupDéplacercorp.setX(), tete.setX(), main.setX(), sword.setX() (4 appels)g.setLayoutX() (1 appel)TournerRotation complexe de chaque formeg.setRotate() (1 appel)Masquercorp.setVisible(), tete.setVisible(), etc.g.setVisible() (1 appel)
Ordre d'ajout = ordre d'affichage :
javaGroup g = new Group(corp, tete, main, sword);
//                  ↑     ↑     ↑     ↑
//               Arrière              Devant
Les formes sont empilées :

corp (fond)
tete (sur le corps)
main (sur la tête)
sword (au-dessus de tout)


Positionnement dans la scène
javag.setLayoutX(x);
g.setLayoutY(y);
Rôle : Place le Group complet à la position (x, y) dans le monde JavaFX.
Important : (x, y) devient le centre du joueur car toutes les formes sont dessinées autour de (0, 0) dans le Group.
Exemple :
javaJoueur joueur = new Joueur(500, 300);
// createToken(500, 300) est appelé
// g.setLayoutX(500) → Le Group est positionné à X=500
// g.setLayoutY(300) → Le Group est positionné à Y=300
```

**Schéma dans le monde** :
```
Monde JavaFX (1200×900)

(0,0) ┌─────────────────────────────┐
      │                             │
      │                             │
      │          (500,300)          │
      │             ⚪              │  ← Joueur centré en (500,300)
      │          ┌──┴──┐            │
      │          │Joeur│            │
      │          └─────┘            │
      │                             │
      └─────────────────────────────┘
                                (1200,900)

Enregistrement du token
javasetToken(g);
⚠️ CRITIQUE : Cette ligne est OBLIGATOIRE !
Que fait setToken(g) ?
java// Dans GameObject (classe parente)
protected void setToken(Group token) {
    this.token = token;
}
```

Stocke le `Group` dans l'attribut `token` hérité de `GameObject`.

#### Pourquoi c'est critique ?

Si vous oubliez `setToken(g)`, voici ce qui se passe :
```
1. token reste null
   ↓
2. addToPane(monde) est appelé
   ↓
3. if (token == null) → true
   ↓
4. throw new IllegalStateException(...) 💥 CRASH !
```

**Message d'erreur** :
```
Exception in thread "main" java.lang.IllegalStateException: 
token est null : createToken doit initialiser token
Vérification avec le message de debug
javaSystem.out.println("Méthode createToken du joueur appelée");
```

Ce `println` permet de **tracer** l'exécution et confirmer que `createToken()` est bien appelée lors de la construction.

**Console lors de l'exécution** :
```
Méthode createToken du joueur appelée
Si ce message n'apparaît pas, c'est qu'il y a un problème dans la chaîne d'héritage.

🎁 La Méthode drop(Item i)
javapublic void drop(Item i) {
    i.disable();            // Désactive l'item (invisible + plus de collision)
    points += i.getValue(); // Ajoute la valeur de l'item au score
}
Rôle
C'est la méthode qui ramasse un item (pièce ou rubis) :

Désactive l'item (il disparaît)
Augmente le score du joueur


Étape 1 : Désactivation de l'item
javai.disable();
Que fait disable() ?
java// Dans la classe Item
public void disable() {
    setEnable(false);
}
Que fait setEnable(false) ?
java// Dans la classe GameObject
public void setEnable(boolean enable) {
    this.enable = enable;              // État logique
    if (token != null) 
        token.setVisible(enable);      // État visuel (JavaFX)
}
Conséquences de la désactivation
PropriétéAvantAprèsenabletruefalse ⚠️token.isVisible()truefalse ⚠️Collision détectée✅ Oui❌ NonVisible à l'écran✅ Oui❌ Non
Pourquoi les collisions s'arrêtent ?
java// Dans Character.collideLeft() (et les 3 autres)
if (!elem.isEnable()) return false;  // ⬅️ Sécurité
```

Si `isEnable()` retourne `false`, la méthode retourne immédiatement `false` → pas de collision détectée.

**Schéma visuel** :
```
Avant ramassage              Après ramassage
┌───────┐  💰 Coin           ┌───────┐
│Joueur │                    │Joueur │  (le Coin a disparu !)
└───────┘                    └───────┘
enable=true                  enable=false
visible=true                 visible=false

Étape 2 : Ajout des points
javapoints += i.getValue();
Décomposition
Opérateur += : Raccourci pour points = points + i.getValue()
Exemple avec un Coin :
javaCoin piece = new Coin(200, 200);
// piece.getValue() retourne 1

points = 5;             // État initial
points += piece.getValue();  // points = 5 + 1
// points = 6 maintenant
Exemple avec un Ruby :
javaRuby rubis = new Ruby(300, 300);
// rubis.getValue() retourne 3

points = 6;             // État initial
points += rubis.getValue();  // points = 6 + 3
// points = 9 maintenant
Rappel : Valeurs des items
java// Dans Coin.java
public Coin(double x, double y) {
    super(x, y, 30, 30, 1);  // ⬅️ value = 1
}

// Dans Ruby.java
public Ruby(double x, double y) {
    super(x, y, 30, 30, 3);  // ⬅️ value = 3
}
```

---

### Flux complet de ramassage

#### Situation

Le joueur se déplace vers la droite et touche une pièce.
```
┌───────┐      💰 Coin
│Joueur │  →
└───────┘
1. Détection de collision (dans Main.java)
javajoueur.move(3, 0, 90, gos);  // dx=3, dy=0, rotation=90°
2. Mouvement (dans Character.move())
javasetX(getX() + 3);  // Le joueur avance de 3 pixels

// Boucle de collision
for (GameObject go : gos) {
    if (go != this && go.isEnable()) {
        if (collideLeft(go)) {
            setX(go.getXRight() + demiW);  // Repositionnement
            onCollideWith(go);              // ⬅️ Appelle Joueur.onCollideWith()
        }
        // ... autres côtés ...
    }
}
3. Comportement spécifique (dans Joueur.onCollideWith())
java@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {    // ⬅️ Test du type
        drop((Item) go);         // ⬅️ Ramasse l'item
    }
}
4. Ramassage (dans Joueur.drop())
javapublic void drop(Item i) {
    i.disable();            // La pièce disparaît
    points += i.getValue(); // +1 point
}
5. Mise à jour du HUD (dans Main.java AnimationTimer)
javahudPoints.setText("Points : " + joueur.getPoints());  // "Points : 6"
```

**Résultat final** :
```
┌───────┐
│Joueur │  (la pièce a disparu, score +1 !)
└───────┘

Exemple d'exécution détaillé
javaJoueur joueur = new Joueur(100, 100);
Coin piece1 = new Coin(200, 200);
Ruby rubis1 = new Ruby(300, 300);
Coin piece2 = new Coin(400, 400);

// État initial
System.out.println(joueur.getPoints());  // 0
System.out.println(piece1Continuer21:41.isEnable());   // true
System.out.println(rubis1.isEnable());   // true
// Ramasse la pièce 1
joueur.drop(piece1);
System.out.println(joueur.getPoints());  // 1
System.out.println(piece1.isEnable());   // false ⚠️
// Ramasse le rubis
joueur.drop(rubis1);
System.out.println(joueur.getPoints());  // 4 (1 + 3)
System.out.println(rubis1.isEnable());   // false ⚠️
// Ramasse la pièce 2
joueur.drop(piece2);
System.out.println(joueur.getPoints());  // 5 (4 + 1)
System.out.println(piece2.isEnable());   // false ⚠️
// Si le joueur repasse sur piece1, rien ne se passe
// car piece1.isEnable() = false → pas de collision détectée

---

## 💥 La Méthode `reciveDamages(int x)`
```java
public void reciveDamages(int x) {
    // Retrait des points de vie (minimum 0)
    live = Math.max(0, live - x);

    // Effet de recul : 10 pixels dans la direction opposée
    double r = getRotation();
    
    if (r == 0) {
        // Regarde Nord (haut) → recule vers le bas
        setY(getY() + 10);
    } 
    else if (r == 180) {
        // Regarde Sud (bas) → recule vers le haut
        setY(getY() - 10);
    } 
    else if (r == 90) {
        // Regarde Est (droite) → recule vers la gauche
        setX(getX() - 10);
    } 
    else if (r == 270) {
        // Regarde Ouest (gauche) → recule vers la droite
        setX(getX() + 10);
    }
}
```

### Rôle

Fait subir des dégâts au joueur avec **2 effets** :
1. Retrait de points de vie (avec protection contre les valeurs négatives)
2. Recul visuel dans la direction opposée au regard

---

### Étape 1 : Retrait des points de vie
```java
live = Math.max(0, live - x);
```

#### Décryptage de `Math.max(a, b)`

**Fonction** : Retourne le **plus grand** des deux nombres.

**Signature** :
```java
public static int max(int a, int b)
```

**Exemples** :
```java
Math.max(5, 10)   // Retourne 10
Math.max(-3, 2)   // Retourne 2
Math.max(0, -5)   // Retourne 0
Math.max(7, 7)    // Retourne 7
```

#### Pourquoi `Math.max(0, live - x)` ?

**Protection contre les valeurs négatives** !

Sans cette protection :
```java
// ❌ Sans Math.max()
live = 3;
live = live - 5;  // live = -2 ⚠️ Vie négative !
```

Avec la protection :
```java
// ✅ Avec Math.max()
live = 3;
live = Math.max(0, 3 - 5);  // Math.max(0, -2) = 0 ✅
```

#### Exemples de calcul

| État initial | Dégâts (`x`) | Calcul | Résultat |
|--------------|--------------|--------|----------|
| `live = 100` | `2` | `Math.max(0, 100 - 2)` | `98` |
| `live = 98`  | `2` | `Math.max(0, 98 - 2)` | `96` |
| `live = 10`  | `5` | `Math.max(0, 10 - 5)` | `5` |
| `live = 3`   | `10` | `Math.max(0, 3 - 10)` | `0` ⚠️ (pas -7 !) |
| `live = 0`   | `2` | `Math.max(0, 0 - 2)` | `0` (déjà mort) |

**Game Over** : Quand `live` atteint 0, le jeu affiche "GAME OVER" (vérifié dans `Main.java`).

---

### Étape 2 : Effet de recul

Le joueur **recule de 10 pixels** dans la **direction opposée** à celle qu'il regarde.

#### Logique du recul

| Rotation | Direction du regard | Direction du recul | Code |
|----------|--------------------|--------------------|------|
| **0°**   | Nord (↑)           | Sud (↓)            | `setY(getY() + 10)` |
| **180°** | Sud (↓)            | Nord (↑)           | `setY(getY() - 10)` |
| **90°**  | Est (→)            | Ouest (←)          | `setX(getX() - 10)` |
| **270°** | Ouest (←)          | Est (→)            | `setX(getX() + 10)` |

#### Pourquoi ces calculs ?

**Système de coordonnées JavaFX** :
(0,0) ┌─────────→ X
│
│
↓
Y

- **X augmente** vers la droite (`setX(getX() + 10)`)
- **X diminue** vers la gauche (`setX(getX() - 10)`)
- **Y augmente** vers le bas (`setY(getY() + 10)`)
- **Y diminue** vers le haut (`setY(getY() - 10)`)

#### Cas 1 : Rotation 0° (Nord)
```java
if (r == 0) {
    // Regarde Nord (haut) → recule vers le bas
    setY(getY() + 10);
}
```

**Schéma** :
Avant dégât              Après dégât
↑                        ↑
┌───┐                    ┌───┐
│ J │                    │   │
└───┘                    │ J │ ← Recule de 10px vers le bas
Y=100                    └───┘
Y=110

#### Cas 2 : Rotation 180° (Sud)
```java
else if (r == 180) {
    // Regarde Sud (bas) → recule vers le haut
    setY(getY() - 10);
}
```

**Schéma** :
Avant dégât              Après dégât
┌───┐                    ┌───┐
│ J │                    │ J │ ← Recule de 10px vers le haut
└───┘                    │   │
  ↓                      └───┘
Y=100                      ↓
Y=90

#### Cas 3 : Rotation 90° (Est)
```java
else if (r == 90) {
    // Regarde Est (droite) → recule vers la gauche
    setX(getX() - 10);
}
```

**Schéma** :
Avant dégât              Après dégât
┌───┐ →                  ┌───┐ →
│ J │                    │ J │  Recule de 10px vers la gauche
└───┘                    └───┘
X=100                    X=90

#### Cas 4 : Rotation 270° (Ouest)
```java
else if (r == 270) {
    // Regarde Ouest (gauche) → recule vers la droite
    setX(getX() + 10);
}
```

**Schéma** :
                    Avant dégât              Après dégât
                    ┌───┐                    ┌───┐
                ←   │ J │                ←   │ J │  Recule de 10px vers la droite
                    └───┘                    └───┘
                    X=100                    X=110

---

### Pourquoi cet effet de recul ?

C'est un **feedback visuel** crucial pour le joueur :

| Avantage | Explication |
|----------|-------------|
| **Indication claire** | Le joueur **voit** qu'il a subi des dégâts |
| **Sensation d'impact** | Crée une sensation de "coup reçu" |
| **Éloignement** | Éloigne temporairement le joueur du monstre |
| **Stratégie** | Permet au joueur de réagir et s'échapper |

**Sans recul** : Le joueur ne verrait que sa barre de vie diminuer → moins immersif.

**Avec recul** : Le joueur **sent** physiquement le coup → plus engageant.

---

### Pourquoi 10 pixels exactement ?

C'est une **valeur arbitraire** choisie pour l'équilibre du jeu :

| Valeur | Effet |
|--------|-------|
| **5 pixels** | Recul subtil, peu visible |
| **10 pixels** | ✅ Équilibré : visible mais pas excessif |
| **20 pixels** | Recul dramatique, peut téléporter le joueur loin |
| **50 pixels** | Recul énorme, désorientant |

Vous pouvez **modifier** cette valeur selon vos préférences :
```java
setY(getY() + 15);  // Recul plus important
setY(getY() + 5);   // Recul plus léger
```

---

### Flux complet de réception de dégâts

#### Situation

Le joueur (100 PV) regarde vers le Nord et touche un monstre.
↑
┌───┐
│ J │  PV: 100
└───┘
👾 Monster

#### 1. Collision détectée (dans `Monster.onCollideWith()`)
```java
@Override
public void onCollideWith(GameObject go) {
    changeDirection();  // Le monstre rebondit
    
    if (go instanceof Joueur) {
        ((Joueur) go).reciveDamages(2);  // ⬅️ Inflige 2 dégâts
    }
}
```

#### 2. Application des dégâts (dans `Joueur.reciveDamages()`)
```java
live = Math.max(0, 100 - 2);  // live = 98
```

#### 3. Calcul du recul
```java
double r = getRotation();  // r = 0 (Nord)

if (r == 0) {
    setY(getY() + 10);  // Y passe de 100 à 110
}
```

#### 4. Mise à jour du HUD (dans `Main.java` AnimationTimer)
```java
hudVie.setText("Vie : " + joueur.getLive());  // "Vie : 98"
```

#### 5. Vérification Game Over (dans `Main.java` AnimationTimer)
```java
if (joueur.getLive() <= 0) {
    gameOverBanner.setVisible(true);
    gameOverText.setVisible(true);
    stop();  // Arrête l'AnimationTimer
}
```

**Résultat visuel** :
Avant collision          Après collision
↑                        ↑
┌───┐                    ┌───┐
│ J │  PV: 100           │   │
└───┘                    │ J │  PV: 98
Y=100                    └───┘
Y=110
👾 Monster              👾 Monster (a rebondi)

---

### Exemple d'exécution détaillé
```java
Joueur joueur = new Joueur(100, 100);
joueur.getToken().setRotate(0);  // Regarde vers le Nord

System.out.println(joueur.getLive());  // 100
System.out.println(joueur.getY());     // 100

// Première attaque
joueur.reciveDamages(2);
System.out.println(joueur.getLive());  // 98
System.out.println(joueur.getY());     // 110 (recul de 10px vers le bas)

// Deuxième attaque
joueur.reciveDamages(2);
System.out.println(joueur.getLive());  // 96
System.out.println(joueur.getY());     // 120 (recul de 10px vers le bas)

// Attaque massive
joueur.reciveDamages(150);
System.out.println(joueur.getLive());  // 0 (pas -54 !)
System.out.println(joueur.getY());     // 130 (recul de 10px vers le bas)

// Le joueur est mort, mais pas de vie négative ✅
```

---

## 🎯 La Méthode `onCollideWith(GameObject go)`
```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);
    }
    // Pas besoin de repositionner : Character.move() s'en est déjà occupé !
}
```

### Rôle

C'est l'**implémentation concrète** de la méthode abstraite `onCollideWith()` définie dans `Character`.

Elle définit ce que fait **spécifiquement le joueur** quand il entre en collision avec un objet.

---

### Annotation `@Override`
```java
@Override
public void onCollideWith(GameObject go) {
    // ...
}
```

**Qu'est-ce que `@Override` ?**

C'est une **annotation** qui indique qu'on **redéfinit** (surcharge) une méthode de la classe parente.

#### Avantages de `@Override`

| Avantage | Explication |
|----------|-------------|
| **Vérification du compilateur** | Erreur si la méthode n'existe pas dans la classe parente |
| **Protection contre les fautes** | `onColideWith()` (faute) → erreur de compilation |
| **Clarté du code** | On voit immédiatement qu'il y a héritage |
| **Documentation** | Indique l'intention du développeur |

**Exemple d'erreur détectée** :
```java
@Override
public void onColideWith(GameObject go) {  // ❌ Faute : "Colide" au lieu de "Collide"
    // ...
}
```

**Message du compilateur** :
Error: method does not override or implement a method from a supertype

Sans `@Override`, cette faute passerait inaperçue et créerait un bug silencieux !

---

### Logique de collision

#### Cas 1 : Collision avec un Item
```java
if (go instanceof Item) {
    drop((Item) go);
}
```

**Opérateur `instanceof`** : Teste si un objet est d'un type donné (ou d'une classe fille).

**Exemples** :
```java
Coin piece = new Coin(100, 100);
Ruby rubis = new Ruby(200, 200);
Mur mur = new Mur(300, 300, 40, 100);
Monster monstre = new Monster(400, 400);

piece instanceof Item      // true ✅ (Coin hérite de Item)
rubis instanceof Item      // true ✅ (Ruby hérite de Item)
mur instanceof Item        // false ❌
monstre instanceof Item    // false ❌

piece instanceof Coin      // true ✅
piece instanceof Ruby      // false ❌
piece instanceof GameObject // true ✅ (remonte la hiérarchie)
```

**Hiérarchie de classes** :
GameObject
↓
Item (abstraite)
↓
├── Coin
└── Ruby

**Cast explicite** :
```java
drop((Item) go);
//    ^^^^^^
//    Cast nécessaire car go est de type GameObject
```

Sans le cast :
```java
drop(go);  // ❌ Erreur de compilation : go est GameObject, pas Item !
```

Avec le cast :
```java
drop((Item) go);  // ✅ On "convertit" go en Item
```

**Sécurité** : Le `instanceof` garantit que le cast est **toujours valide**.

---

#### Cas 2 : Collision avec autre chose (mur, monstre)
```java
// Pas besoin de repositionner : Character.move() s'en est déjà occupé !
```

**Important** : Le joueur **ne fait rien de spécial** car :

1. **Repositionnement déjà effectué** : `Character.move()` a placé le joueur au bord de l'objet
2. **Dégâts gérés ailleurs** : Les dégâts des monstres sont gérés dans `Monster.onCollideWith()`

**Pourquoi ne pas repositionner ici ?**
```java
// ❌ DOUBLON - Ne pas faire ça !
@Override
public void onCollideWith(GameObject go) {
    repositionAbout(go);  // Déjà fait dans Character.move() !
    
    if (go instanceof Item) {
        drop((Item) go);
    }
}
```

Cela créerait un **double repositionnement** :
1. Une fois dans `Character.move()`
2. Une deuxième fois ici

→ Le joueur serait repoussé **deux fois plus loin** que prévu !

---

### Flux complet de collision

#### Situation 1 : Collision avec une pièce

**Joueur** se déplace vers la droite et touche une **Coin**.
┌───┐      💰 Coin
│ J │  →
└───┘

#### 1. Mouvement (dans `Main.java`)
```java
joueur.move(3, 0, 90, gos);  // dx=3, dy=0, rotation=90°
```

#### 2. Détection (dans `Character.move()`)
```java
for (GameObject go : gos) {
    if (go != this && go.isEnable()) {
        if (collideRight(go)) {           // ⬅️ Collision détectée
            setX(go.getXLeft() - demiW);  // Repositionnement
            onCollideWith(go);             // ⬅️ Appelle Joueur.onCollideWith()
        }
    }
}
```

#### 3. Comportement (dans `Joueur.onCollideWith()`)
```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {        // ⬅️ go est un Coin → true
        drop((Item) go);             // ⬅️ Ramasse la pièce
    }
}
```

#### 4. Ramassage (dans `Joueur.drop()`)
```java
public void drop(Item i) {
    i.disable();            // La pièce disparaît
    points += i.getValue(); // +1 point
}
```

**Résultat** :
- ✅ Pièce disparue
- ✅ Score +1
- ✅ Joueur repositionné au bord de la pièce (mais comme elle disparaît, on ne le voit pas)

---

#### Situation 2 : Collision avec un mur

**Joueur** se déplace vers la droite et touche un **Mur**.
┌───┐      ┃
│ J │  →   ┃ Mur
└───┘      ┃

#### 1. Mouvement (dans `Main.java`)
```java
joueur.move(3, 0, 90, gos);  // dx=3, dy=0, rotation=90°
```

#### 2. Détection (dans `Character.move()`)
```java
for (GameObject go : gos) {
    if (go != this && go.isEnable()) {
        if (collideRight(go)) {           // ⬅️ Collision détectée
            setX(go.getXLeft() - demiW);  // Repositionnement au bord du mur
            onCollideWith(go);             // ⬅️ Appelle Joueur.onCollideWith()
        }
    }
}
```

#### 3. Comportement (dans `Joueur.onCollideWith()`)
```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {        // ⬅️ go est un Mur → false
        drop((Item) go);             // ⬅️ Ne s'exécute PAS
    }
    // Rien d'autre à faire
}
```

**Résultat** :
- ✅ Joueur repositionné au bord du mur (déjà fait dans `Character.move()`)
- ✅ Le joueur ne traverse pas le mur
- ❌ Pas de ramassage (ce n'est pas un Item)

---

#### Situation 3 : Collision avec un monstre

**Joueur** se déplace vers la droite et touche un **Monster**.
┌───┐      👾 Monster
│ J │  →
└───┘

#### 1. Mouvement du joueur (dans `Main.java`)
```java
joueur.move(3, 0, 90, gos);  // dx=3, dy=0, rotation=90°
```

#### 2. Détection (dans `Character.move()`)
```java
// Dans le joueur
for (GameObject go : gos) {
    if (go != this && go.isEnable()) {
        if (collideRight(go)) {
            setX(go.getXLeft() - demiW);
            onCollideWith(go);  // ⬅️ Appelle Joueur.onCollideWith()
        }
    }
}
```

#### 3. Comportement du joueur (dans `Joueur.onCollideWith()`)
```java
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {  // ⬅️ go est un Monster → false
        drop((Item) go);
    }
    // Rien d'autre
}
```

#### 4. Mouvement du monstre (dans `Main.java` AnimationTimer)
```java
for (Monster m : monsters) {
    m.resolveMove(gos);  // ⬅️ Le monstre se déplace aussi
}
```

#### 5. Détection du monstre (dans `Character.move()`)
```java
// Dans le monstre
for (GameObject go : gos) {
    if (go != this && go.isEnable()) {
        if (collideLeft(go)) {
            setX(go.getXRight() + demiW);
            onCollideWith(go);  // ⬅️ Appelle Monster.onCollideWith()
        }
    }
}
```

#### 6. Comportement du monstre (dans `Monster.onCollideWith()`)
```java
@Override
public void onCollideWith(GameObject go) {
    changeDirection();  // Rebondit
    
    if (go instanceof Joueur) {        // ⬅️ go est le Joueur → true
        ((Joueur) go).reciveDamages(2); // ⬅️ Inflige 2 dégâts
    }
}
```

**Résultat** :
- ✅ Joueur repositionné au bord du monstre
- ✅ Monstre repositionné au bord du joueur
- ✅ Monstre rebondit (change de direction)
- ✅ Joueur perd 2 PV et recule

**⚠️ Point important** : C'est le **monstre** qui inflige les dégâts, pas le joueur !

---

## 🧩 Principes POO illustrés

### 1. **Héritage**
# 🧩 Principes POO illustrés

## 1. Héritage

Joueur **hérite** de Character, qui hérite de GameObject.
```
GameObject (abstraite)
│   ├─ position (x, y)
│   ├─ dimensions (width, height)
│   ├─ token (visuel)
│   └─ enable (actif/désactivé)
│
↓ Héritage
│
Character (abstraite)
│   ├─ vitesse
│   ├─ move()
│   ├─ collisions rotation-aware
│   └─ onCollideWith() [abstrait]
│
↓ Héritage
│
Joueur (concrète) ← AJOUTE
    ├─ live (points de vie)
    ├─ points (score)
    ├─ drop() (ramassage)
    ├─ reciveDamages() (dégâts)
    └─ onCollideWith() [implémentation]
```

**Ce que Joueur hérite :**

| Classe | Attributs/Méthodes hérités |
|--------|---------------------------|
| **GameObject** | `width`, `height`, `token`, `enable`, `getX()`, `getY()`, `setX()`, `setY()`, `getXLeft()`, etc. |
| **Character** | `vitesse`, `move()`, `collideLeft()`, `collideRight()`, `collideTop()`, `collideBottom()` |

**Ce que Joueur ajoute :**

| Type | Nom | Rôle |
|------|-----|------|
| **Attribut** | `live` | Points de vie |
| **Attribut** | `points` | Score |
| **Méthode** | `drop()` | Ramassage d'items |
| **Méthode** | `reciveDamages()` | Réception de dégâts |
| **Méthode** | `createToken()` | Dessin du joueur |
| **Méthode** | `onCollideWith()` | Comportement en collision |

## 2. Polymorphisme
```java
Character perso = new Joueur(100, 100);
perso.onCollideWith(item);  // Appelle la version JOUEUR, pas Character !
```

**Résolution dynamique** : Même si la variable est de type `Character`, c'est la méthode de `Joueur` qui est exécutée.
```java
List<Character> personnages = new ArrayList<>();
personnages.add(new Joueur(100, 100));
personnages.add(new Monster(200, 200));

for (Character c : personnages) {
    c.move(3, 0, 90, gos);  // Même appel pour tous...
    // Mais onCollideWith() aura un comportement différent !
}
```

## 3. Abstraction

| Classe | Statut | Peut-on faire `new` ? | Pourquoi ? |
|--------|--------|----------------------|-----------|
| **GameObject** | Abstraite | ❌ Non | Concept trop général |
| **Character** | Abstraite | ❌ Non | Concept trop général |
| **Joueur** | Concrète | ✅ Oui | Implémente tout |

**Méthode abstraite dans Character :**
```java
public abstract void onCollideWith(GameObject go);
```

Joueur **doit** l'implémenter :
```java
@Override
public void onCollideWith(GameObject go) {
    // Implémentation spécifique au joueur
}
```

## 4. Encapsulation
```java
private int live = 100;
private int points = 0;
```

**Protection :**
```java
// ❌ IMPOSSIBLE depuis Main.java
joueur.live = -50;      // Erreur de compilation
joueur.points = 999999; // Erreur de compilation

// ✅ CORRECT : accès contrôlé
int vie = joueur.getLive();           // Lecture
joueur.reciveDamages(10);             // Modification contrôlée
int score = joueur.getPoints();       // Lecture
joueur.drop(item);                    // Modification contrôlée
```

**Avantages :**

| Avantage | Explication |
|----------|-------------|
| **Validation** | On peut vérifier que `live >= 0` dans `reciveDamages()` |
| **Cohérence** | Impossible de mettre `live = -50` |
| **Maintenance** | On peut changer l'implémentation sans casser le code externe |
| **Sécurité** | Le code externe ne peut pas corrompre les données |

## 5. Opérateur `instanceof`
```java
if (go instanceof Item) {
    drop((Item) go);
}
```

**Test du type réel :** Permet de vérifier le type d'un objet à l'exécution.

| Objet | `go instanceof Item` | `go instanceof Mur` | `go instanceof Monster` |
|-------|---------------------|-------------------|------------------------|
| `Coin` | ✅ `true` | ❌ `false` | ❌ `false` |
| `Ruby` | ✅ `true` | ❌ `false` | ❌ `false` |
| `Mur` | ❌ `false` | ✅ `true` | ❌ `false` |
| `Monster` | ❌ `false` | ❌ `false` | ✅ `true` |

**Cast sécurisé :**
```java
if (go instanceof Item) {
    drop((Item) go);  // Cast sûr car on a vérifié avant
}
```
Joueur **hérite** de Character, qui hérite de GameObject.

# 🧩 Principes POO illustrés

## 1. Héritage

Joueur **hérite** de Character, qui hérite de GameObject.
```
GameObject (abstraite)
│   ├─ position (x, y)
│   ├─ dimensions (width, height)
│   ├─ token (visuel)
│   └─ enable (actif/désactivé)
│
↓ Héritage
│
Character (abstraite)
│   ├─ vitesse
│   ├─ move()
│   ├─ collisions rotation-aware
│   └─ onCollideWith() [abstrait]
│
↓ Héritage
│
Joueur (concrète) ← AJOUTE
    ├─ live (points de vie)
    ├─ points (score)
    ├─ drop() (ramassage)
    ├─ reciveDamages() (dégâts)
    └─ onCollideWith() [implémentation]
```

**Ce que Joueur hérite :**

| Classe | Attributs/Méthodes hérités |
|--------|---------------------------|
| **GameObject** | `width`, `height`, `token`, `enable`, `getX()`, `getY()`, `setX()`, `setY()`, `getXLeft()`, etc. |
| **Character** | `vitesse`, `move()`, `collideLeft()`, `collideRight()`, `collideTop()`, `collideBottom()` |

**Ce que Joueur ajoute :**

| Type | Nom | Rôle |
|------|-----|------|
| **Attribut** | `live` | Points de vie |
| **Attribut** | `points` | Score |
| **Méthode** | `drop()` | Ramassage d'items |
| **Méthode** | `reciveDamages()` | Réception de dégâts |
| **Méthode** | `createToken()` | Dessin du joueur |
| **Méthode** | `onCollideWith()` | Comportement en collision |

## 2. Polymorphisme
```java
Character perso = new Joueur(100, 100);
perso.onCollideWith(item);  // Appelle la version JOUEUR, pas Character !
```

**Résolution dynamique** : Même si la variable est de type `Character`, c'est la méthode de `Joueur` qui est exécutée.
```java
List<Character> personnages = new ArrayList<>();
personnages.add(new Joueur(100, 100));
personnages.add(new Monster(200, 200));

for (Character c : personnages) {
    c.move(3, 0, 90, gos);  // Même appel pour tous...
    // Mais onCollideWith() aura un comportement différent !
}
```

## 3. Abstraction

| Classe | Statut | Peut-on faire `new` ? | Pourquoi ? |
|--------|--------|----------------------|-----------|
| **GameObject** | Abstraite | ❌ Non | Concept trop général |
| **Character** | Abstraite | ❌ Non | Concept trop général |
| **Joueur** | Concrète | ✅ Oui | Implémente tout |

**Méthode abstraite dans Character :**
```java
public abstract void onCollideWith(GameObject go);
```

Joueur **doit** l'implémenter :
```java
@Override
public void onCollideWith(GameObject go) {
    // Implémentation spécifique au joueur
}
```

## 4. Encapsulation
```java
private int live = 100;
private int points = 0;
```

**Protection :**
```java
// ❌ IMPOSSIBLE depuis Main.java
joueur.live = -50;      // Erreur de compilation
joueur.points = 999999; // Erreur de compilation

// ✅ CORRECT : accès contrôlé
int vie = joueur.getLive();           // Lecture
joueur.reciveDamages(10);             // Modification contrôlée
int score = joueur.getPoints();       // Lecture
joueur.drop(item);                    // Modification contrôlée
```

**Avantages :**

| Avantage | Explication |
|----------|-------------|
| **Validation** | On peut vérifier que `live >= 0` dans `reciveDamages()` |
| **Cohérence** | Impossible de mettre `live = -50` |
| **Maintenance** | On peut changer l'implémentation sans casser le code externe |
| **Sécurité** | Le code externe ne peut pas corrompre les données |

## 5. Opérateur `instanceof`
```java
if (go instanceof Item) {
    drop((Item) go);
}
```

**Test du type réel :** Permet de vérifier le type d'un objet à l'exécution.

| Objet | `go instanceof Item` | `go instanceof Mur` | `go instanceof Monster` |
|-------|---------------------|-------------------|------------------------|
| `Coin` | ✅ `true` | ❌ `false` | ❌ `false` |
| `Ruby` | ✅ `true` | ❌ `false` | ❌ `false` |
| `Mur` | ❌ `false` | ✅ `true` | ❌ `false` |
| `Monster` | ❌ `false` | ❌ `false` | ✅ `true` |

**Cast sécurisé :**
```java
if (go instanceof Item) {
    drop((Item) go);  // Cast sûr car on a vérifié avant
}
```

**Ce que Joueur hérite** :

| Classe | Attributs/Méthodes hérités |
|--------|---------------------------|
| **GameObject** | `width`, `height`, `token`, `enable`, `getX()`, `getY()`, `setX()`, `setY()`, `getXLeft()`, etc. |
| **Character** | `vitesse`, `move()`, `collideLeft()`, `collideRight()`, `collideTop()`, `collideBottom()` |

**Ce que Joueur ajoute** :

| Type | Nom | Rôle |
|------|-----|------|
| **Attribut** | `live` | Points de vie |
| **Attribut** | `points` | Score |
| **Méthode** | `drop()` | Ramassage d'items |
| **Méthode** | `reciveDamages()` | Réception de dégâts |
| **Méthode** | `createToken()` | Dessin du joueur |
| **Méthode** | `onCollideWith()` | Comportement en collision |

---

### 2. **Abstraction**

#### Classes abstraites

| Classe | Statut | Peut-on faire `new` ? | Pourquoi ? |
|--------|--------|----------------------|-----------|
| **GameObject** | Abstraite | ❌ Non | Concept trop général |
| **Character** | Abstraite | ❌ Non | Concept trop général |
| **Joueur** | Concrète | ✅ Oui | Implémente tout |

**Méthode abstraite dans Character** :
```java
public abstract void onCollideWith(GameObject go);
```

Joueur **doit** l'implémenter :
```java
@Override
public void onCollideWith(GameObject go) {
    // Implémentation spécifique au joueur
}
```

Sans cette implémentation, le code ne compile pas :
Error: Joueur is not abstract and does not override
abstract method onCollideWith(GameObject) in Character

---

### 3. **Polymorphisme**
```java
Character perso = new Joueur(100, 100);
perso.onCollideWith(item);  // ⬅️ Appelle la version JOUEUR, pas Character !
```

**Résolution dynamique** : Même si la variable est de type `Character`, c'est la méthode de `Joueur` qui est exécutée (déterminé à l'exécution, pas à la compilation).

**Exemple concret** :
```java
List<Character> personnages = new ArrayList<>();
personnages.add(new Joueur(100, 100));
personnages.add(new Monster(200, 200));

for (Character c : personnages) {
    c.move(3, 0, 90, gos);  // Même appel pour tous...
    // Mais onCollideWith() aura un comportement différent !
}
```

---

### 4. **Encapsulation**

Les attributs `live` et `points` sont **private** :
```java
private int live = 100;
private int points = 0;
```

**Protection** :
```java
// ❌ IMPOSSIBLE depuis Main.java
joueur.live = -50;      // Erreur de compilation
joueur.points = 999999; // Erreur de compilation

// ✅ CORRECT : accès contrôlé
int vie = joueur.getLive();           // Lecture
joueur.reciveDamages(10);             // Modification contrôlée
int score = joueur.getPoints();       // Lecture
joueur.drop(item);                    // Modification contrôlée
```

**Avantages** :

| Avantage | Explication |
|----------|-------------|
| **Validation** | On peut vérifier que `live >= 0` dans `reciveDamages()` |
| **Cohérence** | Impossible de mettre `live = -50` |
| **Maintenance** | On peut changer l'implémentation sans casser le code externe |
| **Sécurité** | Le code externe ne peut pas corrompre les données |

---

### 5. **Opérateur `instanceof`**
```java
if (go instanceof Item) {
    drop((Item) go);
}
```

**Test du type réel** : Permet de vérifier le type d'un objet à l'exécution.

**Cas d'usage** :

| Objet | `go instanceof Item` | `go instanceof Mur` | `go instanceof Monster` |
|-------|---------------------|-------------------|------------------------|
| `Coin` | ✅ `true` | ❌ `false` | ❌ `false` |
| `Ruby` | ✅ `true` | ❌ `false` | ❌ `false` |
| `Mur` | ❌ `false` | ✅ `true` | ❌ `false` |
| `Monster` | ❌ `false` | ❌ `false` | ✅ `true` |

**Cast sécurisé** :
```java
if (go instanceof Item) {
    drop((Item) go);  // ⬅️ Cast sûr car on a vérifié avant
}
```

Sans `instanceof`, on pourrait avoir :
```java
drop((Item) go);  // ⬅️ ClassCastException si go est un Mur ! 💥
```

---

## 🚨 Pièges courants et solutions

### Piège 1 : Oublier `setToken()`
```java
// ❌ FAUX
@Override
public void createToken(double x, double y) {
    Ellipse corp = new Ellipse(...);
    Circle tete = new Circle(...);
    
    Group g = new Group(corp, tete);
    g.setLayoutX(x);
    g.setLayoutY(y);
    
    // Oubli de setToken(g) ! 💥
}
```

**Conséquence** : `token` reste `null` → crash avec `NullPointerException` quand on essaie d'afficher le joueur.

**Message d'erreur** :
Exception in thread "main" java.lang.IllegalStateException:
token est null : createTokenContinuer21:50doit initialiser token

**✅ CORRECT** :
```java
@Override
public void createToken(double x, double y) {
    // ... création des formes ...
    
    Group g = new Group(corp, tete, main, sword);
    g.setLayoutX(x);
    g.setLayoutY(y);
    
    setToken(g);  // ⬅️ OBLIGATOIRE
}
```

---

### Piège 2 : Vie négative
```java
// ❌ FAUX
public void reciveDamages(int x) {
    live = live - x;  // Peut devenir négatif !
}
```

**Exemple** :
```java
live = 3;
reciveDamages(10);
// live = -7 ⚠️ Incohérent !
```

**✅ CORRECT** :
```java
public void reciveDamages(int x) {
    live = Math.max(0, live - x);  // Minimum 0
}
```

**Exemple** :
```java
live = 3;
reciveDamages(10);
// live = 0 ✅ Cohérent !
```

---

### Piège 3 : Mauvaise direction de recul
```java
// ❌ FAUX - Le joueur recule toujours vers le bas
public void reciveDamages(int x) {
    live = Math.max(0, live - x);
    setY(getY() + 10);  // Toujours la même direction ⚠️
}
```

**Conséquence** : Même si le joueur regarde vers l'est, il recule vers le bas → incohérent !

**✅ CORRECT** :
```java
public void reciveDamages(int x) {
    live = Math.max(0, live - x);
    
    double r = getRotation();
    
    if (r == 0) {
        setY(getY() + 10);  // Nord → recule Sud
    } else if (r == 180) {
        setY(getY() - 10);  // Sud → recule Nord
    } else if (r == 90) {
        setX(getX() - 10);  // Est → recule Ouest
    } else if (r == 270) {
        setX(getX() + 10);  // Ouest → recule Est
    }
}
```

---

### Piège 4 : Oublier le cast avec `instanceof`
```java
// ❌ FAUX
if (go instanceof Item) {
    drop(go);  // Erreur de compilation : go est GameObject, pas Item !
}

// ✅ CORRECT
if (go instanceof Item) {
    drop((Item) go);  // Cast explicite vers Item
}
```

**Pourquoi le cast est nécessaire ?**
```java
public void drop(Item i) {  // ⬅️ Attend un Item
    // ...
}

// go est de type GameObject
// → il faut le "convertir" en Item
drop((Item) go);
```

---

### Piège 5 : Double repositionnement
```java
// ❌ FAUX - Repositionner dans move() ET dans onCollideWith()

// Character.move()
if (collideLeft(go)) {
    setX(go.getXRight() + demiW);  // Repositionnement 1
    onCollideWith(go);
}

// Joueur.onCollideWith()
@Override
public void onCollideWith(GameObject go) {
    repositionAbout(go);  // Repositionnement 2 (doublon !) ⚠️
    
    if (go instanceof Item) {
        drop((Item) go);
    }
}
```

**Conséquence** : Le joueur est repoussé **deux fois** plus loin que prévu !

**✅ CORRECT** :
```java
// Joueur.onCollideWith()
@Override
public void onCollideWith(GameObject go) {
    if (go instanceof Item) {
        drop((Item) go);
    }
    // Pas de repositionnement ici : déjà fait dans Character.move()
}
```

---

## 📊 Points clés à retenir

| Concept | Explication |
|---------|-------------|
| **live** | Points de vie (100 par défaut, minimum 0 via `Math.max()`) |
| **points** | Score du joueur (augmente avec les items via `drop()`) |
| **drop()** | Ramasse un item : le désactive et ajoute des points |
| **reciveDamages()** | Retire des points de vie et fait reculer le joueur dans la direction opposée |
| **onCollideWith()** | Ramasse les items, ignore les murs (déjà repositionné dans `Character.move()`) |
| **createToken()** | Crée le visuel du joueur (corps, tête, main, épée) assemblés dans un `Group` |
| **instanceof** | Teste le type réel d'un objet à l'exécution |
| **Math.max()** | Prend le maximum de deux valeurs (protection contre les valeurs négatives) |
| **@Override** | Indique qu'on redéfinit une méthode de la classe parente (vérification du compilateur) |
| **Encapsulation** | Attributs `private` + accès via getters/méthodes contrôlées |

---

## 💬 Questions fréquentes

### ❓ Pourquoi `live` est un `int` et pas un `double` ?

Les points de vie sont des **valeurs discrètes** (1, 2, 3...), pas des valeurs continues (1.5, 2.7...). Un `int` est plus adapté et évite les erreurs d'arrondi.

---

### ❓ Pourquoi le recul est de 10 pixels exactement ?

C'est une **valeur arbitraire** choisie pour l'équilibre du jeu :
- **5 pixels** : Recul subtil, peu visible
- **10 pixels** : ✅ Équilibré : visible mais pas excessif
- **20 pixels** : Recul dramatique, peut téléporter le joueur loin

Vous pouvez la modifier selon vos préférences.

---

### ❓ Peut-on augmenter la vie du joueur ?

Dans le code actuel, non. Mais vous pouvez facilement ajouter une méthode :
```java
public void heal(int x) {
    live = Math.min(100, live + x);  // Maximum 100
}
```

Ou avec une vie maximale variable :
```java
private int liveMax = 100;

public void heal(int x) {
    live = Math.min(liveMax, live + x);
}
```

---

### ❓ Pourquoi `drop()` au lieu de `collect()` ou `pickup()` ?

C'est un choix de nomenclature. "Drop" signifie ici "ramasser et faire tomber de l'inventaire" (désactiver).

Vous pourriez renommer :
```java
public void collect(Item i) {  // Ou pickup(), grab(), take()...
    i.disable();
    points += i.getValue();
}
```

---

### ❓ Que se passe-t-il si le joueur touche un monstre ?

**Réponse** : C'est le **monstre** qui inflige les dégâts, pas le joueur !

Dans `Monster.onCollideWith()` :
```java
if (go instanceof Joueur) {
    ((Joueur) go).reciveDamages(2);
}
```

Le joueur **ne peut pas** attaquer les monstres dans le code actuel (pas de méthode d'attaque implémentée).

---

### ❓ Pourquoi `createToken()` affiche un message dans la console ?
```java
System.out.println("Méthode createToken du joueur appelée");
```

C'est un **message de débogage** pour tracer l'exécution. Il permet de vérifier que :
- ✅ `createToken()` est bien appelée
- ✅ C'est la version du **Joueur** qui est exécutée (polymorphisme)

Vous pouvez le retirer en production :
```java
@Override
public void createToken(double x, double y) {
    // System.out.println("Méthode createToken du joueur appelée");  // Commenté
    
    // ... reste du code ...
}
```

---

### ❓ Pourquoi les dimensions 80×20 et pas 40×40 (carré) ?

C'est un **choix de design** pour donner l'impression d'un personnage vu de haut (corps allongé horizontalement).

Vous pouvez changer :
```java
public Joueur(double x, double y) {
    super(x, y, 40, 40, 3);  // Joueur carré
}
```

Ou même le rendre plus grand :
```java
public Joueur(double x, double y) {
    super(x, y, 100, 30, 3);  // Joueur encore plus allongé
}
```

---

## 🔗 Liens avec les autres classes

### Joueur utilise :

| Classe | Relation | Utilisation |
|--------|----------|-------------|
| **Character** | Héritage | Hérite de `vitesse`, `move()`, `collisions rotation-aware` |
| **GameObject** | Héritage | Hérite de `position`, `dimensions`, `token`, `enable` |
| **Item** | Association | Pour ramasser via `drop()` (Coin, Ruby) |

### Joueur est utilisé par :

| Classe | Relation | Utilisation |
|--------|----------|-------------|
| **Main** | Composition | Création du joueur, gestion du clavier, affichage HUD |
| **Monster** | Association | Pour infliger des dégâts via `reciveDamages()` |

### Prochaines classes à étudier :

1. **Monster** : IA simple, déplacement automatique, attaque du joueur
2. **Item, Coin, Ruby** : Objets ramassables avec valeurs différentes
3. **Mur** : Obstacles statiques qui bloquent le passage

---

## 🎉 Conclusion

La classe **Joueur** est le **cœur interactif** de votre jeu. Elle :

✅ **Centralise** toute la logique du personnage contrôlé par le joueur
✅ **Hérite** intelligemment de Character et GameObject pour réutiliser du code
✅ **Implémente** des comportements spécifiques (ramassage, dégâts)
✅ **Encapsule** les données sensibles (vie, score) avec des accès contrôlés
✅ **Respecte** les principes POO (héritage, polymorphisme, abstraction)

Cette architecture solide vous permet de :
- 🎮 Ajouter facilement de nouvelles mécaniques (inventaire, attaque, compétences spéciales)
- 🔧 Modifier le comportement sans casser le reste du code
- 📚 Comprendre et maintenir le code facilement
- 🚀 Étendre le jeu avec de nouveaux types de personnages

**Prochaine étape** : Étudiez la classe `Monster` pour comprendre comment l'IA simple fonctionne 
et comment les ennemis interagissent avec le joueur !Claude est une IA et peut faire des erreurs.
Veuillez vérifier les réponses.

📘 Explication détaillée de la classe Monster
📑 Table des matières
<details>
<summary><b>🏗️ Structure de la classe</b></summary>

🎯 Vue d'ensemble
🌳 Hiérarchie d'héritage
📦 Les attributs

⏱️ frameCount - Compteur de frames
🎲 rnd - Générateur aléatoire


🏗️ Le constructeur

</details>
<details>
<summary><b>🎨 Création visuelle</b></summary>

🎨 La méthode createToken()

🟢 Le corps (Rectangle)
👁️ Les yeux (Circle)
🐍 La queue (Ellipses)



</details>
<details>
<summary><b>🤖 Intelligence Artificielle</b></summary>

🚶 Déplacement automatique : resolveMove()

Étape 1 : Calcul du mouvement
Étape 2 : Application du mouvement
Étape 3 : Changement périodique


🎲 Direction aléatoire : changeDirection()

</details>
<details>
<summary><b>💥 Mécaniques de combat</b></summary>

💥 Collision : onCollideWith()

Cas 1 : Collision avec obstacle
Cas 2 : Collision avec le joueur



</details>
<details>
<summary><b>🧩 Concepts POO</b></summary>

1️⃣ Héritage
2️⃣ Polymorphisme
3️⃣ IA simple (State Machine)
4️⃣ Encapsulation

</details>
<details>
<summary><b>🚨 Pièges & Solutions</b></summary>

⚠️ Piège 1 : frameCount qui explose
⚠️ Piège 2 : Rotation invalide
⚠️ Piège 3 : Monstre bloqué
⚠️ Piège 4 : Casting du joueur

</details>
<details>
<summary><b>📚 Référence</b></summary>

📊 Points clés à retenir
💬 Questions fréquentes
🔗 Liens avec les autres classes

</details>

🎯 Vue d'ensemble
La classe Monster représente les ennemis mobiles du jeu qui se déplacent de manière autonome (sans contrôle du joueur). C'est une classe concrète qui hérite de Character et implémente une IA simple basée sur :

🎲 Déplacement aléatoire dans 4 directions (Nord, Sud, Est, Ouest)
🔄 Changement de direction périodique (toutes les 150 frames)
💥 Attaque du joueur lors d'une collision (inflige 2 dégâts)
🏀 Rebond automatique sur les obstacles (murs, autres monstres)

Hiérarchie d'héritage
GameObject (abstraite)
↓
Character (abstraite)
↓
Monster (concrète) ← Vous êtes ici !
Pourquoi une classe Monster ?
Les monstres ont des comportements uniques que le joueur n'a pas :

✅ Déplacement automatique (IA)
✅ Changement de direction aléatoire
✅ Attaque du joueur lors de collision
✅ Rebond sur les obstacles


💡 Analogie : GameObject est la "fondation", Character ajoute les "roues et le moteur", et Monster ajoute le "pilote automatique hostile".


📦 Les Attributs
1️⃣ private int frameCount = 0
Rôle : C'est un compteur de frames utilisé pour mesurer le temps écoulé depuis le dernier changement de direction.
javaprivate int frameCount = 0;  // Initialisation à 0
```

#### Qu'est-ce qu'une "frame" ?

Une **frame** (image) est un **cycle de la boucle de jeu** (AnimationTimer dans Main.java).

**Fréquence** : Environ **60 frames par seconde** (60 FPS)

**Calcul du temps** :
```
150 frames = 150 / 60 = 2.5 secondes
```

Le monstre change de direction toutes les **2.5 secondes**.

#### Cycle de vie du compteur
```
Frame 0   : frameCount = 0   (direction initiale)
Frame 1   : frameCount = 1
Frame 2   : frameCount = 2
...
Frame 149 : frameCount = 149
Frame 150 : frameCount = 150 ⚠️ Changement de direction !
frameCount = 0   (reset)
Frame 151 : frameCount = 1
Frame 152 : frameCount = 2
...
Pourquoi private ?
Encapsulation : Le compteur est un détail d'implémentation que personne d'autre n'a besoin de connaître.
java// ❌ IMPOSSIBLE depuis Main.java
monster.frameCount = 0;  // Erreur de compilation !

// ✅ Le compteur est géré automatiquement dans resolveMove()
Exemple d'utilisation
java// Dans resolveMove() - appelé 60 fois par seconde
frameCount++;  // Incrémente à chaque frame

if (frameCount >= 150) {  // Toutes les 2.5 secondes
changeDirection();    // Change de direction
frameCount = 0;       // Reset du compteur
}

2️⃣ private Random rnd = new Random()
Rôle : C'est un générateur de nombres aléatoires utilisé pour choisir une direction au hasard.
javaprivate Random rnd = new Random();
Qu'est-ce que Random ?
Random est une classe Java (java.util.Random) qui permet de générer des nombres pseudo-aléatoires.
Méthode utilisée :
javarnd.nextInt(4)  // Génère un nombre entre 0 et 3 (inclus)
Valeurs possibles : 0, 1, 2, 3
Mapping des valeurs
Valeur aléatoireDirectionRotationSymbole0Nord (haut)0°↑1Est (droite)90°→2Sud (bas)180°↓3Ouest (gauche)270°←
Calcul de la rotation
javaint choix = rnd.nextInt(4);  // 0, 1, 2 ou 3
setRotation(choix * 90);     // 0, 90, 180 ou 270
```

**Exemples** :
```
choix = 0 → rotation = 0 × 90 = 0°   (Nord)
choix = 1 → rotation = 1 × 90 = 90°  (Est)
choix = 2 → rotation = 2 × 90 = 180° (Sud)
choix = 3 → rotation = 3 × 90 = 270° (Ouest)
Pourquoi créer Random une seule fois ?
Bonne pratique : On crée une seule instance de Random et on la réutilise.
java// ✅ CORRECT - Une instance réutilisée
private Random rnd = new Random();

public void changeDirection() {
int choix = rnd.nextInt(4);  // Réutilise la même instance
}

// ❌ MAUVAIS - Nouvelle instance à chaque appel
public void changeDirection() {
Random rnd = new Random();  // ⚠️ Gaspillage de mémoire !
int choix = rnd.nextInt(4);
}
Raisons :

✅ Performance : Évite de créer des objets inutiles
✅ Meilleure aléatoire : L'état interne de Random évolue avec les appels
✅ Économie mémoire : Une seule instance pour tous les appels


🏗️ Le Constructeur
javapublic Monster(double x, double y) {
super(x, y, 30, 30, 3);  // width, height, vitesse
changeDirection();       // Direction initiale
}
```

### Décryptage des paramètres

Le constructeur appelle le constructeur de `Character` avec **5 arguments** :

| Paramètre | Valeur | Signification | Unité |
|-----------|--------|---------------|-------|
| `x` | Variable | Position X initiale (centre du monstre) | pixels |
| `y` | Variable | Position Y initiale (centre du monstre) | pixels |
| `30` | **Fixe** | **Largeur** du monstre | pixels |
| `30` | **Fixe** | **Hauteur** du monstre | pixels |
| `3` | **Fixe** | **Vitesse** de déplacement | pixels/frame |

### Pourquoi 30×30 (carré) ?

Contrairement au joueur (80×20, rectangulaire), le monstre est **carré** :
```
Joueur (80×20)          Monster (30×30)
┌──────────────┐        ┌──────┐
│   Joueur     │        │Monster│
└──────────────┘        │      │
└──────┘
Raison : Un monstre carré est symétrique → pas besoin d'ajuster les dimensions selon la rotation !
Simplification :
java// Pour le monstre (30×30)
demiLargeurCollision() = 30 / 2 = 15  (quelle que soit la rotation)
demiHauteurCollision() = 30 / 2 = 15  (quelle que soit la rotation)
Initialisation de la direction
javachangeDirection();  // Direction initiale aléatoire
```

**Pourquoi appeler `changeDirection()` ici ?**

Sans cet appel, tous les monstres démarreraient avec `rotation = 0` (vers le Nord).

Avec cet appel, **chaque monstre démarre avec une direction aléatoire** :
- Monster 1 → rotation = 90° (Est)
- Monster 2 → rotation = 270° (Ouest)
- Monster 3 → rotation = 0° (Nord)
- Monster 4 → rotation = 180° (Sud)

**Résultat visuel** : Les monstres partent dans **toutes les directions** au démarrage du jeu → plus dynamique !

### Chaîne d'appels du constructeur

Quand on fait `new Monster(200, 400)`, voici ce qui se passe :
```
1. Monster(200, 400)
   ↓
2. super(200, 400, 30, 30, 3)  // Appel de Character
   ↓
3. Character initialise vitesse = 3
   ↓
4. super(200, 400, 30, 30)     // Appel de GameObject
   ↓
5. GameObject stocke width=30, height=30
   ↓
6. createToken(200, 400)        // ⚠️ Version du MONSTRE !
   ↓
7. Le monstre construit son Group (corps, yeux, queue)
   ↓
8. setToken(g)                  // Enregistre le token
   ↓
9. Retour dans Monster(200, 400)
   ↓
10. changeDirection()           // Direction aléatoire (ex: 90°)
    ↓
11. Monster prêt à être affiché et à se déplacer ! ✅

🎨 La Méthode createToken()
java@Override
public void createToken(double x, double y) {
// Corps du monstre
Rectangle corps = new Rectangle(-getWidth() / 2, -getHeight() / 2, getWidth(), getHeight());
corps.setFill(Color.DARKGREEN);
corps.setOpacity(0.5);

    // Yeux
    Circle oeil1 = new Circle(8 - getWidth()/2, 1 - getHeight()/2, 3);
    Circle oeil2 = new Circle(22 - getWidth()/2, 1 - getHeight()/2, 3);

    // Groupe principal
    Group g = new Group(corps, oeil1, oeil2);

    // Queue (3 segments)
    for (int k = 0; k < 3; k++) {
        Ellipse e = new Ellipse(15 - getWidth()/2, k * 10 + 5 - getHeight()/2, 3, 5);
        e.setFill(Color.GREEN);
        g.getChildren().add(e);
    }

    // Position dans la scène
    g.setLayoutX(x);
    g.setLayoutY(y);

    setToken(g);
}
```

### Vue d'ensemble : Composition du monstre

Le monstre est composé de **6 formes géométriques JavaFX** :
```
    👁️ 👁️ Yeux (2 Circle)
    ┌────┐
    │👾  │  ← Corps (Rectangle)
    └────┘
      🐍    ← Queue (3 Ellipses)
      🐍
      🐍

Forme 1 : Le Corps (Rectangle)
javaRectangle corps = new Rectangle(-getWidth() / 2, -getHeight() / 2, getWidth(), getHeight());
corps.setFill(Color.DARKGREEN);
corps.setOpacity(0.5);
```

#### Paramètres du Rectangle

| Paramètre | Valeur | Signification |
|-----------|--------|---------------|
| `x` | `-getWidth() / 2 = -15` | Position X du coin supérieur gauche **relatif au Group** |
| `y` | `-getHeight() / 2 = -15` | Position Y du coin supérieur gauche **relatif au Group** |
| `width` | `getWidth() = 30` | Largeur du rectangle |
| `height` | `getHeight() = 30` | Hauteur du rectangle |

**Calcul des positions** :
```
getWidth() = 30  →  x = -30 / 2 = -15
getHeight() = 30 →  y = -30 / 2 = -15

Le rectangle est centré sur (0, 0) du Group :
Coin supérieur gauche : (-15, -15)
Coin inférieur droit  : (15, 15)
```

**Schéma** :
```
      (-15, -15)         (15, -15)
           ┌────────────────┐
           │                │
           │   Rectangle    │  ← 30px de haut
           │     30×30      │
           │       (0,0)    │
           │        •       │
           └────────────────┘
      (-15, 15)          (15, 15)
Couleur : Color.DARKGREEN (vert foncé)
Opacité : 0.5 (semi-transparent à 50%)
javacorps.setOpacity(0.5);
Pourquoi semi-transparent ?

✨ Effet visuel esthétique
👻 Donne un aspect "fantomatique" au monstre
🎨 Se différencie visuellement du joueur (opaque)

Valeurs d'opacité :

0.0 = Complètement transparent (invisible)
0.5 = Semi-transparent (50%)
1.0 = Complètement opaque (par défaut)


Forme 2 : Les Yeux (Circle)
javaCircle oeil1 = new Circle(8 - getWidth()/2, 1 - getHeight()/2, 3);
Circle oeil2 = new Circle(22 - getWidth()/2, 1 - getHeight()/2, 3);
```

#### Paramètres des Circles

**Oeil gauche** :

| Paramètre | Valeur | Calcul | Signification |
|-----------|--------|--------|---------------|
| `centerX` | `8 - getWidth()/2` | `8 - 15 = -7` | Position X relative |
| `centerY` | `1 - getHeight()/2` | `1 - 15 = -14` | Position Y relative |
| `radius` | `3` | `3` | Rayon de 3 pixels |

**Oeil droit** :

| Paramètre | Valeur | Calcul | Signification |
|-----------|--------|--------|---------------|
| `centerX` | `22 - getWidth()/2` | `22 - 15 = 7` | Position X relative |
| `centerY` | `1 - getHeight()/2` | `1 - 15 = -14` | Position Y relative |
| `radius` | `3` | `3` | Rayon de 3 pixels |

**Schéma de positionnement** :
```
        (-15, -15)              (15, -15)
             ┌──────────────────┐
             │                  │
             │   👁️         👁️   │  ← Y = -14 (près du haut)
             │  (-7,-14)  (7,-14)│
             │                  │
             │       Monster    │
             │        (0,0)     │
             │                  │
             └──────────────────┘
        (-15, 15)               (15, 15)
```

**Espacement entre les yeux** :
```
Distance = 7 - (-7) = 14 pixels
Les yeux sont espacés de 14 pixels, centrés horizontalement dans le monstre.
Couleur : Noir (par défaut, pas de setFill())
Dimensions : Diamètre = 2 × 3 = 6 pixels chacun

Forme 3 : La Queue (Ellipses)
java// Queue (3 segments)
for (int k = 0; k < 3; k++) {
Ellipse e = new Ellipse(15 - getWidth()/2, k * 10 + 5 - getHeight()/2, 3, 5);
e.setFill(Color.GREEN);
g.getChildren().add(e);
}
```

#### Boucle de génération

La queue est créée avec une **boucle for** qui génère **3 segments** (ellipses).

**Itérations** :

| k | Position Y | Calcul | Résultat |
|---|-----------|--------|----------|
| `0` | `0 * 10 + 5 - 15` | `5 - 15 = -10` | Premier segment (près du corps) |
| `1` | `1 * 10 + 5 - 15` | `15 - 15 = 0` | Deuxième segment (milieu) |
| `2` | `2 * 10 + 5 - 15` | `25 - 15 = 10` | Troisième segment (bout de la queue) |

#### Paramètres de chaque Ellipse

| Paramètre | Valeur | Calcul | Signification |
|-----------|--------|--------|---------------|
| `centerX` | `15 - getWidth()/2` | `15 - 15 = 0` | Centrée horizontalement |
| `centerY` | `k * 10 + 5 - getHeight()/2` | Variable | Descend progressivement |
| `radiusX` | `3` | `3` | Rayon horizontal (largeur) |
| `radiusY` | `5` | `5` | Rayon vertical (hauteur) |

**Schéma visuel** :
```
        (-15, -15)              (15, -15)
             ┌──────────────────┐
             │   👁️         👁️   │
             │                  │  ← Corps du monstre
             │       Monster    │
             │        (0,0)     │
             └──────────────────┘
        (-15, 15)  │        (15, 15)
                   │
                   ● ← k=0, Y=-10  (segment 1)
                   │
                   ● ← k=1, Y=0    (segment 2)
                   │
                   ● ← k=2, Y=10   (segment 3)
Couleur : Color.GREEN (vert vif)
Espacement : 10 pixels entre chaque segment
Pourquoi une boucle ?
java// ❌ Sans boucle (répétitif)
Ellipse e1 = new Ellipse(0, -10, 3, 5);
e1.setFill(Color.GREEN);
g.getChildren().add(e1);

Ellipse e2 = new Ellipse(0, 0, 3, 5);
e2.setFill(Color.GREEN);
g.getChildren().add(e2);

Ellipse e3 = new Ellipse(0, 10, 3, 5);
e3.setFill(Color.GREEN);
g.getChildren().add(e3);

// ✅ Avec boucle (concis, extensible)
for (int k = 0; k < 3; k++) {
Ellipse e = new Ellipse(0, k * 10 - 10, 3, 5);
e.setFill(Color.GREEN);
g.getChildren().add(e);
}
Avantages :

✅ Code plus court (3 lignes au lieu de 9)
✅ Facile à modifier (k < 5 pour 5 segments)
✅ Principe DRY (Don't Repeat Yourself)


Assemblage : Le Group
javaGroup g = new Group(corps, oeil1, oeil2);

// Ajout de la queue
for (int k = 0; k < 3; k++) {
Ellipse e = new Ellipse(...);
e.setFill(Color.GREEN);
g.getChildren().add(e);  // Ajout dynamique au Group
}
```

**Ordre d'affichage** (du fond vers le devant) :
```
1. corps  (Rectangle vert foncé semi-transparent)
2. oeil1  (Circle noir)
3. oeil2  (Circle noir)
4. e (k=0) (Ellipse verte - segment 1)
5. e (k=1) (Ellipse verte - segment 2)
6. e (k=2) (Ellipse verte - segment 3)
   Méthode getChildren().add() :
   javag.getChildren().add(e);
   Rôle : Ajoute dynamiquement une forme au Group après sa création initiale.
   Différence :
   java// Ajout lors de la création
   Group g = new Group(forme1, forme2, forme3);

// Ajout après la création
Group g = new Group(forme1, forme2);
g.getChildren().add(forme3);  // Ajout tardif
Les deux méthodes sont équivalentes, mais l'ajout tardif est utile dans les boucles.

Positionnement dans la scène
javag.setLayoutX(x);
g.setLayoutY(y);
Place le Group complet à la position (x, y) dans le monde JavaFX.
Exemple :
javaMonster monstre = new Monster(500, 300);
// createToken(500, 300) est appelé
// g.setLayoutX(500) → Le Group est positionné à X=500
// g.setLayoutY(300) → Le Group est positionné à Y=300

Enregistrement du token
javasetToken(g);
⚠️ CRITIQUE : Cette ligne est OBLIGATOIRE !
Stocke le Group dans l'attribut token hérité de GameObject.
Sans cette ligne → token reste null → crash avec IllegalStateException.

🤖 La Méthode resolveMove()
javapublic void resolveMove(List<GameObject> gos) {
double dx = 0;
double dy = 0;

    // Déplacement selon la rotation
    switch ((int) getRotation()) {
        case 0:   dy = -getVitesse(); break; // nord
        case 90:  dx =  getVitesse(); break; // est
        case 180: dy =  getVitesse(); break; // sud
        case 270: dx = -getVitesse(); break; // ouest
    }

    move(dx, dy, getRotation(), gos);

    // Changement de direction toutes les 150 frames
    frameCount++;
    if (frameCount >= 150) {
        changeDirection();
        frameCount = 0;
    }
}
Rôle
C'est le cerveau du monstre ! Cette méthode est appelée 60 fois par seconde (dans l'AnimationTimer de Main.java) et gère :

🧭 Calcul du mouvement selon la direction actuelle
🚶 Déplacement du monstre
⏱️ Changement périodique de direction (tous les 2.5 secondes)


Étape 1 : Calcul du mouvement selon rotation
javadouble dx = 0;  // Déplacement horizontal
double dy = 0;  // Déplacement vertical

switch ((int) getRotation()) {
case 0:   dy = -getVitesse(); break; // nord
case 90:  dx =  getVitesse(); break; // est
case 180: dy =  getVitesse(); break; // sud
case 270: dx = -getVitesse(); break; // ouest
}
Qu'est-ce que switch ?
C'est une structure de contrôle qui teste une valeur et exécute le code correspondant.
Équivalent avec if-else :
javaif (getRotation() == 0) {
dy = -getVitesse();
} else if (getRotation() == 90) {
dx = getVitesse();
} else if (getRotation() == 180) {
dy = getVitesse();
} else if (getRotation() == 270) {
dx = -getVitesse();
}
Le switch est plus lisible et performant pour ce cas d'usage.
Cast en int
javaswitch ((int) getRotation()) {
```

**Pourquoi** : `getRotation()` retourne un `double` (0.0, 90.0, 180.0, 270.0), mais `switch` fonctionne mieux avec des `int`.

**Conversion** :
```
0.0 → 0
90.0 → 90
180.0 → 180
270.0 → 270
```

#### Mapping des directions

| Rotation | Direction | dx | dy | Explication |
|----------|-----------|----|----|-------------|
| **0°** | Nord (↑) | `0` | `-vitesse` | Y diminue (vers le haut) |
| **90°** | Est (→) | `+vitesse` | `0` | X augmente (vers la droite) |
| **180°** | Sud (↓) | `0` | `+vitesse` | Y augmente (vers le bas) |
| **270°** | Ouest (←) | `-vitesse` | `0` | X diminue (vers la gauche) |

**Avec `vitesse = 3`** :

| Rotation | dx | dy | Mouvement |
|----------|----|----|-----------|
| 0° | 0 | -3 | Monte de 3 pixels |
| 90° | +3 | 0 | Va à droite de 3 pixels |
| 180° | 0 | +3 | Descend de 3 pixels |
| 270° | -3 | 0 | Va à gauche de 3 pixels |

#### Schéma visuel
```
         dy = -3 (Nord)
              ↑
              │
dx = -3 ←─────●─────→ dx = +3 (Est)
(Ouest) │
↓
dy = +3 (Sud)

Étape 2 : Application du mouvement
javamove(dx, dy, getRotation(), gos);
Appel de la méthode move() héritée de Character.
Que fait move() ?

Déplace le monstre de (dx, dy)
Détecte les collisions avec tous les objets (gos)
Repositionne le monstre en cas de collision
Appelle onCollideWith() pour chaque collision