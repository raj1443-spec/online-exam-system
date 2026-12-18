import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Class: RegisterFrame
 *
 * Student registration window calling Student.registerStudent(...) overload.
 */
public class RegisterFrame extends JFrame {

    private final ExamProApp app;
    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;

    public RegisterFrame(ExamProApp app) {
        this.app = app;
        ExamProApp.configureFrame(this, "ExamPro - Student Registration", 560, 520);
        setLayout(new BorderLayout());

        add(ExamProApp.createHeader(
                "Student Registration",
                "Create a new account to attempt the examination"
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(24, 36, 24, 36));

        JPanel card = ExamProApp.createCardPanel(24, 28);
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 4, 7, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        idField = ExamProApp.createTextField(20);
        nameField = ExamProApp.createTextField(20);
        emailField = ExamProApp.createTextField(20);
        passwordField = ExamProApp.createPasswordField(20);

        addFormRow(card, gbc, 0, "Student ID (e.g., S101)", idField);
        addFormRow(card, gbc, 2, "Full Name", nameField);
        addFormRow(card, gbc, 4, "Email Address", emailField);
        addFormRow(card, gbc, 6, "Password (min 4 characters)", passwordField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setBackground(ExamProApp.CARD_BG);
        btnPanel.setBorder(new EmptyBorder(14, 0, 0, 0));

        JButton backBtn = ExamProApp.createSecondaryButton("Back");
        JButton registerBtn = ExamProApp.createPrimaryButton("Register");

        backBtn.addActionListener(e -> {
            new WelcomeFrame(app).setVisible(true);
            dispose();
        });

        registerBtn.addActionListener(e -> handleRegister());

        btnPanel.add(backBtn);
        btnPanel.add(registerBtn);

        gbc.gridy = 8;
        gbc.insets = new Insets(10, 4, 0, 4);
        card.add(btnPanel, gbc);

        wrapper.add(card, new GridBagConstraints());
        add(wrapper, BorderLayout.CENTER);

        getRootPane().setDefaultButton(registerBtn);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                            String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.insets = new Insets(row == 0 ? 0 : 8, 4, 2, 4);
        panel.add(ExamProApp.createFieldLabel(labelText), gbc);

        gbc.gridy = row + 1;
        gbc.insets = new Insets(0, 4, 4, 4);
        panel.add(field, gbc);
    }

    private void handleRegister() {
        String id = idField.getText();
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        try {
            Student created = Student.registerStudent(app.getStudents(), id, name, email, password);
            ExamProApp.showInfo(this, "Registration Successful",
                    "Account created for " + created.getName()
                            + " (ID: " + created.getStudentId() + ").\nYou can now log in.");
            new LoginFrame(app).setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            ExamProApp.showError(this, ex.getMessage());
        }
    }
}
