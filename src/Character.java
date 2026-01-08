//ToDo: A compléter, voir énoncé
public abstract class Character extends GameObject{
    public Character(double x, double y, double width, double height) {
        super(x,y,60,90);
    }
    public Character(double x, double y){
        super(x,y,60,90);
    }


    public boolean collideWith(GameObject go){
        return collideBottom(go) || collideLeft(go) || collideRight(go) ||
                collideTop(go);
    }
    public boolean collideLeft(GameObject elem){
        double xGauchePerso = getXLeft();
        boolean result = this.getY() >= elem.getYTop()
                && this.getY() <= elem.getYBottom()
                && xGauchePerso <= elem.getXRight()
                && xGauchePerso >= elem.getXLeft();
        return elem.isEnable() && result;
    }
    public boolean collideRight(GameObject elem){
        boolean result = this.getY() >= elem.getYTop()
                && this.getY() <= elem.getYBottom()
                && getXRight() >= elem.getXLeft()
                && getXRight() <= elem.getXRight();
        return elem.isEnable() && result;
    }
    public boolean collideTop(GameObject elem){
        boolean result = getX() >= elem.getXLeft()
                && getX() <= elem.getXRight()
                && getYTop() <= elem.getYBottom()
                && getYTop() >= elem.getYTop();
        return elem.isEnable() && result;
    }
    public boolean collideBottom(GameObject elem){
        boolean result = getX() >= elem.getXLeft()
                && getX() <= elem.getXRight()
                && getYBottom() >= elem.getYTop()
                && getYBottom() <= elem.getYBottom();
        return elem.isEnable() && result;
    }
}
