package contract;

import java.awt.image.BufferedImage;
import java.util.List;

public interface Model {
    public static final int YELLOW_CAR = 0;
    public static final int RED_CAR = 1;
    public BufferedImage getMap();    
    public List<TrafficLightData> getLights();   // return a list of 3 lists: list of green lights, list of yellow lights, list of red lights
    public void addCar(CarData carData);
    public List<CarData> getCarsData();
    
    public void addObserver(ModelObserver observer);
    public void shutdown();
}
