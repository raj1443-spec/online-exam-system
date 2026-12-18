import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Class: WelcomeFrame
 *
 * Landing window for ExamPro providing navigation to student registration,
 * student login, and application exit.
 */
public class WelcomeFrame extends JFrame {

    private final ExamProApp app;

    public WelcomeFrame(ExamProApp app) {
        this.app = app;
        ExamProApp.configureFrame(this, "ExamPro - Examination Management System", 560, 490);
        setLayout(new BorderLayout());

        // Header Banner
        add(ExamProApp.createHeader(
                "ExamPro",
                "Online Examination Management System"
        ), BorderLayout.NORTH);

        // Center Content Card
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(24, 36, 24, 36));

        JPanel card = ExamProApp.createCardPanel(26, 32);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel welcomeTitle = new JLabel("Welcome to ExamPro");
        welcomeTitle.setFont(ExamProApp.FONT_HEADING);
        welcomeTitle.setForeground(ExamProApp.TEXT_DARK);
        welcomeTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel(
                "<html><div style='text-align:center; width:300px;'>"
                        + "Choose Student Portal to register, log in, and take the "
                        + "<b>" + app.getExam().getExamTitle() + "</b>, or Examiner Login to evaluate answers."
                        + "</div></html>"
        );
        descLabel.setFont(ExamProApp.FONT_BODY);
        descLabel.setForeground(ExamProApp.TEXT_MUTED);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setBorder(new EmptyBorder(10, 0, 20, 0));

        JButton registerBtn = ExamProApp.createPrimaryButton("Register Student");
        JButton loginBtn = ExamProApp.createSuccessButton("Student Login");
        JButton examinerBtn = ExamProApp.createPrimaryButton("Examiner Login");
        JButton exitBtn = ExamProApp.createSecondaryButton("Exit");

        Dimension btnSize = new Dimension(260, 42);
        for (JButton b : new JButton[]{registerBtn, loginBtn, examinerBtn, exitBtn}) {
            b.setMaximumSize(btnSize);
            b.setPreferredSize(btnSize);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        registerBtn.addActionListener(e -> {
            new RegisterFrame(app).setVisible(true);
            dispose();
        });

        loginBtn.addActionListener(e -> {
            new LoginFrame(app).setVisible(true);
            dispose();
        });

        examinerBtn.addActionListener(e -> {
            new ExaminerLoginFrame(app).setVisible(true);
            dispose();
        });

        exitBtn.addActionListener(e -> System.exit(0));

        card.add(welcomeTitle);
        card.add(descLabel);
        card.add(registerBtn);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(loginBtn);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(examinerBtn);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(exitBtn);

        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Registered Students: " + app.getStudents().size()
                + "   |   Questions: " + app.getExam().getQuestions().size()
                + "   |   Total Marks: " + String.format("%.0f", app.getExam().getTotalMarks()),
                SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(ExamProApp.TEXT_MUTED);
        footer.setBorder(new EmptyBorder(0, 12, 14, 12));
        add(footer, BorderLayout.SOUTH);
    }
}
