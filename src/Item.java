
public abstract class Item extends GameObject {

    // =========================
    // Attributs (PRIVATE)
    // =========================
    private int value;

    // =========================
    // Constructeur
    // =========================
    public Item(double x, double y, double width, double height, int value) {
        super(x, y, width, height);
        this.value = value;
    }

    // =========================
    // Accesseurs
    // =========================
    public int getValue() {
        return value;
    }

    // =========================
    // Contrat graphique
    // =========================
    @Override
    public abstract void createToken(double x, double y);
}
