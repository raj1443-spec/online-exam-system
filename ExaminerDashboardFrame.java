import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Class: ExaminerDashboardFrame
 *
 * Admin/Examiner dashboard listing all submitted student examinations,
 * highlighting pending descriptive evaluations and allowing the examiner
 * to open EvaluationFrame to award marks and finalize results.
 */
public class ExaminerDashboardFrame extends JFrame {

    private final ExamProApp app;
    private final ArrayList<ExamSubmission> submissions;
    private final JTable table;
    private final DefaultTableModel tableModel;

    public ExaminerDashboardFrame(ExamProApp app) {
        this.app = app;
        this.submissions = new ArrayList<>(app.getSubmissions());

        ExamProApp.configureFrame(this, "ExamPro - Examiner Dashboard", 820, 540);
        setLayout(new BorderLayout());

        add(ExamProApp.createHeader(
                "Examiner Dashboard",
                "Review student submissions, grade descriptive answers, and publish final results"
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setBackground(ExamProApp.BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(20, 26, 20, 26));

        // Summary counters
        int totalCount = submissions.size();
        int pendingCount = 0;
        int evaluatedCount = 0;
        for (ExamSubmission sub : submissions) {
            if (sub.isEvaluated()) {
                evaluatedCount++;
            } else {
                pendingCount++;
            }
        }

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setBackground(ExamProApp.BG_LIGHT);
        statsRow.add(createStatCard("Total Submissions", String.valueOf(totalCount), ExamProApp.PRIMARY));
        statsRow.add(createStatCard("Pending Evaluation", String.valueOf(pendingCount), new Color(180, 83, 9)));
        statsRow.add(createStatCard("Evaluated", String.valueOf(evaluatedCount), ExamProApp.SUCCESS));
        wrapper.add(statsRow, BorderLayout.NORTH);

        // Submissions Table
        String[] columns = {
            "Student ID", "Student Name", "MCQ Marks (Auto)",
            "Descriptive Marks", "Total Marks", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (ExamSubmission sub : submissions) {
            String mcqStr = String.format("%.2f / %.2f", sub.getMcqMarks(), sub.getMcqMaxMarks());
            String descStr = sub.isEvaluated()
                    ? String.format("%.2f / %.2f", sub.getDescriptiveMarks(), sub.getDescriptiveMaxMarks())
                    : "Pending";
            String totalStr = sub.isEvaluated()
                    ? String.format("%.2f / %.2f", sub.getResult().getObtainedMarks(), sub.getResult().getTotalMarks())
                    : "Pending";
            String statusStr = sub.isEvaluated()
                    ? "Evaluated (" + (sub.getResult().isPassed() ? "PASS" : "FAIL") + ")"
                    : "Pending Evaluation";

            tableModel.addRow(new Object[]{
                sub.getStudent().getStudentId(),
                sub.getStudent().getName(),
                mcqStr,
                descStr,
                totalStr,
                statusStr
            });
        }

        table = new JTable(tableModel);
        table.setFont(ExamProApp.FONT_BODY);
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(ExamProApp.FONT_LABEL);
        table.getTableHeader().setBackground(new Color(226, 232, 240));
        table.getTableHeader().setForeground(ExamProApp.TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);

        // Color-code the Status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean selected,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, selected, focus, row, col);
                String text = val == null ? "" : val.toString();
                if (!selected) {
                    if (text.startsWith("Pending")) {
                        c.setForeground(new Color(180, 83, 9));
                    } else if (text.contains("PASS")) {
                        c.setForeground(ExamProApp.SUCCESS);
                    } else {
                        c.setForeground(ExamProApp.DANGER);
                    }
                }
                setFont(ExamProApp.FONT_LABEL);
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(ExamProApp.BORDER_COLOR, 1, true));
        scrollPane.getViewport().setBackground(ExamProApp.CARD_BG);

        if (submissions.isEmpty()) {
            JPanel emptyCard = ExamProApp.createCardPanel(32, 24);
            emptyCard.setLayout(new GridBagLayout());
            JLabel emptyLbl = new JLabel(
                    "<html><div style='text-align:center;'>"
                            + "<b>No examination submissions yet.</b><br/>"
                            + "Once students submit their exams, their descriptive answers will appear here for evaluation."
                            + "</div></html>"
            );
            emptyLbl.setFont(ExamProApp.FONT_BODY);
            emptyLbl.setForeground(ExamProApp.TEXT_MUTED);
            emptyCard.add(emptyLbl);
            wrapper.add(emptyCard, BorderLayout.CENTER);
        } else {
            wrapper.add(scrollPane, BorderLayout.CENTER);
        }

        // Bottom Actions Bar
        JPanel actionsPanel = new JPanel(new BorderLayout());
        actionsPanel.setBackground(ExamProApp.BG_LIGHT);

        JPanel leftBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBtns.setBackground(ExamProApp.BG_LIGHT);
        JButton logoutBtn = ExamProApp.createSecondaryButton("Logout");
        logoutBtn.addActionListener(e -> {
            app.logout();
            new WelcomeFrame(app).setVisible(true);
            dispose();
        });
        leftBtns.add(logoutBtn);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setBackground(ExamProApp.BG_LIGHT);
        JButton evaluateBtn = ExamProApp.createPrimaryButton("Evaluate Selected Submission");
        evaluateBtn.setEnabled(!submissions.isEmpty());
        evaluateBtn.addActionListener(e -> handleEvaluateSelected());

        JButton viewResultBtn = ExamProApp.createSuccessButton("View Final Result");
        viewResultBtn.setEnabled(!submissions.isEmpty());
        viewResultBtn.addActionListener(e -> handleViewSelectedResult());

        rightBtns.add(viewResultBtn);
        rightBtns.add(evaluateBtn);

        actionsPanel.add(leftBtns, BorderLayout.WEST);
        actionsPanel.add(rightBtns, BorderLayout.EAST);

        wrapper.add(actionsPanel, BorderLayout.SOUTH);
        add(wrapper, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String label, String value, Color accent) {
        JPanel card = ExamProApp.createCardPanel(14, 18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(label);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(ExamProApp.TEXT_MUTED);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLbl.setForeground(accent);
        valLbl.setBorder(new EmptyBorder(4, 0, 0, 0));
        valLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLbl);
        card.add(valLbl);
        return card;
    }

    private void handleEvaluateSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ExamProApp.showInfo(this, "Select Submission",
                    "Please select a student submission from the table to evaluate.");
            return;
        }
        ExamSubmission selected = submissions.get(row);
        new EvaluationFrame(app, selected).setVisible(true);
        dispose();
    }

    private void handleViewSelectedResult() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ExamProApp.showInfo(this, "Select Submission",
                    "Please select a student submission from the table.");
            return;
        }
        ExamSubmission selected = submissions.get(row);
        if (!selected.isEvaluated() || selected.getResult() == null) {
            ExamProApp.showInfo(this, "Evaluation Pending",
                    "Descriptive answers for " + selected.getStudent().getName()
                            + " have not been evaluated yet.\nClick 'Evaluate Selected Submission' first.");
            return;
        }
        new ResultFrame(app, selected.getResult()).setVisible(true);
        dispose();
    }
}
