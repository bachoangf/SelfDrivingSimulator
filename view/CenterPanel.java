package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.List;

import javax.swing.JPanel;

import contract.CarData;
import contract.MainScreenPresenter;
import contract.TrafficLightData;

public class CenterPanel extends JPanel {
    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;
    private static final int LIGHT_WIDTH = 10;
    private MainFrame mainFrame;
        
    public CenterPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Optional: Improve quality with anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        MainScreenPresenter presenter = this.mainFrame.getPresenter();
        BufferedImage map = presenter.getMap();
        AffineTransform orig;
        if (map != null) {            
            // draw street map
            orig = g2d.getTransform();
            int imageWidth = map.getWidth(this);
            int imageHeight = map.getHeight(this);
            // Calculate the scale factor to fit the image within the panel
            double scale = Math.min(getWidth() * 1.0 / imageWidth, getHeight() * 1.0 / imageHeight);

            int newWidth = (int) (imageWidth * scale);
            int newHeight = (int) (imageHeight * scale);

            // Center the image in the panel
            int x = (getWidth() - newWidth) / 2;
            int y = (getHeight() - newHeight) / 2;

            g2d.translate(x, y);
            g2d.scale(scale, scale);            

            g2d.drawImage(map, 0, 0, null);
            
            // draw traffic lights            
            List<TrafficLightData> lights = presenter.getLights();
            for (TrafficLightData tl : lights) {
                if (tl.getColor() == TrafficLightData.COLOR_GREEN) 
                    g2d.setColor(Color.GREEN);
                else if (tl.getColor() == TrafficLightData.COLOR_YELLOW) 
                    g2d.setColor(Color.ORANGE);
                else 
                    g2d.setColor(Color.RED);
                g2d.fillOval(tl.getX() - LIGHT_WIDTH / 2, tl.getY() - LIGHT_WIDTH / 2, LIGHT_WIDTH, LIGHT_WIDTH);        
            }

            // draw cars
            AffineTransform old = g2d.getTransform();
            BufferedImage carImage;
            double radians;
            List<CarData> carsData = presenter.getCarsData();            
            for (CarData d : carsData) {
                g2d.setTransform(old);
                if (d.getType() == CarData.TYPE_YELLOW) 
                    carImage = this.mainFrame.getYellowCarImage();
                else 
                    carImage = this.mainFrame.getRedCarImage();

                // Apply rotation around the center of the source image's future position
                radians = Math.toRadians(d.getHeading());
                g2d.rotate(radians, (int)(d.getX()), (int)(d.getY()));                

                // Draw source image centered at the rotation point
                g2d.drawImage(carImage, (int)(d.getX()) - d.getLength() / 2, (int)(d.getY()) - d.getWidth() / 2, this);                
            }            
            g2d.setTransform(orig);
        }        
    }
    /*
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Optional: Improve quality with anti-aliasing
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        MainScreenPresenter presenter = this.mainFrame.getPresenter();
        BufferedImage map = presenter.getMap();
        AffineTransform old;
        if (map != null) {            
            // draw street map
            old = g2d.getTransform();
            int imageWidth = map.getWidth(this);
            int imageHeight = map.getHeight(this);
            // Calculate the scale factor to fit the image within the panel
            double scale = Math.min(getWidth() * 1.0 / imageWidth, getHeight() * 1.0 / imageHeight);

            int newWidth = (int) (imageWidth * scale);
            int newHeight = (int) (imageHeight * scale);

            // Center the image in the panel
            int x = (getWidth() - newWidth) / 2;
            int y = (getHeight() - newHeight) / 2;

            g2d.drawImage(map, x, y, newWidth, newHeight, this);
            
            // draw traffic lights
            int lightWidth = (int)(LIGHT_WIDTH * scale + 0.5);
            List<TrafficLight> lights = presenter.getLights();
            for (TrafficLight tl : lights) {
                if (tl.getColor() == TrafficLight.COLOR_GREEN) 
                    g2d.setColor(Color.GREEN);
                else if (tl.getColor() == TrafficLight.COLOR_YELLOW) 
                    g2d.setColor(Color.ORANGE);
                else 
                    g2d.setColor(Color.RED);
                g2d.fillOval(x + (int)(tl.getX() * scale), y + (int)(tl.getY() * scale), lightWidth, lightWidth);        
            }

            // draw cars
            
            BufferedImage carImage;
            double radians;
            List<CarData> carsData = presenter.getCarsData();
            for (CarData d : carsData) {
                if (d.getType() == CarData.TYPE_YELLOW) 
                    carImage = this.mainFrame.getYellowCarImage();
                else 
                    carImage = this.mainFrame.getRedCarImage();

                // Save original transform to restore it later
                old = g2d.getTransform();
                // Apply rotation around the center of the source image's future position
                radians = Math.toRadians(d.getHeading());
                g2d.rotate(radians, d.getX(), d.getY());

                // Draw source image centered at the rotation point
                g2d.drawImage(carImage, d.getX() - d.getWidth(), d.getY() - d.getLength(), this);
                
                // Restore original transform to avoid affecting other drawings
                g2d.setTransform(old);
            }            
        }        
    }
    */   
}
