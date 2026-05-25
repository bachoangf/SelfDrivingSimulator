package contract;

import java.awt.image.BufferedImage;
import java.util.List;

public interface MainScreenPresenter {
    public void setView(MainScreenView view);
    public void setModel(Model model);   
    
    public BufferedImage getMap();
    public void addCar(CarData carData);
    public List<CarData> getCarsData();
    public List<TrafficLightData> getLights();
    public void shutdown();
}
