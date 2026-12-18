import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Class: ExamProApp
 *
 * Shared application state and modern Swing UI styling helpers used across
 * all JFrame windows in the ExamPro desktop GUI.
 */
public class ExamProApp {

    // Modern UI Color Palette
    public static final Color PRIMARY = new Color(30, 58, 138);        // Deep Navy
    public static final Color PRIMARY_HOVER = new Color(37, 99, 235);  // Accent Blue
    public static final Color SUCCESS = new Color(21, 128, 61);        // Emerald Green
    public static final Color SUCCESS_HOVER = new Color(22, 163, 74);
    public static final Color DANGER = new Color(185, 28, 28);         // Crimson Red
    public static final Color DANGER_HOVER = new Color(220, 38, 38);
    public static final Color BG_LIGHT = new Color(241, 245, 249);     // Soft Slate
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(203, 213, 225);
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(71, 85, 105);
    public static final Color BADGE_BG = new Color(219, 234, 254);

    // Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);

    // Built-in examiner/admin credentials for demo/academic evaluation
    private static final String EXAMINER_ID = "admin";
    private static final String EXAMINER_PASSWORD = "admin123";

    // Shared in-memory application state
    private final ArrayList<Student> students;
    private final ArrayList<ExamSubmission> submissions;
    private final ArrayList<Result> results;
    private final Exam exam;
    private Student loggedInStudent;
    private boolean examinerLoggedIn;

    public ExamProApp() {
        this.students = new ArrayList<>();
        this.submissions = new ArrayList<>();
        this.results = new ArrayList<>();
        this.exam = new Exam("Java OOP Fundamentals Examination");
        this.exam.loadDefaultQuestions();
        this.loggedInStudent = null;
        this.examinerLoggedIn = false;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<ExamSubmission> getSubmissions() {
        return submissions;
    }

    public ArrayList<Result> getResults() {
        return results;
    }

    public Exam getExam() {
        return exam;
    }

    public Student getLoggedInStudent() {
        return loggedInStudent;
    }

    public void setLoggedInStudent(Student loggedInStudent) {
        this.loggedInStudent = loggedInStudent;
        this.examinerLoggedIn = false;
    }

    public boolean isExaminerLoggedIn() {
        return examinerLoggedIn;
    }

    /**
     * Authenticates the examiner/admin account.
     *
     * @param username Examiner username.
     * @param password Examiner password.
     * @throws IllegalArgumentException if credentials are missing or invalid.
     */
    public void loginExaminer(String username, String password) {
        String cleanUser = (username == null) ? "" : username.trim();
        if (cleanUser.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter both Examiner ID and password.");
        }
        if (EXAMINER_ID.equalsIgnoreCase(cleanUser) && EXAMINER_PASSWORD.equals(password)) {
            this.loggedInStudent = null;
            this.examinerLoggedIn = true;
            return;
        }
        throw new IllegalArgumentException("Invalid Examiner ID or password.");
    }

    public void logout() {
        this.loggedInStudent = null;
        this.examinerLoggedIn = false;
    }

    /**
     * Stores or replaces a student's submission and clears any outdated result
     * so retakes stay pending until the examiner completes evaluation.
     */
    public void saveOrUpdateSubmission(ExamSubmission newSubmission) {
        String id = newSubmission.getStudent().getStudentId();
        for (int i = 0; i < submissions.size(); i++) {
            if (submissions.get(i).getStudent().getStudentId().equalsIgnoreCase(id)) {
                submissions.set(i, newSubmission);
                removeResultByStudentId(id);
                return;
            }
        }
        submissions.add(newSubmission);
        removeResultByStudentId(id);
    }

    /**
     * Finds a student's latest submission, or null if not submitted yet.
     */
    public ExamSubmission findSubmissionByStudentId(String studentId) {
        for (ExamSubmission sub : submissions) {
            if (sub.getStudent().getStudentId().equalsIgnoreCase(studentId)) {
                return sub;
            }
        }
        return null;
    }

    /**
     * Removes any previously stored final result for the given student ID.
     */
    public void removeResultByStudentId(String studentId) {
        results.removeIf(r -> r.getStudent().getStudentId().equalsIgnoreCase(studentId));
    }

    /**
     * Saves a student's result, replacing any previous attempt for the same student ID.
     */
    public void saveOrUpdateResult(Result newResult) {
        String id = newResult.getStudent().getStudentId();
        for (int i = 0; i < results.size(); i++) {
            if (results.get(i).getStudent().getStudentId().equalsIgnoreCase(id)) {
                results.set(i, newResult);
                return;
            }
        }
        results.add(newResult);
    }

    /**
     * Finds the latest result for a given student ID, or null if not found.
     */
    public Result findResultByStudentId(String studentId) {
        for (Result r : results) {
            if (r.getStudent().getStudentId().equalsIgnoreCase(studentId)) {
                return r;
            }
        }
        return null;
    }

    // ---------- Reusable Modern Swing Component Builders ----------

    public static JPanel createHeader(String title, String subtitle) {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(20, 28, 20, 28));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(titleLabel);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel subLabel = new JLabel(subtitle);
            subLabel.setFont(FONT_SUBTITLE);
            subLabel.setForeground(new Color(219, 234, 254));
            subLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
            subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(subLabel);
        }
        return header;
    }

    public static JPanel createCardPanel(int padVertical, int padHorizontal) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        Border line = new LineBorder(BORDER_COLOR, 1, true);
        Border padding = new EmptyBorder(padVertical, padHorizontal, padVertical, padHorizontal);
        card.setBorder(new CompoundBorder(line, padding));
        return card;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, SUCCESS, SUCCESS_HOVER, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER, DANGER_HOVER, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(TEXT_DARK);
        btn.setBackground(new Color(226, 232, 240));
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(10, 20, 10, 20)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(203, 213, 225));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(226, 232, 240));
            }
        });
        return btn;
    }

    private static JButton createStyledButton(String text, Color base, Color hover, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(fg);
        btn.setBackground(base);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(11, 22, 11, 22));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(base);
            }
        });
        return btn;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_DARK);
        return label;
    }

    public static void configureFrame(JFrame frame, String title, int width, int height) {
        frame.setTitle(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(width, height);
        frame.setMinimumSize(new Dimension(width - 60, height - 60));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG_LIGHT);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "ExamPro - Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
