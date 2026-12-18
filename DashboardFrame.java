import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Class: DashboardFrame
 *
 * Main menu window displayed after student login.
 * Shows student info, examination summary, and navigation actions.
 */
public class DashboardFrame extends JFrame {

    private final ExamProApp app;

    public DashboardFrame(ExamProApp app) {
        this.app = app;
        Student student = app.getLoggedInStudent();
        Exam exam = app.getExam();

        ExamProApp.configureFrame(this, "ExamPro - Student Dashboard", 640, 480);
        setLayout(new BorderLayout());

        add(ExamProApp.createHeader(
                "Student Dashboard",
                "Logged in as " + student.getName() + " (" + student.getStudentId() + ")"
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 18));
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(24, 32, 24, 32));

        // Info summary card
        JPanel infoCard = ExamProApp.createCardPanel(18, 22);
        infoCard.setLayout(new GridLayout(2, 2, 16, 12));

        infoCard.add(createStatBox("Student Email", student.getEmail()));
        infoCard.add(createStatBox("Examination", exam.getExamTitle()));
        infoCard.add(createStatBox("Total Questions",
                exam.getQuestions().size() + " Questions (MCQ & Descriptive)"));
        infoCard.add(createStatBox("Maximum Marks",
                String.format("%.2f Marks (Pass: 40%%)", exam.getTotalMarks())));

        wrapper.add(infoCard, BorderLayout.NORTH);

        // Action Buttons Card
        JPanel actionCard = ExamProApp.createCardPanel(22, 24);
        actionCard.setLayout(new GridLayout(2, 2, 16, 16));

        JButton startExamBtn = ExamProApp.createPrimaryButton("Start Examination");
        JButton viewResultBtn = ExamProApp.createSuccessButton("View Result");
        JButton logoutBtn = ExamProApp.createSecondaryButton("Logout");
        JButton exitBtn = ExamProApp.createDangerButton("Exit");

        startExamBtn.addActionListener(e -> {
            ExamSubmission existingSub = app.findSubmissionByStudentId(student.getStudentId());
            if (existingSub != null) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "You already have a submitted examination attempt.\n"
                                + "Starting a new attempt will replace your previous submission and require re-evaluation.\n"
                                + "Continue?",
                        "Confirm Retake",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            exam.resetEvaluations();
            new ExamFrame(app).setVisible(true);
            dispose();
        });

        viewResultBtn.addActionListener(e -> {
            ExamSubmission submission = app.findSubmissionByStudentId(student.getStudentId());
            if (submission == null) {
                ExamProApp.showInfo(this, "No Submission Found",
                        "You have not completed the examination yet.\nClick 'Start Examination' first.");
            } else if (!submission.isEvaluated() || submission.getResult() == null) {
                ExamProApp.showInfo(this, "Evaluation Pending",
                        "Descriptive answers are pending evaluation by the examiner.\n"
                                + "Your final result will be available once evaluation is completed.");
            } else {
                new ResultFrame(app, submission.getResult()).setVisible(true);
                dispose();
            }
        });

        logoutBtn.addActionListener(e -> {
            app.logout();
            new WelcomeFrame(app).setVisible(true);
            dispose();
        });

        exitBtn.addActionListener(e -> System.exit(0));

        actionCard.add(startExamBtn);
        actionCard.add(viewResultBtn);
        actionCard.add(logoutBtn);
        actionCard.add(exitBtn);

        wrapper.add(actionCard, BorderLayout.CENTER);

        // Status bar showing accurate 3-state attempt status
        ExamSubmission existing = app.findSubmissionByStudentId(student.getStudentId());
        String statusText;
        Color statusColor = ExamProApp.TEXT_MUTED;
        if (existing == null) {
            statusText = "Status: Examination not yet attempted.";
        } else if (!existing.isEvaluated() || existing.getResult() == null) {
            statusText = "Status: Submitted — Descriptive answers are pending evaluation.";
            statusColor = new Color(180, 83, 9);
        } else {
            Result r = existing.getResult();
            statusText = String.format("Final Result: %.2f / %.2f (%.2f%% - Grade %s - %s)",
                    r.getObtainedMarks(), r.getTotalMarks(),
                    r.getPercentage(), r.getGrade(), r.isPassed() ? "PASS" : "FAIL");
            statusColor = r.isPassed() ? ExamProApp.SUCCESS : ExamProApp.DANGER;
        }
        JLabel statusLabel = new JLabel(statusText, SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(statusColor);
        wrapper.add(statusLabel, BorderLayout.SOUTH);

        add(wrapper, BorderLayout.CENTER);
    }

    private JPanel createStatBox(String label, String value) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(ExamProApp.CARD_BG);

        JLabel titleLbl = new JLabel(label);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(ExamProApp.TEXT_MUTED);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        valLbl.setForeground(ExamProApp.TEXT_DARK);
        valLbl.setBorder(new EmptyBorder(3, 0, 0, 0));

        box.add(titleLbl);
        box.add(valLbl);
        return box;
    }
}
