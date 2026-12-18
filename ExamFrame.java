import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;

/**
 * Class: ExamFrame
 *
 * Conducts the examination question-by-question using Swing components.
 * Dynamically displays JRadioButtons for MCQQuestion and JTextArea for
 * DescriptiveQuestion, preserving answers across Previous/Next navigation.
 */
public class ExamFrame extends JFrame {

    private static final int EXAM_DURATION_SECONDS = 30 * 60; // 30 minutes

    private final ExamProApp app;
    private final ArrayList<Question> questions;
    private final ArrayList<String> studentAnswers;
    private int currentIndex = 0;

    // Countdown timer state
    private int remainingSeconds = EXAM_DURATION_SECONDS;
    private Timer countdownTimer;
    private boolean submitted = false;
    private final JLabel timerLabel;

    private final JLabel progressLabel;
    private final JProgressBar progressBar;
    private final JLabel typeBadgeLabel;
    private final JLabel marksLabel;
    private final JTextArea questionTextArea;
    private final JPanel answerContainer;

    private final JButton cancelBtn;
    private final JButton prevBtn;
    private final JButton nextBtn;
    private final JButton submitBtn;

    // Active input controls for the currently displayed question
    private ButtonGroup currentButtonGroup;
    private JRadioButton[] currentRadioButtons;
    private JTextArea currentDescArea;
    private JButton currentClearBtn;

    public ExamFrame(ExamProApp app) {
        this.app = app;
        this.questions = app.getExam().getQuestions();
        this.studentAnswers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            studentAnswers.add("");
        }

        Student student = app.getLoggedInStudent();
        ExamProApp.configureFrame(this, "ExamPro - " + app.getExam().getExamTitle(), 780, 590);
        setLayout(new BorderLayout());

        // Header banner with prominent countdown timer badge on the right
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(ExamProApp.PRIMARY);
        headerBar.add(ExamProApp.createHeader(
                app.getExam().getExamTitle(),
                "Candidate: " + student.getName() + " (" + student.getStudentId()
                        + ")  |  Total Marks: " + String.format("%.2f", app.getExam().getTotalMarks())
        ), BorderLayout.CENTER);

        timerLabel = new JLabel("Time Left: " + formatTime(remainingSeconds), SwingConstants.CENTER);
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        timerLabel.setForeground(ExamProApp.PRIMARY);
        timerLabel.setOpaque(true);
        timerLabel.setBackground(Color.WHITE);
        timerLabel.setBorder(new CompoundBorder(
                new LineBorder(new Color(191, 219, 254), 2, true),
                new EmptyBorder(8, 16, 8, 16)
        ));

        JPanel timerHolder = new JPanel(new GridBagLayout());
        timerHolder.setBackground(ExamProApp.PRIMARY);
        timerHolder.setBorder(new EmptyBorder(0, 0, 0, 24));
        timerHolder.add(timerLabel);
        headerBar.add(timerHolder, BorderLayout.EAST);

        add(headerBar, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(18, 28, 18, 28));

        // Top progress bar strip
        JPanel progressPanel = new JPanel(new BorderLayout(12, 6));
        progressPanel.setBackground(ExamProApp.BG_LIGHT);

        progressLabel = new JLabel();
        progressLabel.setFont(ExamProApp.FONT_LABEL);
        progressLabel.setForeground(ExamProApp.TEXT_DARK);

        progressBar = new JProgressBar(0, questions.size());
        progressBar.setStringPainted(true);
        progressBar.setForeground(ExamProApp.PRIMARY_HOVER);
        progressBar.setBackground(new Color(226, 232, 240));
        progressBar.setPreferredSize(new Dimension(200, 18));

        progressPanel.add(progressLabel, BorderLayout.WEST);
        progressPanel.add(progressBar, BorderLayout.EAST);
        wrapper.add(progressPanel, BorderLayout.NORTH);

        // Main Question Card
        JPanel card = ExamProApp.createCardPanel(22, 24);
        card.setLayout(new BorderLayout(0, 14));

        // Meta bar inside card: evaluation type badge + marks
        JPanel metaBar = new JPanel(new BorderLayout());
        metaBar.setBackground(ExamProApp.CARD_BG);

        typeBadgeLabel = new JLabel();
        typeBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        typeBadgeLabel.setForeground(ExamProApp.PRIMARY);
        typeBadgeLabel.setOpaque(true);
        typeBadgeLabel.setBackground(ExamProApp.BADGE_BG);
        typeBadgeLabel.setBorder(new EmptyBorder(4, 10, 4, 10));

        marksLabel = new JLabel();
        marksLabel.setFont(ExamProApp.FONT_LABEL);
        marksLabel.setForeground(ExamProApp.TEXT_MUTED);

        metaBar.add(typeBadgeLabel, BorderLayout.WEST);
        metaBar.add(marksLabel, BorderLayout.EAST);

        // Question text area (wraps cleanly)
        questionTextArea = new JTextArea();
        questionTextArea.setFont(new Font("Segoe UI", Font.BOLD, 16));
        questionTextArea.setForeground(ExamProApp.TEXT_DARK);
        questionTextArea.setBackground(ExamProApp.CARD_BG);
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        questionTextArea.setEditable(false);
        questionTextArea.setBorder(new EmptyBorder(6, 0, 8, 0));

        JPanel topOfCard = new JPanel(new BorderLayout(0, 8));
        topOfCard.setBackground(ExamProApp.CARD_BG);
        topOfCard.add(metaBar, BorderLayout.NORTH);
        topOfCard.add(questionTextArea, BorderLayout.CENTER);

        card.add(topOfCard, BorderLayout.NORTH);

        // Dynamic answer container (radio buttons or descriptive text area)
        answerContainer = new JPanel();
        answerContainer.setBackground(ExamProApp.CARD_BG);
        answerContainer.setLayout(new BoxLayout(answerContainer, BoxLayout.Y_AXIS));
        card.add(answerContainer, BorderLayout.CENTER);

        wrapper.add(card, BorderLayout.CENTER);

        // Bottom Navigation Bar
        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setBackground(ExamProApp.BG_LIGHT);

        cancelBtn = ExamProApp.createSecondaryButton("Cancel Exam");
        cancelBtn.addActionListener(e -> {
            if (submitted) {
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Cancel this examination and return to the dashboard?\nYour progress will be lost.",
                    "Confirm Cancel",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION && !submitted) {
                stopTimer();
                new DashboardFrame(app).setVisible(true);
                dispose();
            }
        });

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightNav.setBackground(ExamProApp.BG_LIGHT);

        prevBtn = ExamProApp.createSecondaryButton("Previous");
        nextBtn = ExamProApp.createPrimaryButton("Next");
        submitBtn = ExamProApp.createSuccessButton("Submit Exam");

        prevBtn.addActionListener(e -> navigate(-1));
        nextBtn.addActionListener(e -> navigate(1));
        submitBtn.addActionListener(e -> handleManualSubmit());

        rightNav.add(prevBtn);
        rightNav.add(nextBtn);
        rightNav.add(submitBtn);

        navPanel.add(cancelBtn, BorderLayout.WEST);
        navPanel.add(rightNav, BorderLayout.EAST);

        wrapper.add(navPanel, BorderLayout.SOUTH);
        add(wrapper, BorderLayout.CENTER);

        loadQuestion(0);
        startTimer();
    }

    /**
     * Starts the 30-minute countdown timer strictly when the exam begins.
     * Uses javax.swing.Timer so UI updates execute safely on the EDT.
     */
    private void startTimer() {
        updateTimerDisplay();
        countdownTimer = new Timer(1000, e -> {
            if (submitted) {
                stopTimer();
                return;
            }
            remainingSeconds--;
            if (remainingSeconds <= 0) {
                remainingSeconds = 0;
                updateTimerDisplay();
                submitExam(true);
            } else {
                updateTimerDisplay();
            }
        });
        countdownTimer.start();
    }

    private void stopTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
    }

    private void updateTimerDisplay() {
        timerLabel.setText("Time Left: " + formatTime(remainingSeconds));
        if (remainingSeconds <= 60) {
            timerLabel.setForeground(ExamProApp.DANGER);
            timerLabel.setBackground(new Color(254, 226, 226));
        } else if (remainingSeconds <= 300) {
            timerLabel.setForeground(new Color(180, 83, 9));
            timerLabel.setBackground(new Color(254, 243, 199));
        } else {
            timerLabel.setForeground(ExamProApp.PRIMARY);
            timerLabel.setBackground(Color.WHITE);
        }
    }

    private String formatTime(int totalSeconds) {
        int safeSeconds = Math.max(0, totalSeconds);
        int minutes = safeSeconds / 60;
        int seconds = safeSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public void dispose() {
        stopTimer();
        super.dispose();
    }

    private void saveCurrentAnswer() {
        Question q = questions.get(currentIndex);
        if (q instanceof MCQQuestion && currentRadioButtons != null) {
            String selected = "";
            for (int i = 0; i < currentRadioButtons.length; i++) {
                if (currentRadioButtons[i].isSelected()) {
                    selected = String.valueOf((char) ('A' + i));
                    break;
                }
            }
            studentAnswers.set(currentIndex, selected);
        } else if (currentDescArea != null) {
            studentAnswers.set(currentIndex, currentDescArea.getText().trim());
        }
    }

    private void loadQuestion(int index) {
        currentIndex = index;
        Question q = questions.get(index);

        progressLabel.setText("Question " + (index + 1) + " of " + questions.size());
        progressBar.setValue(index + 1);
        progressBar.setString((index + 1) + " / " + questions.size());

        // Polymorphic call to getEvaluationType()
        typeBadgeLabel.setText(q.getEvaluationType());
        marksLabel.setText(String.format("%.2f Marks", q.getMaxMarks()));
        questionTextArea.setText("Q" + q.getQuestionId() + ". " + q.getQuestionText());

        answerContainer.removeAll();
        currentButtonGroup = null;
        currentRadioButtons = null;
        currentDescArea = null;
        currentClearBtn = null;

        String savedAnswer = studentAnswers.get(index);

        if (q instanceof MCQQuestion) {
            MCQQuestion mcq = (MCQQuestion) q;
            String[] options = mcq.getOptions();
            currentButtonGroup = new ButtonGroup();
            currentRadioButtons = new JRadioButton[options.length];

            for (int i = 0; i < options.length; i++) {
                char label = (char) ('A' + i);
                JRadioButton rb = new JRadioButton(label + ")  " + options[i]);
                rb.setFont(ExamProApp.FONT_BODY);
                rb.setForeground(ExamProApp.TEXT_DARK);
                rb.setBackground(new Color(248, 250, 252));
                rb.setFocusPainted(false);
                rb.setOpaque(true);
                rb.setBorder(new CompoundBorder(
                        new LineBorder(ExamProApp.BORDER_COLOR, 1, true),
                        new EmptyBorder(10, 14, 10, 14)
                ));
                rb.setBorderPainted(true);
                rb.setAlignmentX(Component.LEFT_ALIGNMENT);
                rb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                if (savedAnswer.equalsIgnoreCase(String.valueOf(label))) {
                    rb.setSelected(true);
                }

                currentButtonGroup.add(rb);
                currentRadioButtons[i] = rb;
                answerContainer.add(rb);
                answerContainer.add(Box.createRigidArea(new Dimension(0, 10)));
            }

            currentClearBtn = new JButton("Clear Selection");
            currentClearBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            currentClearBtn.setForeground(ExamProApp.TEXT_MUTED);
            currentClearBtn.setContentAreaFilled(false);
            currentClearBtn.setBorderPainted(false);
            currentClearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            currentClearBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            currentClearBtn.addActionListener(e -> {
                if (!submitted && currentButtonGroup != null) {
                    currentButtonGroup.clearSelection();
                }
            });
            answerContainer.add(currentClearBtn);

        } else {
            JLabel hint = new JLabel("Write your descriptive answer below:");
            hint.setFont(ExamProApp.FONT_LABEL);
            hint.setForeground(ExamProApp.TEXT_MUTED);
            hint.setAlignmentX(Component.LEFT_ALIGNMENT);

            currentDescArea = new JTextArea(7, 40);
            currentDescArea.setFont(ExamProApp.FONT_BODY);
            currentDescArea.setForeground(ExamProApp.TEXT_DARK);
            currentDescArea.setLineWrap(true);
            currentDescArea.setWrapStyleWord(true);
            currentDescArea.setText(savedAnswer);
            currentDescArea.setBorder(new EmptyBorder(10, 12, 10, 12));

            JScrollPane scrollPane = new JScrollPane(currentDescArea);
            scrollPane.setBorder(new LineBorder(ExamProApp.BORDER_COLOR, 1, true));
            scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

            answerContainer.add(hint);
            answerContainer.add(Box.createRigidArea(new Dimension(0, 8)));
            answerContainer.add(scrollPane);
        }

        prevBtn.setEnabled(index > 0);
        nextBtn.setVisible(index < questions.size() - 1);
        submitBtn.setVisible(index == questions.size() - 1);

        answerContainer.revalidate();
        answerContainer.repaint();
    }

    private void navigate(int delta) {
        if (submitted) {
            return;
        }
        saveCurrentAnswer();
        int target = currentIndex + delta;
        if (target >= 0 && target < questions.size()) {
            loadQuestion(target);
        }
    }

    /**
     * Disables all answer inputs and navigation buttons after submission
     * to prevent any further modifications.
     */
    private void lockInputs() {
        if (currentRadioButtons != null) {
            for (JRadioButton rb : currentRadioButtons) {
                rb.setEnabled(false);
            }
        }
        if (currentDescArea != null) {
            currentDescArea.setEditable(false);
            currentDescArea.setEnabled(false);
        }
        if (currentClearBtn != null) {
            currentClearBtn.setEnabled(false);
        }
        prevBtn.setEnabled(false);
        nextBtn.setEnabled(false);
        submitBtn.setEnabled(false);
        cancelBtn.setEnabled(false);
    }

    private void handleManualSubmit() {
        if (submitted) {
            return;
        }
        saveCurrentAnswer();

        int unanswered = 0;
        for (String ans : studentAnswers) {
            if (ans == null || ans.trim().isEmpty()) {
                unanswered++;
            }
        }

        String msg = (unanswered > 0)
                ? "You have " + unanswered + " unanswered question(s).\nDo you still want to submit your examination?"
                : "Are you sure you want to submit your examination for evaluation?";

        int confirm = JOptionPane.showConfirmDialog(
                this, msg, "Confirm Submission",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
        );

        // Guard again in case the countdown timer auto-submitted while dialog was open
        if (confirm != JOptionPane.YES_OPTION || submitted) {
            return;
        }

        submitExam(false);
    }

    /**
     * Single guarded submission path used by both manual submit and timer expiry.
     * Prevents duplicate submissions, stops the timer, saves all answers, locks inputs,
     * evaluates MCQs automatically, and keeps descriptive answers pending for the examiner.
     *
     * @param autoSubmitted true if triggered automatically when timer reached 00:00.
     */
    private synchronized void submitExam(boolean autoSubmitted) {
        if (submitted) {
            return;
        }
        submitted = true;
        stopTimer();
        saveCurrentAnswer();
        lockInputs();

        Exam exam = app.getExam();
        Student student = app.getLoggedInStudent();
        double mcqMarks = exam.evaluateMcqMarks(studentAnswers);

        ExamSubmission submission = new ExamSubmission(
                student,
                exam.getExamTitle(),
                studentAnswers,
                mcqMarks,
                exam.getMcqMaxMarks(),
                exam.getDescriptiveMaxMarks()
        );
        app.saveOrUpdateSubmission(submission);

        if (exam.hasDescriptiveQuestions()) {
            // Students must NOT evaluate their own descriptive answers.
            String message = autoSubmitted
                    ? "Time is up! Your examination has been submitted.\nDescriptive answers are pending evaluation."
                    : "Examination submitted successfully. Descriptive answers are pending evaluation.";
            String title = autoSubmitted ? "Time Up" : "Examination Submitted";
            ExamProApp.showInfo(this, title, message);
            new DashboardFrame(app).setVisible(true);
        } else {
            // All-MCQ exam can be finalized immediately.
            if (autoSubmitted) {
                ExamProApp.showInfo(this, "Time Up",
                        "Time is up! Your examination has been submitted.");
            }
            Result result = exam.evaluateAnswers(student, studentAnswers);
            submission.completeEvaluation(new ArrayList<>(), 0.0, result);
            app.saveOrUpdateResult(result);
            new ResultFrame(app, result).setVisible(true);
        }
        dispose();
    }
}
