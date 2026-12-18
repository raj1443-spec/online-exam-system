import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Class: EvaluationFrame
 *
 * Examiner-only screen displaying automatic MCQ evaluation summary and
 * inputs to manually award marks for every DescriptiveQuestion.
 * Calculates and publishes the final Result upon saving.
 */
public class EvaluationFrame extends JFrame {

    private final ExamProApp app;
    private final ExamSubmission submission;
    private final ArrayList<String> studentAnswers;
    private final ArrayList<DescriptiveQuestion> descriptiveQuestions;
    private final ArrayList<JTextField> markFields;

    public EvaluationFrame(ExamProApp app, ExamSubmission submission) {
        this.app = app;
        this.submission = submission;
        this.studentAnswers = submission.getStudentAnswers();
        this.descriptiveQuestions = new ArrayList<>();
        this.markFields = new ArrayList<>();

        Student student = submission.getStudent();
        ExamProApp.configureFrame(this, "ExamPro - Examiner Evaluation", 820, 660);
        setLayout(new BorderLayout());

        add(ExamProApp.createHeader(
                "Examiner Evaluation",
                "Candidate: " + student.getName() + " (" + student.getStudentId()
                        + ")  |  Award marks for descriptive answers below"
        ), BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(ExamProApp.BG_LIGHT);
        contentPanel.setBorder(new EmptyBorder(20, 26, 20, 26));

        // 1. Read-only Automatic MCQ Summary Card
        contentPanel.add(buildMcqSummaryCard());
        contentPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        // 2. Examiner Evaluation Cards for Descriptive Questions
        ArrayList<Question> allQuestions = app.getExam().getQuestions();
        ArrayList<Double> previousScores = submission.getDescriptiveScores();
        int descIdx = 0;

        for (int i = 0; i < allQuestions.size(); i++) {
            Question q = allQuestions.get(i);
            if (q instanceof DescriptiveQuestion) {
                DescriptiveQuestion dq = (DescriptiveQuestion) q;
                descriptiveQuestions.add(dq);
                Double prevMark = (descIdx < previousScores.size()) ? previousScores.get(descIdx) : null;
                contentPanel.add(buildDescriptiveCard(dq, studentAnswers.get(i), prevMark));
                contentPanel.add(Box.createRigidArea(new Dimension(0, 14)));
                descIdx++;
            }
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Footer button bar
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(ExamProApp.BG_LIGHT);
        footer.setBorder(new EmptyBorder(10, 26, 14, 26));

        JButton backBtn = ExamProApp.createSecondaryButton("Back to Examiner Dashboard");
        backBtn.addActionListener(e -> {
            new ExaminerDashboardFrame(app).setVisible(true);
            dispose();
        });

        JButton saveBtn = ExamProApp.createSuccessButton("Save Marks & Calculate Final Result");
        saveBtn.addActionListener(e -> handleSaveEvaluation());

        footer.add(backBtn, BorderLayout.WEST);
        footer.add(saveBtn, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveBtn);
    }

    private JPanel buildMcqSummaryCard() {
        JPanel card = ExamProApp.createCardPanel(16, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Automatic MCQ Evaluation Summary (Read-Only)");
        heading.setFont(ExamProApp.FONT_HEADING);
        heading.setForeground(ExamProApp.PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        double mcqScored = 0.0;
        double mcqMax = 0.0;

        ArrayList<Question> allQuestions = app.getExam().getQuestions();
        for (int i = 0; i < allQuestions.size(); i++) {
            Question q = allQuestions.get(i);
            if (q instanceof MCQQuestion) {
                MCQQuestion mcq = (MCQQuestion) q;
                String ans = studentAnswers.get(i);
                // Polymorphic call through Evaluation interface reference
                Evaluation evaluator = mcq;
                double score = evaluator.evaluate(ans);
                mcqScored += score;
                mcqMax += mcq.getMaxMarks();

                String status;
                Color statusColor;
                if (ans == null || ans.trim().isEmpty()) {
                    status = "Unanswered (Correct: " + mcq.getCorrectOption() + ")";
                    statusColor = ExamProApp.TEXT_MUTED;
                } else if (score > 0.0) {
                    status = "Correct — Student Answer: " + ans;
                    statusColor = ExamProApp.SUCCESS;
                } else {
                    status = "Incorrect — Student Answer: " + ans
                            + " (Correct: " + mcq.getCorrectOption() + ")";
                    statusColor = ExamProApp.DANGER;
                }

                JLabel row = new JLabel(String.format("Q%d: %s  [%.2f / %.2f]",
                        mcq.getQuestionId(), status, score, mcq.getMaxMarks()));
                row.setFont(ExamProApp.FONT_BODY);
                row.setForeground(statusColor);
                row.setBorder(new EmptyBorder(2, 0, 2, 0));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.add(row);
            }
        }

        JLabel totalLbl = new JLabel(String.format("Total MCQ Score: %.2f / %.2f", mcqScored, mcqMax));
        totalLbl.setFont(ExamProApp.FONT_LABEL);
        totalLbl.setForeground(ExamProApp.TEXT_DARK);
        totalLbl.setBorder(new EmptyBorder(10, 0, 0, 0));
        totalLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(totalLbl);

        return card;
    }

    private JPanel buildDescriptiveCard(DescriptiveQuestion dq, String studentAnswer, Double previousMark) {
        JPanel card = ExamProApp.createCardPanel(16, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(String.format("Q%d. %s  [Max: %.2f Marks]",
                dq.getQuestionId(), dq.getQuestionText(), dq.getMaxMarks()));
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(ExamProApp.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        card.add(createReadOnlyBlock("Model Answer (Examiner Guideline)",
                dq.getModelAnswer(), new Color(240, 249, 255)));
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        boolean blank = (studentAnswer == null || studentAnswer.trim().isEmpty());
        card.add(createReadOnlyBlock("Student Answer",
                blank ? "(No answer submitted)" : studentAnswer.trim(),
                new Color(248, 250, 252)));
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel marksRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marksRow.setBackground(ExamProApp.CARD_BG);
        marksRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(String.format("Award Marks (0 to %.2f):", dq.getMaxMarks()));
        lbl.setFont(ExamProApp.FONT_LABEL);
        lbl.setForeground(ExamProApp.TEXT_DARK);

        JTextField marksField = ExamProApp.createTextField(8);
        if (blank) {
            marksField.setText("0");
            marksField.setEditable(false);
        } else if (previousMark != null) {
            marksField.setText(String.valueOf(previousMark));
        }
        markFields.add(marksField);

        marksRow.add(lbl);
        marksRow.add(marksField);
        if (blank) {
            JLabel autoNote = new JLabel("(Auto-awarded 0 for blank answer)");
            autoNote.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            autoNote.setForeground(ExamProApp.TEXT_MUTED);
            marksRow.add(autoNote);
        }

        card.add(marksRow);
        return card;
    }

    private JPanel createReadOnlyBlock(String heading, String text, Color bg) {
        JPanel box = new JPanel(new BorderLayout(0, 3));
        box.setBackground(ExamProApp.CARD_BG);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hLbl = new JLabel(heading);
        hLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        hLbl.setForeground(ExamProApp.TEXT_MUTED);

        JTextArea area = new JTextArea(text);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        area.setForeground(ExamProApp.TEXT_DARK);
        area.setBackground(bg);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(new LineBorder(ExamProApp.BORDER_COLOR, 1, true));

        box.add(hLbl, BorderLayout.NORTH);
        box.add(sp, BorderLayout.CENTER);
        return box;
    }

    private void handleSaveEvaluation() {
        ArrayList<Double> validatedScores = new ArrayList<>();
        double descriptiveTotal = 0.0;

        for (int i = 0; i < descriptiveQuestions.size(); i++) {
            DescriptiveQuestion dq = descriptiveQuestions.get(i);
            String raw = markFields.get(i).getText().trim();

            if (raw.isEmpty()) {
                ExamProApp.showError(this,
                        "Please enter marks for Q" + dq.getQuestionId() + ".");
                markFields.get(i).requestFocus();
                return;
            }

            try {
                double marks = Double.parseDouble(raw);
                if (marks < 0 || marks > dq.getMaxMarks()) {
                    ExamProApp.showError(this,
                            String.format("Marks for Q%d must be between 0 and %.2f.",
                                    dq.getQuestionId(), dq.getMaxMarks()));
                    markFields.get(i).requestFocus();
                    return;
                }
                validatedScores.add(marks);
                descriptiveTotal += marks;
            } catch (NumberFormatException ex) {
                ExamProApp.showError(this,
                        "Invalid number entered for Q" + dq.getQuestionId()
                                + ". Please enter a valid numeric score.");
                markFields.get(i).requestFocus();
                return;
            }
        }

        // Apply marks to DescriptiveQuestion objects and trigger polymorphic Exam evaluation
        Exam exam = app.getExam();
        exam.resetEvaluations();
        for (int i = 0; i < descriptiveQuestions.size(); i++) {
            descriptiveQuestions.get(i).setAwardedMarks(validatedScores.get(i));
        }

        Result result = exam.evaluateAnswers(submission.getStudent(), studentAnswers);
        submission.completeEvaluation(validatedScores, descriptiveTotal, result);
        app.saveOrUpdateResult(result);

        // Reset shared question objects so marks never leak into another student's evaluation
        exam.resetEvaluations();

        ExamProApp.showInfo(
                this,
                "Evaluation Saved",
                String.format(
                        "Evaluation completed for %s (%s).\n\n"
                                + "MCQ Marks         : %.2f / %.2f\n"
                                + "Descriptive Marks : %.2f / %.2f\n"
                                + "Total Marks       : %.2f / %.2f\n"
                                + "Percentage        : %.2f%% (Grade %s - %s)",
                        submission.getStudent().getName(),
                        submission.getStudent().getStudentId(),
                        result.getMcqMarks(), result.getMcqMaxMarks(),
                        result.getDescriptiveMarks(), result.getDescriptiveMaxMarks(),
                        result.getObtainedMarks(), result.getTotalMarks(),
                        result.getPercentage(), result.getGrade(),
                        result.isPassed() ? "PASS" : "FAIL"
                )
        );

        new ExaminerDashboardFrame(app).setVisible(true);
        dispose();
    }
}
