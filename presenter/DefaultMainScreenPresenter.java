package presenter;

import java.awt.image.BufferedImage;
import java.util.List;

import contract.Model;
import contract.ModelObserver;
import contract.TrafficLightData;
import contract.CarData;
import contract.MainScreenPresenter;
import contract.MainScreenView;

public class DefaultMainScreenPresenter implements MainScreenPresenter, ModelObserver {
    private MainScreenView mainScreenView = null;
    private Model model = null;

    public DefaultMainScreenPresenter() {
    }

    @Override
    public void setView(MainScreenView view) {
        this.mainScreenView = view;
    }

    @Override
    public void setModel(Model model) {
        this.model = model;
    }

    @Override
    public BufferedImage getMap() {
        return this.model.getMap();
    }

    public void start() {

    }

    @Override
    public void shutdown() {        
        this.mainScreenView.shutdown();
        this.model.shutdown();
    }

    @Override
    public void onModelChanged() {
        if (this.mainScreenView != null)
            this.mainScreenView.modelChanges();
    }

    @Override
    public List<TrafficLightData> getLights() {
        if (this.model == null)
            return null;
        return this.model.getLights();
    }

    @Override
    public void addCar(CarData carData) {
        if (this.model != null)
            this.model.addCar(carData);
    }

    @Override
    public List<CarData> getCarsData() {
        if (this.model == null)
            return null;
        return this.model.getCarsData();
    }
}
