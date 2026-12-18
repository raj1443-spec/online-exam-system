import java.util.ArrayList;

/**
 * Class: ExamSubmission
 * OOP Concepts: CLASSES & OBJECTS, ENCAPSULATION
 *
 * Stores a student's submitted examination attempt, automatically calculated
 * MCQ marks, evaluation status (pending vs. evaluated), examiner-awarded
 * descriptive scores, and the final Result object.
 */
public class ExamSubmission {

    private final Student student;
    private final String examTitle;
    private final ArrayList<String> studentAnswers;
    private final double mcqMarks;
    private final double mcqMaxMarks;
    private final double descriptiveMaxMarks;
    private final ArrayList<Double> descriptiveScores;
    private double descriptiveMarks;
    private boolean evaluated;
    private Result result;

    /**
     * Creates a new pending ExamSubmission right after a student submits an exam.
     *
     * @param student             Candidate who submitted the exam.
     * @param examTitle           Title of the examination.
     * @param studentAnswers      Copy of student's answers aligned with exam questions.
     * @param mcqMarks            Automatically evaluated MCQ marks.
     * @param mcqMaxMarks         Total possible MCQ marks.
     * @param descriptiveMaxMarks Total possible descriptive marks.
     */
    public ExamSubmission(Student student, String examTitle, ArrayList<String> studentAnswers,
                          double mcqMarks, double mcqMaxMarks, double descriptiveMaxMarks) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (examTitle == null || examTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam title cannot be empty.");
        }
        if (studentAnswers == null) {
            throw new IllegalArgumentException("Student answers cannot be null.");
        }
        this.student = student;
        this.examTitle = examTitle.trim();
        this.studentAnswers = new ArrayList<>(studentAnswers);
        this.mcqMarks = mcqMarks;
        this.mcqMaxMarks = mcqMaxMarks;
        this.descriptiveMaxMarks = descriptiveMaxMarks;
        this.descriptiveScores = new ArrayList<>();
        this.descriptiveMarks = 0.0;
        this.evaluated = false;
        this.result = null;
    }

    public Student getStudent() {
        return student;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public ArrayList<String> getStudentAnswers() {
        return new ArrayList<>(studentAnswers);
    }

    public double getMcqMarks() {
        return mcqMarks;
    }

    public double getMcqMaxMarks() {
        return mcqMaxMarks;
    }

    public double getDescriptiveMaxMarks() {
        return descriptiveMaxMarks;
    }

    public ArrayList<Double> getDescriptiveScores() {
        return new ArrayList<>(descriptiveScores);
    }

    public double getDescriptiveMarks() {
        return descriptiveMarks;
    }

    public boolean isEvaluated() {
        return evaluated;
    }

    public Result getResult() {
        return result;
    }

    /**
     * Records examiner-evaluated descriptive scores and final Result.
     *
     * @param scores           Per-question descriptive marks awarded by the examiner.
     * @param descriptiveMarks Sum of descriptive marks awarded.
     * @param result           Calculated final Result object.
     */
    public void completeEvaluation(ArrayList<Double> scores, double descriptiveMarks, Result result) {
        if (result == null) {
            throw new IllegalArgumentException("Result cannot be null.");
        }
        if (descriptiveMarks < 0 || descriptiveMarks > descriptiveMaxMarks) {
            throw new IllegalArgumentException(
                    "Descriptive marks must be between 0 and " + descriptiveMaxMarks + ".");
        }
        this.descriptiveScores.clear();
        if (scores != null) {
            this.descriptiveScores.addAll(scores);
        }
        this.descriptiveMarks = descriptiveMarks;
        this.result = result;
        this.evaluated = true;
    }
}
