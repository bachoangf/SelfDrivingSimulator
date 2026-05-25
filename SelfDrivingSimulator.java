import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import contract.Model;
import model.GreyGreenBlueModel;
import presenter.DefaultMainScreenPresenter;
import view.MainFrame;

public class SelfDrivingSimulator {
    public static void main(String[] args) {
        final Thread[] edtContainer = new Thread[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                edtContainer[0] = Thread.currentThread();
                
                Model model = new GreyGreenBlueModel();
                MainFrame mainFrame = new MainFrame();
                DefaultMainScreenPresenter presenter = new DefaultMainScreenPresenter();

                mainFrame.setPresenter(presenter);

                presenter.setView(mainFrame);
                presenter.setModel(model);
                
                model.addObserver(presenter);

                mainFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                mainFrame.setVisible(true);
            });
            edtContainer[0].join();
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Main exited.");
        System.exit(0);
    }
}
