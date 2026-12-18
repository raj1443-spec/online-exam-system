import javax.swing.*;

/**
 * Class: ExamProGUI
 *
 * Launches the ExamPro Swing desktop GUI on the Event Dispatch Thread (EDT).
 * Also provides its own main() method in addition to being invoked by Main.main().
 */
public class ExamProGUI {

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing Look & Feel if unavailable
            }

            ExamProApp app = new ExamProApp();
            WelcomeFrame welcomeFrame = new WelcomeFrame(app);
            welcomeFrame.setVisible(true);
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
