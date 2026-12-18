import java.util.Scanner;

/**
 * Abstract Class: Question
 * OOP Concepts: ABSTRACTION, ENCAPSULATION, INTERFACE IMPLEMENTATION
 *
 * Acts as the abstract parent class for all question types in ExamPro.
 * It holds shared properties (ID, text, maximum marks) with private access
 * and enforces a common structure for subclasses to display and evaluate questions.
 */
public abstract class Question implements Evaluation {

    // Encapsulation: private fields restrict direct external modification
    private int questionId;
    private String questionText;
    private double maxMarks;

    /**
     * Constructor to initialize common question properties.
     *
     * @param questionId   Unique numeric identifier for the question.
     * @param questionText The question prompt text.
     * @param maxMarks     Maximum marks awarded for a fully correct answer.
     */
    public Question(int questionId, String questionText, double maxMarks) {
        setQuestionId(questionId);
        setQuestionText(questionText);
        setMaxMarks(maxMarks);
    }

    // Getters and Setters with validation (Encapsulation)

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        if (questionId <= 0) {
            throw new IllegalArgumentException("Question ID must be a positive integer.");
        }
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        if (questionText == null || questionText.trim().isEmpty()) {
            throw new IllegalArgumentException("Question text cannot be empty.");
        }
        this.questionText = questionText.trim();
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(double maxMarks) {
        if (maxMarks <= 0) {
            throw new IllegalArgumentException("Maximum marks must be greater than zero.");
        }
        this.maxMarks = maxMarks;
    }

    /**
     * Concrete helper method shared by all subclasses.
     * Calls getEvaluationType(), demonstrating runtime polymorphism.
     */
    public void displayHeader() {
        System.out.println("\nQ" + questionId + ". " + questionText
                + " [" + maxMarks + " Marks | " + getEvaluationType() + "]");
    }

    /**
     * Abstract method that subclasses must override to display
     * their specific question format.
     */
    public abstract void displayQuestion();

    /**
     * Redeclared from Evaluation interface so subclasses are forced
     * to provide their own evaluation implementation.
     */
    @Override
    public abstract double evaluate(String studentAnswer, Scanner scanner);

    /**
     * UI-independent evaluation contract implemented by subclasses.
     */
    @Override
    public abstract double evaluate(String studentAnswer);
}
