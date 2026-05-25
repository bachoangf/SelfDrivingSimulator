package model;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import javax.imageio.ImageIO;

import contract.CarData;
import contract.Model;
import contract.ModelObserver;
import contract.TrafficLightData;

public class GreyGreenBlueModel implements Model {
    private static final String MAP_FILENAME = "./resources/street2.png";
    private static final int[] TRAFFIC_LIGHT_POSITIONS = { 442, 473, 442, 402, 515, 402, 516, 473,
            741, 292, 741, 227, 816, 227, 816, 292 };

    private static final int COLOR_STREET = new Color(0xC0, 0xC0, 0xC0).getRGB(); // grey
    private static final int COLOR_APPROACH_0 = new Color(0xFF, 0, 0).getRGB(); // red
    private static final int COLOR_APPROACH_1 = new Color(0xFF, 0x80, 0).getRGB(); // orange
    private static final int COLOR_APPROACH_2 = new Color(0xFF, 0xFF, 0).getRGB(); // light yellow
    private static final int COLOR_APPROACH_3 = new Color(0, 0xFF, 0).getRGB(); // green
    private static final int COLOR_APPROACH_4 = new Color(0, 0xFF, 0xFF).getRGB(); // light blue
    private static final int COLOR_APPROACH_5 = new Color(0, 0, 0xFF).getRGB(); // blue
    private static final int COLOR_APPROACH_6 = new Color(0xFF, 0, 0xFF).getRGB(); // pink
    private static final int COLOR_APPROACH_7 = new Color(0xFF, 0x80, 0x80).getRGB(); // light pink
    private static final int COLOR_CORNER = new Color(0x80, 0x80, 0x80).getRGB(); // dark grey

    public static final int TYPE_OBSTACLE = 0;
    public static final int TYPE_STREET = 1;
    public static final int TYPE_APPROACH_0 = 2;
    public static final int TYPE_APPROACH_1 = 3;
    public static final int TYPE_APPROACH_2 = 4;
    public static final int TYPE_APPROACH_3 = 5;
    public static final int TYPE_APPROACH_4 = 6;
    public static final int TYPE_APPROACH_5 = 7;
    public static final int TYPE_APPROACH_6 = 8;
    public static final int TYPE_APPROACH_7 = 9;
    public static final int TYPE_CORNER = 10;

    private BufferedImage map = null;
    private int mapWidth;
    private int mapHeight;
    private List<TrafficLightSystem> trafficLightSystems = new ArrayList<>();
    private LinkedList<Car> cars = new LinkedList<>();
    private Lock carsLock = new ReentrantLock();

    private int[][] workingMap;

    private List<ModelObserver> observers = new ArrayList<>();
    private Lock observersLock = new ReentrantLock();

    public GreyGreenBlueModel() {
        try {
            this.map = ImageIO.read(new File(MAP_FILENAME));
            this.mapWidth = this.map.getWidth();
            this.mapHeight = this.map.getHeight();

            this.initModel();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void initModel() {
        if (TRAFFIC_LIGHT_POSITIONS.length % 8 != 0)
            throw new IllegalArgumentException("The number of traffic lights is illegal.");
        int k = 0;
        for (int i = 0; i < TRAFFIC_LIGHT_POSITIONS.length / 8; i++) {
            TrafficLightSystem tl = new TrafficLightSystem(this, TRAFFIC_LIGHT_POSITIONS[k],
                    TRAFFIC_LIGHT_POSITIONS[k + 1],
                    TRAFFIC_LIGHT_POSITIONS[k + 2], TRAFFIC_LIGHT_POSITIONS[k + 3], TRAFFIC_LIGHT_POSITIONS[k + 4],
                    TRAFFIC_LIGHT_POSITIONS[k + 5], TRAFFIC_LIGHT_POSITIONS[k + 6], TRAFFIC_LIGHT_POSITIONS[k + 7]);
            this.trafficLightSystems.add(tl);
            k += 8;
        }

        this.workingMap = new int[this.mapHeight][this.mapWidth];
        for (int i = 0; i < this.mapHeight; i++) {
            for (int j = 0; j < this.mapWidth; j++) {
                int rgb = this.map.getRGB(j, i);
                if (rgb == COLOR_STREET)
                    this.workingMap[i][j] = TYPE_STREET;
                else if (rgb == COLOR_APPROACH_0)
                    this.workingMap[i][j] = TYPE_APPROACH_0;
                else if (rgb == COLOR_APPROACH_1)
                    this.workingMap[i][j] = TYPE_APPROACH_1;
                else if (rgb == COLOR_APPROACH_2)
                    this.workingMap[i][j] = TYPE_APPROACH_2;
                else if (rgb == COLOR_APPROACH_3)
                    this.workingMap[i][j] = TYPE_APPROACH_3;
                else if (rgb == COLOR_APPROACH_4)
                    this.workingMap[i][j] = TYPE_APPROACH_4;
                else if (rgb == COLOR_APPROACH_5)
                    this.workingMap[i][j] = TYPE_APPROACH_5;
                else if (rgb == COLOR_APPROACH_6)
                    this.workingMap[i][j] = TYPE_APPROACH_6;
                else if (rgb == COLOR_APPROACH_7)
                    this.workingMap[i][j] = TYPE_APPROACH_7;
                else if (rgb == COLOR_CORNER)
                    this.workingMap[i][j] = TYPE_CORNER;
                else
                    this.workingMap[i][j] = TYPE_OBSTACLE;
            }
        }
    }

    private TrafficLightSystem nearestTLS(int x, int y) {
        int dx2, dy2, minDistance;
        TrafficLightSystem minTls = this.trafficLightSystems.get(0);
        dx2 = x - minTls.getCenterX();
        dx2 = dx2 * dx2;

        dy2 = y - minTls.getCenterY();
        dy2 = dy2 * dy2;

        minDistance = dx2 + dy2;
        for (int i = 1; i < this.trafficLightSystems.size(); i++) {
            TrafficLightSystem tls = this.trafficLightSystems.get(i);
            dx2 = x - tls.getCenterX();
            dx2 = dx2 * dx2;

            dy2 = y - tls.getCenterY();
            dy2 = dy2 * dy2;

            int distance = dx2 + dy2;
            if (distance < minDistance) {
                minDistance = distance;
                minTls = tls;
            }
        }
        return minTls;
    }

    public LocInfo locInfo(double curX, double curY, double curHeading) {
        int x0 = (int) curX;
        int y0 = (int) curY;

        x0 = (x0 + this.mapWidth) % this.mapWidth;
        y0 = (y0 + this.mapHeight) % this.mapHeight;

        int heading = (int) curHeading;
        heading = (heading + 360) % 360;

        LocInfo locInfo = new LocInfo();
        locInfo.curType = this.workingMap[y0][x0];
        locInfo.obstableDistance = 0;
        if (locInfo.curType == TYPE_OBSTACLE)
            return locInfo;

        double radians = Math.toRadians(heading);
        double a, b; // y = ax + b
        int x1, y1;
        if (heading == 0) {
            x1 = this.mapWidth - 1;
            y1 = y0;
        } else if (heading > 0 && heading < 90) {
            a = Math.tan(radians);
            b = y0 - a * x0;
            y1 = (int) (a * (this.mapWidth - 1) + b);
            if (y1 < this.mapHeight)
                x1 = this.mapWidth - 1;
            else {
                y1 = this.mapHeight - 1;
                x1 = (int) ((y1 - b) / a);
                if (x1 >= this.mapWidth)
                    x1 = this.mapWidth - 1;
            }
        } else if (heading == 90) {
            x1 = x0;
            y1 = this.mapHeight - 1;
        } else if (heading > 90 && heading < 180) {
            a = Math.tan(radians);
            b = y0 - a * x0;
            y1 = (int) (a * 0 + b);
            if (y1 < this.mapHeight)
                x1 = 0;
            else {
                y1 = this.mapHeight - 1;
                x1 = (int) ((y1 - b) / a);
                if (x1 < 0)
                    x1 = 0;
            }
        } else if (heading == 180) {
            x1 = 0;
            y1 = y0;
        } else if (heading > 180 && heading < 270) {
            a = Math.tan(radians);
            b = y0 - a * x0;
            y1 = (int) (a * 0 + b);
            if (y1 >= 0)
                x1 = 0;
            else {
                y1 = 0;
                x1 = (int) ((y1 - b) / a);
                if (x1 < 0)
                    x1 = 0;
            }
        } else if (heading == 270) {
            x1 = x0;
            y1 = 0;
        } else { // (heading > 270 && heading < 360)
            a = Math.tan(radians);
            b = y0 - a * x0;
            y1 = (int) (a * (this.mapWidth - 1) + b);
            if (y1 >= 0)
                x1 = this.mapWidth - 1;
            else {
                y1 = 0;
                x1 = (int) ((y1 - b) / a);
                if (x1 >= this.mapWidth)
                    x1 = this.mapWidth - 1;
            }
        }

        // Bresenhem: from (x0, y0) to (x1, y1)
        // http://fredericgoset.ovh/mathematiques/courbes/en/bresenham_line.html#:~:text=We%20can%20divide%20the%20screen,limit%20us%20to%20octant%200.&text=cases%20for%20perfectly%20horizontal%20and,to%20get%20the%20fastest%20code.&text=this%20code%20in%20the%20future,is%20more%20horizontal%20than%20vertical.&text=than%20x0%20or%20y1%20can,absolute%20value%20of%20a%20number.&text=SGN%20returns%20the%20sign%20of,is%20negative%2C%20positive%20or%20null.&text=Now%20we%20will%20use%202,to%20handle%20all%20the%20cases.&text=Now%20it's%20easy%20to%20write,vertical%20ones%20are%20just%20symetrical.&text=Finally%2C%20I%20put%20this%20line,the%20lines%20in%20any%20orientations.
        int dx, dy, incX, incY;
        dx = x1 - x0;
        if (dx > 0)
            incX = 1;
        else if (dx == 0)
            incX = 0;
        else {
            incX = -1;
            dx = -dx;
        }
        dy = y1 - y0;
        if (dy > 0)
            incY = 1;
        else if (dy == 0)
            incY = 0;
        else {
            incY = -1;
            dy = -dy;
        }

        if (dy == 0) { // horizontal line
            for (int x = x0, count = 0; x != x1; x += incX, count++) {
                int type = this.workingMap[y0][x];
                if (type != locInfo.curType && locInfo.nextType == -1) {
                    locInfo.nextType = type;
                    locInfo.nextTypeDistance = count;
                    if ((type >= TYPE_APPROACH_0 && type <= TYPE_APPROACH_7) || type == TYPE_CORNER)
                        locInfo.tls = nearestTLS(x, y0);
                }
                if (type == TYPE_OBSTACLE) {
                    locInfo.obstableDistance = count;
                    break;
                }

            }
        } else if (dx == 0) {
            // vertical line
            for (int y = y0, count = 0; y != y1; y += incY, count++) {
                int type = this.workingMap[y][x0];
                if (type != locInfo.curType && locInfo.nextType == -1) {
                    locInfo.nextType = type;
                    locInfo.nextTypeDistance = count;
                    if ((type >= TYPE_APPROACH_0 && type <= TYPE_APPROACH_7) || type == TYPE_CORNER)
                        locInfo.tls = nearestTLS(x0, y);
                }
                if (type == TYPE_OBSTACLE) {
                    locInfo.obstableDistance = count;
                    break;
                }
            }
        } else if (dx >= dy) {
            // more horizontal than vertical
            int slope = 2 * dy;
            int error = -dx;
            int errorInc = -2 * dx;
            int y = y0;

            for (int x = x0, count = 0; x != x1; x += incX, count++) {
                int type = this.workingMap[y][x];
                if (type != locInfo.curType && locInfo.nextType == -1) {
                    locInfo.nextType = type;
                    locInfo.nextTypeDistance = count;
                    if ((type >= TYPE_APPROACH_0 && type <= TYPE_APPROACH_7) || type == TYPE_CORNER)
                        locInfo.tls = nearestTLS(x, y);
                }
                if (type == TYPE_OBSTACLE) {
                    locInfo.obstableDistance = count;
                    break;
                }

                error += slope;
                if (error >= 0) {
                    y += incY;
                    error += errorInc;
                }
            }
        } else {
            // more vertical than horizontal
            int slope = 2 * dx;
            int error = -dy;
            int errorInc = -2 * dy;
            int x = x0;

            for (int y = y0, count = 0; y != y1; y += incY, count++) {
                int type = this.workingMap[y][x];
                if (type != locInfo.curType && locInfo.nextType == -1) {
                    locInfo.nextType = type;
                    locInfo.nextTypeDistance = count;
                    if ((type >= TYPE_APPROACH_0 && type <= TYPE_APPROACH_7) || type == TYPE_CORNER)
                        locInfo.tls = nearestTLS(x, y);
                }
                if (type == TYPE_OBSTACLE) {
                    locInfo.obstableDistance = count;
                    break;
                }

                error += slope;
                if (error >= 0) {
                    x += incX;
                    error += errorInc;
                }
            }
        }
        return locInfo;
    }

    public int getMapWidth() {
        return this.mapWidth;
    }

    public int getMapHeight() {
        return this.mapHeight;
    }

    public void addObserver(ModelObserver observer) {
        try {
            this.observersLock.lockInterruptibly();
            this.observers.add(observer);
            this.observersLock.unlock();
        } catch (InterruptedException e) {
        }
    }

    public void notifyObserver() {
        try {
            this.observersLock.lockInterruptibly();
            for (ModelObserver observer : this.observers)
                observer.onModelChanged();
            this.observersLock.unlock();
        } catch (InterruptedException e) {
        }
    }

    @Override
    public void shutdown() {        
        for (TrafficLightSystem tls : this.trafficLightSystems)
            tls.shutdown();
        
        this.carsLock.lock();
        try {
            for (Car c : this.cars)
                c.shutdown();
        } finally {
            this.carsLock.unlock();
        }        
    }

    @Override
    public BufferedImage getMap() {
        return this.map;
    }

    @Override
    public List<TrafficLightData> getLights() {
        List<TrafficLightData> lights = new ArrayList<>();
        for (TrafficLightSystem tls : this.trafficLightSystems)
            lights.addAll(tls.getTrafficLights());
        return lights;
    }

    @Override
    public void addCar(CarData carData) {
        try {
            this.carsLock.lockInterruptibly();
            Car car = new Car(this, carData);
            this.cars.add(car);
            this.carsLock.unlock();
        } catch (InterruptedException e) {
        }
    }

    @Override
    public List<CarData> getCarsData() {
        List<CarData> carDataList = new ArrayList<>();
        try {
            this.carsLock.lockInterruptibly();
            for (Car car : this.cars)
                carDataList.add(car.getData());
            this.carsLock.unlock();
        } catch (InterruptedException e) {
        }
        return carDataList;
    }

    public double frontCarDistance(Car car, double maxDist, int maxAngle) {
        double maxDist2 = maxDist * maxDist;
        double minCosine = Math.cos(Math.toRadians(maxAngle));
        double headingDiff, dist2, minDist2;
        minDist2 = Integer.MAX_VALUE;
        try {
            this.carsLock.lockInterruptibly();
            try {
                for (Car other : this.cars) {
                    if (car != other) {
                        headingDiff = car.getData().getHeading() - other.getData().getHeading();
                        if (headingDiff < 0)
                            headingDiff = -headingDiff;
                        if (headingDiff < maxAngle) {
                            dist2 = car.distance2To(other);
                            if (dist2 < maxDist2) {
                                double cosine = car.cosineWith(other);
                                if (cosine > minCosine) {
                                    if (dist2 < minDist2)
                                        minDist2 = dist2;
                                }
                            }
                        }
                    }
                }
            } finally {
                this.carsLock.unlock();
            }
        } catch (InterruptedException e) {
        }
        if (minDist2 == Integer.MAX_VALUE)
            return -1;
        return Math.sqrt(minDist2);
    }
}

class TrafficLightSystem {
    private static final int DURATION_GREEN = 10000; // 10 seconds
    private static final int DURATION_YELLOW = 2000; // 2 seconds
    public static final int STATE_GREEN_RED = 0;
    public static final int STATE_YELLOW_RED = 1;
    public static final int STATE_RED_GREEN = 2;
    public static final int STATE_RED_YELLOW = 3;

    private GreyGreenBlueModel model;
    // green direction (APPROACH_0): light1, light3
    // blue direction (APPROACH_1): light2, light4
    private TrafficLightData light1, light2, light3, light4;
    private List<TrafficLightData> lights = new ArrayList<>();
    private int centerX, centerY;
    private int state;
    private boolean isRunning = false;
    private Thread thread = null;

    public TrafficLightSystem(GreyGreenBlueModel model, int light1x, int light1y, int light2x, int light2y, int light3x,
            int light3y, int light4x, int light4y) {
        this.model = model;
        this.state = STATE_GREEN_RED;
        this.light1 = new TrafficLightData(TrafficLightData.COLOR_GREEN, light1x, light1y);
        this.light2 = new TrafficLightData(TrafficLightData.COLOR_RED, light2x, light2y);
        this.light3 = new TrafficLightData(TrafficLightData.COLOR_GREEN, light3x, light3y);
        this.light4 = new TrafficLightData(TrafficLightData.COLOR_RED, light4x, light4y);

        this.lights.add(this.light1);
        this.lights.add(this.light2);
        this.lights.add(this.light3);
        this.lights.add(this.light4);

        this.centerX = (light1x + light2x + light3x + light4x) / 4;
        this.centerY = (light1y + light2y + light3y + light4y) / 4;

        this.thread = new Thread(new Runnable() {
            @Override
            public void run() {
                TrafficLightSystem.this.run();
            }
        });
        this.thread.start();
    }

    private void run() {
        this.isRunning = true;
        try {
            Thread.sleep((int) (Math.random() * DURATION_GREEN));
        } catch (InterruptedException e) {
        }
        int sleepDuration = DURATION_GREEN;        
        while (this.isRunning == true) {
            this.state = (this.state + 1) % 4;
            if (this.state == STATE_GREEN_RED) {
                this.light1.setColor(TrafficLightData.COLOR_GREEN);
                this.light2.setColor(TrafficLightData.COLOR_RED);
                this.light3.setColor(TrafficLightData.COLOR_GREEN);
                this.light4.setColor(TrafficLightData.COLOR_RED);
                sleepDuration = DURATION_GREEN;
            } else if (this.state == STATE_YELLOW_RED) {
                this.light1.setColor(TrafficLightData.COLOR_YELLOW);
                this.light2.setColor(TrafficLightData.COLOR_RED);
                this.light3.setColor(TrafficLightData.COLOR_YELLOW);
                this.light4.setColor(TrafficLightData.COLOR_RED);
                sleepDuration = DURATION_YELLOW;
            } else if (this.state == STATE_RED_GREEN) {
                this.light1.setColor(TrafficLightData.COLOR_RED);
                this.light2.setColor(TrafficLightData.COLOR_GREEN);
                this.light3.setColor(TrafficLightData.COLOR_RED);
                this.light4.setColor(TrafficLightData.COLOR_GREEN);
                sleepDuration = DURATION_GREEN;
            } else if (this.state == STATE_RED_YELLOW) {
                this.light1.setColor(TrafficLightData.COLOR_RED);
                this.light2.setColor(TrafficLightData.COLOR_YELLOW);
                this.light3.setColor(TrafficLightData.COLOR_RED);
                this.light4.setColor(TrafficLightData.COLOR_YELLOW);
                sleepDuration = DURATION_YELLOW;
            }
            this.model.notifyObserver();
            try {
                Thread.sleep(sleepDuration);
            } catch (InterruptedException e) {
            }
        }
    }

    public int getState() {
        return this.state;
    }

    public int getCenterX() {
        return this.centerX;
    }

    public int getCenterY() {
        return this.centerY;
    }

    public List<TrafficLightData> getTrafficLights() {
        return this.lights;
    }

    public void shutdown() {        
        this.isRunning = false;
        if (this.thread != null) {
            this.thread.interrupt();
            try {
                this.thread.join();
            } catch (InterruptedException e) {
            }
        }        
    }
}

class LocInfo {
    int curType = -1; // OBSTACLE, STREET, ...
    int obstableDistance = -1; // from current point to obstacle

    int nextType = -1;
    int nextTypeDistance = -1;
    TrafficLightSystem tls = null;
}

class Car {
    private static final int SLEEP_MS = 15;
    
    private GreyGreenBlueModel model;
    private CarData data;
    private Thread thread;
    private boolean isRunning = false;

    public Car(GreyGreenBlueModel model, CarData data) {
        this.model = model;
        this.data = data;
        this.thread = new Thread(new Runnable() {
            @Override
            public void run() {
                Car.this.run();
            }
        });
        this.thread.start();
    }

    // cosine of angle between heading and to other car
    public double cosineWith(Car other) {
        double cosine;
        double v1x, v1y, v2x, v2y;
        double radians;

        radians = Math.toRadians(this.data.getHeading());

        v1x = Math.cos(radians);
        v1y = Math.sin(radians);

        v2x = other.data.getX() - this.data.getX();
        v2y = other.data.getY() - this.data.getY();

        cosine = v1x * v2x + v1y * v2y;
        // cosine = cosine / Math.sqrt((v1x * v1x + v1y * v1y) * (v2x * v2x + v2y * v2y));
        cosine = cosine / Math.sqrt(v2x * v2x + v2y * v2y);

        return cosine;
    }

    public double distance2To(Car car) {
        double dx2, dy2;
        dx2 = this.data.getX() - car.data.getX();
        dx2 = dx2 * dx2;
        dy2 = this.data.getY() - car.data.getY();
        dy2 = dy2 * dy2;
        return dx2 + dy2; 
    }

    private void run() {
        double step;
        double x, y;
        double heading, newHeading;
        LocInfo leftLocInfo, rightLocInfo, frontLocInfo;
        int carLength = this.data.getLength();
        double newX, newY;
        double radians;

        int mapWidth = this.model.getMapWidth();
        int mapHeight = this.model.getMapHeight();
        
        this.data.setSpeed(40);

        this.isRunning = true;
        while (this.isRunning == true) {
            try {
                Thread.sleep(SLEEP_MS);
            } catch (InterruptedException e) {
                break;
            }
            x = this.data.getX();
            y = this.data.getY();
            heading = this.data.getHeading();

            // ------------------------------------------------------------

            newHeading = heading;
            double targetSpeed = 80.0;
            double distanceScale = 0.25;

            frontLocInfo = this.model.locInfo(x, y, heading);
            leftLocInfo = this.model.locInfo(x, y, heading - 90);
            rightLocInfo = this.model.locInfo(x, y, heading + 90);

            boolean inIntersection = frontLocInfo.curType == GreyGreenBlueModel.TYPE_CORNER;
            if (frontLocInfo.curType != GreyGreenBlueModel.TYPE_OBSTACLE) {
                double bestHeading = heading;
                double bestScore = -Double.MAX_VALUE;

                for (int delta = -45; delta <= 45; delta += 5) {
                    double candidateHeading = heading + delta;
                    if (candidateHeading >= 360)
                        candidateHeading -= 360;
                    else if (candidateHeading < 0)
                        candidateHeading += 360;

                    LocInfo candidateFrontInfo = this.model.locInfo(x, y, candidateHeading);
                    if (candidateFrontInfo.curType == GreyGreenBlueModel.TYPE_OBSTACLE)
                        continue;

                    double forwardClear = candidateFrontInfo.obstableDistance;
                    if (forwardClear <= 0)
                        forwardClear = 180.0;
                    else if (forwardClear > 180.0)
                        forwardClear = 180.0;

                    double lookAhead = forwardClear - 3.0;
                    if (lookAhead > 70.0)
                        lookAhead = 70.0;
                    if (lookAhead < carLength + 8.0)
                        lookAhead = carLength + 8.0;

                    double candidateRadians = Math.toRadians(candidateHeading);
                    double probeX = x + lookAhead * Math.cos(candidateRadians);
                    double probeY = y + lookAhead * Math.sin(candidateRadians);
                    if (probeX < 0 || probeX >= mapWidth || probeY < 0 || probeY >= mapHeight)
                        continue;

                    LocInfo probeInfo = this.model.locInfo(probeX, probeY, candidateHeading);
                    if (probeInfo.curType == GreyGreenBlueModel.TYPE_OBSTACLE)
                        continue;

                    double score = forwardClear * 2.0 - Math.abs(delta) * 0.35;
                    boolean followRightCurb = !inIntersection && probeInfo.curType != GreyGreenBlueModel.TYPE_CORNER;
                    if (followRightCurb) {
                        LocInfo probeLeftInfo = this.model.locInfo(probeX, probeY, candidateHeading - 90);
                        LocInfo probeRightInfo = this.model.locInfo(probeX, probeY, candidateHeading + 90);
                        int leftDistance = probeLeftInfo.obstableDistance;
                        int rightDistance = probeRightInfo.obstableDistance;
                        int roadWidth = leftDistance + rightDistance;

                        if (leftDistance > 0 && rightDistance > 0
                                && roadWidth >= this.data.getWidth() + 2 && roadWidth <= 130) {
                            double curveExtra = 0.0;
                            if (candidateFrontInfo.obstableDistance > 0
                                    && candidateFrontInfo.obstableDistance < 120.0)
                                curveExtra = (120.0 - candidateFrontInfo.obstableDistance) / 120.0 * 8.0;
                            if (Math.abs(delta) > 10)
                                curveExtra = Math.max(curveExtra, Math.abs(delta) * 0.18);
                            double desiredRightDistance = this.data.getWidth() / 2.0 + 4.0 + curveExtra;
                            if (desiredRightDistance > roadWidth * 0.70)
                                desiredRightDistance = roadWidth * 0.70;
                            double rightEdgeError = rightDistance - desiredRightDistance;
                            score -= Math.abs(rightEdgeError) * 7.0;
                            if (rightDistance < desiredRightDistance)
                                score -= (desiredRightDistance - rightDistance) * 40.0;
                            score += leftDistance * 0.05;
                        }
                    }

                    if (candidateFrontInfo.obstableDistance > 0
                            && candidateFrontInfo.obstableDistance < carLength + 8)
                        score -= 5000.0;

                    if (score > bestScore) {
                        bestScore = score;
                        bestHeading = candidateHeading;
                    }
                }

                if (bestScore > -Double.MAX_VALUE) {
                    double headingDiff = bestHeading - heading;
                    if (headingDiff > 180)
                        headingDiff -= 360;
                    else if (headingDiff < -180)
                        headingDiff += 360;

                    double maxTurn = inIntersection ? 2.2 : 3.2;
                    if (headingDiff > maxTurn)
                        headingDiff = maxTurn;
                    else if (headingDiff < -maxTurn)
                        headingDiff = -maxTurn;
                    newHeading = heading + headingDiff;
                }

                if (!inIntersection && leftLocInfo.obstableDistance > 0 && rightLocInfo.obstableDistance > 0) {
                    int roadWidth = leftLocInfo.obstableDistance + rightLocInfo.obstableDistance;
                    if (roadWidth >= this.data.getWidth() + 2 && roadWidth <= 130) {
                        double curveExtra = 0.0;
                        if (frontLocInfo.obstableDistance > 0 && frontLocInfo.obstableDistance < 120.0)
                            curveExtra = (120.0 - frontLocInfo.obstableDistance) / 120.0 * 8.0;
                        double desiredRightDistance = this.data.getWidth() / 2.0 + 4.0 + curveExtra;
                        if (desiredRightDistance > roadWidth * 0.70)
                            desiredRightDistance = roadWidth * 0.70;
                        double rightEdgeError = rightLocInfo.obstableDistance - desiredRightDistance;
                        double laneCorrection = rightEdgeError / desiredRightDistance * (curveExtra > 0.0 ? 4.0 : 3.0);
                        double maxCorrection = curveExtra > 0.0 ? 4.0 : 3.0;
                        if (laneCorrection > maxCorrection)
                            laneCorrection = maxCorrection;
                        else if (laneCorrection < -maxCorrection)
                            laneCorrection = -maxCorrection;
                        newHeading += laneCorrection;
                    }
                }

                if (!inIntersection && frontLocInfo.obstableDistance > 0
                        && frontLocInfo.obstableDistance < carLength + 8) {
                    if (frontLocInfo.obstableDistance < carLength * 0.75)
                        targetSpeed = Math.min(targetSpeed, 45.0);
                    else
                        targetSpeed = Math.min(targetSpeed, 60.0);
                }
            }

            int approachType = -1;
            int distanceToSignal = Integer.MAX_VALUE;
            TrafficLightSystem signalTLS = frontLocInfo.tls;
            double normalizedHeading = heading;
            if (normalizedHeading >= 360)
                normalizedHeading -= 360;
            else if (normalizedHeading < 0)
                normalizedHeading += 360;
            if (!inIntersection) {
                if (frontLocInfo.curType >= GreyGreenBlueModel.TYPE_APPROACH_0
                        && frontLocInfo.curType <= GreyGreenBlueModel.TYPE_APPROACH_7) {
                    approachType = frontLocInfo.curType;
                    distanceToSignal = 0;
                } else if (frontLocInfo.nextType >= GreyGreenBlueModel.TYPE_APPROACH_0
                        && frontLocInfo.nextType <= GreyGreenBlueModel.TYPE_APPROACH_7
                        && frontLocInfo.nextTypeDistance >= 0
                        && frontLocInfo.nextTypeDistance < carLength + 90.0 * distanceScale) {
                    approachType = frontLocInfo.nextType;
                    distanceToSignal = frontLocInfo.nextTypeDistance;
                }
            }

            if (approachType != -1 && signalTLS != null) {
                int signalGroup = -1;
                if (approachType == GreyGreenBlueModel.TYPE_APPROACH_0
                        && (normalizedHeading <= 70 || normalizedHeading >= 290))
                    signalGroup = 0;
                else if (approachType == GreyGreenBlueModel.TYPE_APPROACH_4
                        && normalizedHeading >= 110 && normalizedHeading <= 250)
                    signalGroup = 0;
                else if (approachType == GreyGreenBlueModel.TYPE_APPROACH_3
                        && normalizedHeading >= 20 && normalizedHeading <= 160)
                    signalGroup = 1;
                else if (approachType == GreyGreenBlueModel.TYPE_APPROACH_6
                        && normalizedHeading >= 200 && normalizedHeading <= 340)
                    signalGroup = 1;

                if (signalGroup != -1) {
                    int lightState = signalTLS.getState();
                    boolean redForThisLane = (signalGroup == 0
                            && (lightState == TrafficLightSystem.STATE_RED_GREEN
                                    || lightState == TrafficLightSystem.STATE_RED_YELLOW))
                            || (signalGroup == 1
                                    && (lightState == TrafficLightSystem.STATE_GREEN_RED
                                            || lightState == TrafficLightSystem.STATE_YELLOW_RED));

                    if (redForThisLane) {
                        double stopDistance = distanceToSignal;
                        double redStopBuffer = 18.0 * distanceScale;
                        double redSlowBuffer = 80.0 * distanceScale;
                        if (stopDistance <= carLength + redStopBuffer)
                            targetSpeed = 0.0;
                        else if (stopDistance < carLength + redSlowBuffer)
                            targetSpeed = Math.min(targetSpeed,
                                    Math.max(35.0, (stopDistance - carLength - redStopBuffer) * 1.2));
                    }
                }
            }

            List<CarData> carsData = this.model.getCarsData();
            double radiansForCarFollowing = Math.toRadians(heading);
            double forwardX = Math.cos(radiansForCarFollowing);
            double forwardY = Math.sin(radiansForCarFollowing);
            double rightX = -Math.sin(radiansForCarFollowing);
            double rightY = Math.cos(radiansForCarFollowing);
            double closestFrontDistance = -1.0;
            double closestStopDistance = 0.0;
            for (CarData otherData : carsData) {
                if (otherData == this.data)
                    continue;

                double dx = otherData.getX() - x;
                double dy = otherData.getY() - y;
                double longitudinalDistance = dx * forwardX + dy * forwardY;
                if (longitudinalDistance <= 0.0 || longitudinalDistance > 140.0)
                    continue;

                double lateralDistance = Math.abs(dx * rightX + dy * rightY);
                double lateralLimit = (this.data.getWidth() + otherData.getWidth()) / 2.0 + 14.0
                        + longitudinalDistance * 0.16;
                if (lateralDistance > lateralLimit)
                    continue;

                double headingDiff = heading - otherData.getHeading();
                if (headingDiff < 0)
                    headingDiff = -headingDiff;
                if (headingDiff > 180)
                    headingDiff = 360 - headingDiff;
                if (headingDiff > 135)
                    continue;

                double stopDistance = (carLength + otherData.getLength()) / 2.0 + 24.0 * distanceScale;
                if (closestFrontDistance < 0.0 || longitudinalDistance < closestFrontDistance) {
                    closestFrontDistance = longitudinalDistance;
                    closestStopDistance = stopDistance;
                }
            }

            if (closestFrontDistance >= 0.0) {
                double followHardStopBuffer = 6.0 * distanceScale;
                double followSlowBuffer = 90.0 * distanceScale;
                if (closestFrontDistance <= closestStopDistance + followHardStopBuffer)
                    targetSpeed = 0.0;
                else if (closestFrontDistance < closestStopDistance + followSlowBuffer)
                    targetSpeed = Math.min(targetSpeed,
                            Math.max(15.0, (closestFrontDistance - closestStopDistance - followHardStopBuffer) * 1.1));
            }

            boolean thisNearIntersection = inIntersection
                    || (frontLocInfo.curType >= GreyGreenBlueModel.TYPE_APPROACH_0
                            && frontLocInfo.curType <= GreyGreenBlueModel.TYPE_APPROACH_7)
                    || ((frontLocInfo.nextType == GreyGreenBlueModel.TYPE_CORNER
                            || (frontLocInfo.nextType >= GreyGreenBlueModel.TYPE_APPROACH_0
                                    && frontLocInfo.nextType <= GreyGreenBlueModel.TYPE_APPROACH_7))
                            && frontLocInfo.nextTypeDistance >= 0
                            && frontLocInfo.nextTypeDistance < carLength + 45);

            if (thisNearIntersection) {
                for (CarData otherData : carsData) {
                    if (otherData == this.data)
                        continue;

                    double dx = otherData.getX() - x;
                    double dy = otherData.getY() - y;
                    double dist2 = dx * dx + dy * dy;
                    if (dist2 > 90.0 * 90.0)
                        continue;

                    double headingDiff = heading - otherData.getHeading();
                    if (headingDiff < 0)
                        headingDiff = -headingDiff;
                    if (headingDiff > 180)
                        headingDiff = 360 - headingDiff;
                    if (headingDiff < 50 || headingDiff > 130)
                        continue;

                    LocInfo otherFrontInfo = this.model.locInfo(otherData.getX(), otherData.getY(),
                            otherData.getHeading());
                    boolean otherInIntersection = otherFrontInfo.curType == GreyGreenBlueModel.TYPE_CORNER;
                    boolean otherNearIntersection = otherInIntersection
                            || (otherFrontInfo.curType >= GreyGreenBlueModel.TYPE_APPROACH_0
                                    && otherFrontInfo.curType <= GreyGreenBlueModel.TYPE_APPROACH_7)
                            || ((otherFrontInfo.nextType == GreyGreenBlueModel.TYPE_CORNER
                                    || (otherFrontInfo.nextType >= GreyGreenBlueModel.TYPE_APPROACH_0
                                            && otherFrontInfo.nextType <= GreyGreenBlueModel.TYPE_APPROACH_7))
                                    && otherFrontInfo.nextTypeDistance >= 0
                                    && otherFrontInfo.nextTypeDistance < otherData.getLength() + 45);
                    if (!otherNearIntersection)
                        continue;

                    boolean sameIntersection = signalTLS == null || otherFrontInfo.tls == null
                            || signalTLS == otherFrontInfo.tls || dist2 < 45.0 * 45.0;
                    if (!sameIntersection)
                        continue;

                    boolean yieldToOther = false;
                    if (!inIntersection && otherInIntersection) {
                        yieldToOther = true;
                    } else if (inIntersection && otherInIntersection) {
                        int myExitDistance = frontLocInfo.nextTypeDistance >= 0 ? frontLocInfo.nextTypeDistance
                                : Integer.MAX_VALUE;
                        int otherExitDistance = otherFrontInfo.nextTypeDistance >= 0 ? otherFrontInfo.nextTypeDistance
                                : Integer.MAX_VALUE;
                        if (myExitDistance > otherExitDistance + 4)
                            yieldToOther = true;
                        else if (Math.abs(myExitDistance - otherExitDistance) <= 4
                                && System.identityHashCode(this.data) > System.identityHashCode(otherData))
                            yieldToOther = true;
                    } else if (!inIntersection && !otherInIntersection) {
                        int myEntryDistance = frontLocInfo.nextTypeDistance >= 0 ? frontLocInfo.nextTypeDistance
                                : Integer.MAX_VALUE;
                        int otherEntryDistance = otherFrontInfo.nextTypeDistance >= 0 ? otherFrontInfo.nextTypeDistance
                                : Integer.MAX_VALUE;
                        if (myEntryDistance > otherEntryDistance + 4)
                            yieldToOther = true;
                        else if (Math.abs(myEntryDistance - otherEntryDistance) <= 4
                                && System.identityHashCode(this.data) > System.identityHashCode(otherData))
                            yieldToOther = true;
                    }

                    if (yieldToOther) {
                        targetSpeed = 0.0;
                        break;
                    }
                }
            }

            this.data.setSpeed(targetSpeed);
            




            

            // --------------------------------------------------------------------------------------
            if (newHeading >= 360)
                newHeading -= 360;
            else if (newHeading < 0)
                newHeading += 360;
            
            step = this.data.getSpeed() * SLEEP_MS / 1000.0; // number of pixels in duration SLEEP_MS
            radians = Math.toRadians(newHeading);
            newX = x + step * Math.cos(radians);
            newY = y + step * Math.sin(radians);

            if (newX < 0)
                newX = 0;
            else if (newX >= mapWidth)
                newX = mapWidth - 1;
            if (newY < 0)
                newY = 0;
            else if (newY >= mapHeight)
                newY = mapHeight - 1;

            this.data.setX(newX);
            this.data.setY(newY);
            this.data.setHeading(newHeading);

            this.model.notifyObserver();
        }
    }

    public void shutdown() {
        this.isRunning = false;
        if (this.thread != null) {
            this.thread.interrupt();
            try {
                this.thread.join();
            } catch (InterruptedException e) {
            }
        }
    }

    public CarData getData() {
        return this.data;
    }
}
