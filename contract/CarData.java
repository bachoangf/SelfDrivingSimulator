package contract;

public class CarData {
    public static final int TYPE_YELLOW = 0;
    public static final int TYPE_RED = 1;

    private int type; 
    private int width, length;
    private double x;
    private double y;
    private double speed;
    private double heading;

    public CarData(int type, int width, int length, double x, double y, double heading) {
        this.type = type;
        this.width = width;
        this.length = length;
        this.x = x;
        this.y = y;
        this.speed = 0;
        this.heading = heading;
    }

    public int getType() {
        return type;
    }

    public int getWidth() {
        return width;
    }

    public int getLength() {
        return length;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getHeading() {
        return heading;
    }

    public void setHeading(double heading) {
        if (heading < 0)
            heading += 360;
        else if (heading >= 360)
            heading -= 360;
        this.heading = heading;
    }    
}
