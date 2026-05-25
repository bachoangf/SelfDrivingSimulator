package view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JPanel;

public class BottomPanel extends JPanel {
    private MainFrame mainFrame;    
    private JButton yellowCarButton;
    private JButton redCarButton;
    private JButton exitButton;

    public BottomPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.yellowCarButton = new JButton("New Yellow Car");
        this.yellowCarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                BottomPanel.this.mainFrame.addYellowCar();
                
            }            
        });
        this.add(this.yellowCarButton);

        this.redCarButton = new JButton("New Red Car");
        this.redCarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                BottomPanel.this.mainFrame.addRedCar();
                
            }            
        });
        this.add(this.redCarButton);

        this.exitButton = new JButton("Exit");
        this.exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                BottomPanel.this.mainFrame.dispatchEvent(new WindowEvent(BottomPanel.this.mainFrame, WindowEvent.WINDOW_CLOSING));
                
            }            
        });
        this.add(this.exitButton);
    }
}
