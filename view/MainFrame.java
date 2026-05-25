package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

import contract.CarData;
import contract.MainScreenPresenter;
import contract.MainScreenView;
import contract.Model;

public class MainFrame extends JFrame implements MainScreenView {
    private MainScreenPresenter presenter = null;
    private CenterPanel centerPanel;
    private BottomPanel bottomPanel;
    private BufferedImage yellowCarImage = null;
    private BufferedImage redCarImage = null;
    private boolean up = true;

    public MainFrame() {
         try {
            this.yellowCarImage = ImageIO.read(new File("./resources/orange_car_1.png"));
            this.redCarImage = ImageIO.read(new File("./resources/read_car_1.png"));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        
        this.setTitle("Self-Driving Simulator");
     
        this.centerPanel = new CenterPanel(this);
        this.add(this.centerPanel, BorderLayout.CENTER);

        this.bottomPanel = new BottomPanel(this);
        this.add(this.bottomPanel, BorderLayout.SOUTH);

        this.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                presenter.shutdown();
            }
        });

        this.pack();

        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        Dimension frameSize = this.getSize();
        this.setLocation((screenSize.width - frameSize.width) / 2, (screenSize.height - frameSize.height) / 2);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    @Override
    public void setPresenter(MainScreenPresenter presenter) {
        this.presenter = presenter;
    }

    @Override
    public void shutdown() {
        this.dispose(); // Close window 
    }

    public MainScreenPresenter getPresenter() {
        return this.presenter;
    }

    @Override
    public void modelChanges() {
        this.centerPanel.repaint();        
    }

    public BufferedImage getYellowCarImage() {
        return this.yellowCarImage;
    }

    public BufferedImage getRedCarImage() {
        return this.redCarImage;
    }

    public void addYellowCar() {
        if (this.presenter == null) 
            return;        
        
        if (this.up == true) {
            this.presenter.addCar(new CarData(Model.YELLOW_CAR, this.yellowCarImage.getHeight(), this.yellowCarImage.getWidth(),
                80, 210, 270));
            this.up = false;
        } else {
            this.presenter.addCar(new CarData(Model.YELLOW_CAR, this.yellowCarImage.getHeight(), this.yellowCarImage.getWidth(), 
                50, 210, 90));
            this.up = true;
        }        
    }

    public void addRedCar() {
        if (this.presenter == null) 
            return;
        if (this.up == true) {
            this.presenter.addCar(new CarData(Model.RED_CAR, this.redCarImage.getHeight(), this.redCarImage.getWidth(), 
                1210, 400, 270));
            this.up = false;
        } else {
            this.presenter.addCar(new CarData(Model.RED_CAR, this.redCarImage.getHeight(), this.redCarImage.getWidth(), 
                1179, 400, 90));
            this.up = true;
        }
    }
}

