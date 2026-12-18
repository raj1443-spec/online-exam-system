import java.util.Scanner;

/**
 * Class: DescriptiveQuestion
 * OOP Concepts: INHERITANCE, METHOD OVERRIDING, POLYMORPHISM, ENCAPSULATION
 *
 * Extends the abstract Question class to represent a descriptive/subjective
 * question that is manually evaluated by an examiner.
 */
public class DescriptiveQuestion extends Question {

    // Encapsulation: private fields storing guideline answer and evaluation state
    private String modelAnswer;
    private double awardedMarks;
    private boolean evaluated;

    /**
     * Constructor initializing parent Question fields and descriptive fields.
     *
     * @param questionId   Unique question ID.
     * @param questionText Question prompt.
     * @param modelAnswer  Reference/key points shown to the examiner during grading.
     * @param maxMarks     Maximum marks allowed for this question.
     */
    public DescriptiveQuestion(int questionId, String questionText,
                               String modelAnswer, double maxMarks) {
        super(questionId, questionText, maxMarks);
        setModelAnswer(modelAnswer);
        this.awardedMarks = 0.0;
        this.evaluated = false;
    }

    public String getModelAnswer() {
        return modelAnswer;
    }

    public void setModelAnswer(String modelAnswer) {
        if (modelAnswer == null || modelAnswer.trim().isEmpty()) {
            throw new IllegalArgumentException("Model answer cannot be empty.");
        }
        this.modelAnswer = modelAnswer.trim();
    }

    public double getAwardedMarks() {
        return awardedMarks;
    }

    public void setAwardedMarks(double awardedMarks) {
        if (awardedMarks < 0 || awardedMarks > getMaxMarks()) {
            throw new IllegalArgumentException(
                    "Awarded marks must be between 0 and " + getMaxMarks() + ".");
        }
        this.awardedMarks = awardedMarks;
        this.evaluated = true;
    }

    public boolean isEvaluated() {
        return evaluated;
    }

    /**
     * Resets evaluation state before a fresh examination attempt.
     */
    public void resetEvaluation() {
        this.awardedMarks = 0.0;
        this.evaluated = false;
    }

    /**
     * Method Overriding: Displays descriptive question prompt.
     */
    @Override
    public void displayQuestion() {
        displayHeader();
        System.out.println("   (Write a descriptive answer in your own words.)");
    }

    /**
     * Method Overriding: Identifies manual evaluation strategy.
     */
    @Override
    public String getEvaluationType() {
        return "Manual Examiner Evaluation";
    }

    /**
     * Method Overriding & Runtime Polymorphism (GUI-ready):
     * Returns examiner-awarded marks stored via setAwardedMarks(),
     * or 0.0 when no answer was provided or not yet evaluated.
     */
    @Override
    public double evaluate(String studentAnswer) {
        if (studentAnswer == null || studentAnswer.trim().isEmpty() || !evaluated) {
            return 0.0;
        }
        return awardedMarks;
    }

    /**
     * Method Overriding & Runtime Polymorphism:
     * Prompts the examiner to review the student's written answer and award marks.
     * Includes exception handling for invalid numeric entries.
     */
    @Override
    public double evaluate(String studentAnswer, Scanner scanner) {
        System.out.println("\n--- Examiner Evaluation for Q" + getQuestionId() + " ---");
        System.out.println("Question      : " + getQuestionText());
        System.out.println("Model Answer  : " + modelAnswer);
        System.out.println("Student Answer: "
                + (studentAnswer == null || studentAnswer.trim().isEmpty()
                ? "(No answer submitted)" : studentAnswer.trim()));

        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            System.out.println("No answer submitted. Automatically awarding 0.0 / " + getMaxMarks());
            setAwardedMarks(0.0);
            return 0.0;
        }

        while (true) {
            System.out.print("Enter marks to award (0 to " + getMaxMarks() + "): ");
            String input = scanner.nextLine().trim();
            try {
                double marks = Double.parseDouble(input);
                if (marks < 0 || marks > getMaxMarks()) {
                    System.out.println("Invalid range! Please enter a value between 0 and "
                            + getMaxMarks() + ".");
                    continue;
                }
                setAwardedMarks(marks);
                System.out.println("Recorded Q" + getQuestionId() + " [Descriptive]: "
                        + awardedMarks + " / " + getMaxMarks());
                return awardedMarks;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number! Please enter a valid numeric score.");
            }
        }
    }
}
