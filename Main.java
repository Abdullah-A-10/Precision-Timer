// Main.java
import javax.swing.*;

public class Main {
    //Entry Point of Stopwatch
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            StopwatchGUI gui = new StopwatchGUI();
            gui.setVisible(true);
        });
    }
}
