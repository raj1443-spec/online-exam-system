import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Class: ResultFrame
 *
 * Read-only examination report card displaying MCQ marks, descriptive marks,
 * total marks, percentage, grade, and pass/fail status.
 */
public class ResultFrame extends JFrame {

    public ResultFrame(ExamProApp app, Result result) {
        ExamProApp.configureFrame(this, "ExamPro - Examination Result", 620, 560);
        setLayout(new BorderLayout());

        add(ExamProApp.createHeader(
                "Final Examination Result",
                result.getExamTitle()
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 18));
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(22, 34, 22, 34));

        JPanel card = ExamProApp.createCardPanel(22, 28);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Status Badge (PASS / FAIL)
        boolean passed = result.isPassed();
        JLabel badge = new JLabel(passed ? "  PASS  " : "  FAIL  ", SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 18));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(passed ? ExamProApp.SUCCESS : ExamProApp.DANGER);
        badge.setBorder(new EmptyBorder(8, 28, 8, 28));
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(badge);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        // Details grid (strictly read-only JLabels)
        int rows = result.hasBreakdown() ? 8 : 6;
        JPanel grid = new JPanel(new GridLayout(rows, 2, 12, 9));
        grid.setBackground(ExamProApp.CARD_BG);
        grid.setAlignmentX(Component.CENTER_ALIGNMENT);

        Student student = result.getStudent();
        addDetailRow(grid, "Student Name", student.getName(), ExamProApp.TEXT_DARK);
        addDetailRow(grid, "Student ID", student.getStudentId(), ExamProApp.TEXT_DARK);
        addDetailRow(grid, "Email Address", student.getEmail(), ExamProApp.TEXT_DARK);
        if (result.hasBreakdown()) {
            addDetailRow(grid, "MCQ Marks (Auto)",
                    String.format("%.2f / %.2f", result.getMcqMarks(), result.getMcqMaxMarks()),
                    ExamProApp.PRIMARY);
            addDetailRow(grid, "Descriptive Marks",
                    String.format("%.2f / %.2f", result.getDescriptiveMarks(), result.getDescriptiveMaxMarks()),
                    ExamProApp.PRIMARY);
        }
        addDetailRow(grid, "Total Marks",
                String.format("%.2f / %.2f", result.getObtainedMarks(), result.getTotalMarks()),
                ExamProApp.TEXT_DARK);
        addDetailRow(grid, "Percentage", String.format("%.2f%%", result.getPercentage()),
                ExamProApp.TEXT_DARK);
        addDetailRow(grid, "Grade", result.getGrade(),
                passed ? ExamProApp.SUCCESS : ExamProApp.DANGER);

        card.add(grid);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        // Visual score bar
        JProgressBar scoreBar = new JProgressBar(0, 100);
        scoreBar.setValue((int) Math.round(result.getPercentage()));
        scoreBar.setStringPainted(true);
        scoreBar.setString(String.format("Score: %.2f%%", result.getPercentage()));
        scoreBar.setFont(ExamProApp.FONT_LABEL);
        scoreBar.setForeground(passed ? ExamProApp.SUCCESS : ExamProApp.DANGER);
        scoreBar.setBackground(new Color(226, 232, 240));
        scoreBar.setPreferredSize(new Dimension(400, 26));
        scoreBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        card.add(scoreBar);

        wrapper.add(card, BorderLayout.CENTER);

        // Role-appropriate Action Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setBackground(ExamProApp.BG_LIGHT);

        if (app.isExaminerLoggedIn()) {
            JButton examinerDashBtn = ExamProApp.createPrimaryButton("Back to Examiner Dashboard");
            JButton logoutBtn = ExamProApp.createSecondaryButton("Logout");

            examinerDashBtn.addActionListener(e -> {
                new ExaminerDashboardFrame(app).setVisible(true);
                dispose();
            });

            logoutBtn.addActionListener(e -> {
                app.logout();
                new WelcomeFrame(app).setVisible(true);
                dispose();
            });

            btnPanel.add(examinerDashBtn);
            btnPanel.add(logoutBtn);
        } else {
            JButton dashboardBtn = ExamProApp.createPrimaryButton("Back to Dashboard");
            JButton retakeBtn = ExamProApp.createSuccessButton("Retake Exam");
            JButton logoutBtn = ExamProApp.createSecondaryButton("Logout");

            dashboardBtn.addActionListener(e -> {
                new DashboardFrame(app).setVisible(true);
                dispose();
            });

            retakeBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Retaking the exam will replace your current result and require examiner re-evaluation.\nContinue?",
                        "Confirm Retake",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    app.getExam().resetEvaluations();
                    new ExamFrame(app).setVisible(true);
                    dispose();
                }
            });

            logoutBtn.addActionListener(e -> {
                app.logout();
                new WelcomeFrame(app).setVisible(true);
                dispose();
            });

            btnPanel.add(dashboardBtn);
            btnPanel.add(retakeBtn);
            btnPanel.add(logoutBtn);
        }

        wrapper.add(btnPanel, BorderLayout.SOUTH);
        add(wrapper, BorderLayout.CENTER);
    }

    private void addDetailRow(JPanel grid, String key, String value, Color valueColor) {
        JLabel keyLbl = new JLabel(key + ":");
        keyLbl.setFont(ExamProApp.FONT_LABEL);
        keyLbl.setForeground(ExamProApp.TEXT_MUTED);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valLbl.setForeground(valueColor);

        grid.add(keyLbl);
        grid.add(valLbl);
    }
}
