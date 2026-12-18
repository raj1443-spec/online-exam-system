import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Class: LoginFrame
 *
 * Student login window calling Student.loginStudent(...) overload.
 */
public class LoginFrame extends JFrame {

    private final ExamProApp app;
    private final JTextField idField;
    private final JPasswordField passwordField;

    public LoginFrame(ExamProApp app) {
        this.app = app;
        ExamProApp.configureFrame(this, "ExamPro - Student Login", 540, 440);
        setLayout(new BorderLayout());

        add(ExamProApp.createHeader(
                "Student Login",
                "Sign in with your registered Student ID and password"
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(24, 36, 24, 36));

        JPanel card = ExamProApp.createCardPanel(26, 30);
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        idField = ExamProApp.createTextField(20);
        passwordField = ExamProApp.createPasswordField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 4, 3, 4);
        card.add(ExamProApp.createFieldLabel("Student ID"), gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 4, 12, 4);
        card.add(idField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 4, 3, 4);
        card.add(ExamProApp.createFieldLabel("Password"), gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 4, 18, 4);
        card.add(passwordField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setBackground(ExamProApp.CARD_BG);

        JButton backBtn = ExamProApp.createSecondaryButton("Back");
        JButton loginBtn = ExamProApp.createSuccessButton("Login");

        backBtn.addActionListener(e -> {
            new WelcomeFrame(app).setVisible(true);
            dispose();
        });

        loginBtn.addActionListener(e -> handleLogin());

        btnPanel.add(backBtn);
        btnPanel.add(loginBtn);

        gbc.gridy = 4;
        gbc.insets = new Insets(4, 4, 0, 4);
        card.add(btnPanel, gbc);

        // Quick link to registration
        JButton registerLink = new JButton("New student? Register here");
        registerLink.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerLink.setForeground(ExamProApp.PRIMARY_HOVER);
        registerLink.setContentAreaFilled(false);
        registerLink.setBorderPainted(false);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addActionListener(e -> {
            new RegisterFrame(app).setVisible(true);
            dispose();
        });

        gbc.gridy = 5;
        gbc.insets = new Insets(10, 4, 0, 4);
        card.add(registerLink, gbc);

        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginBtn);
    }

    private void handleLogin() {
        String id = idField.getText();
        String password = new String(passwordField.getPassword());

        try {
            Student authenticated = Student.loginStudent(app.getStudents(), id, password);
            app.setLoggedInStudent(authenticated);
            new DashboardFrame(app).setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            ExamProApp.showError(this, ex.getMessage());
        }
    }
}
