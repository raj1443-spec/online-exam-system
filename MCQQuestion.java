import java.util.Scanner;

/**
 * Class: MCQQuestion
 * OOP Concepts: INHERITANCE, METHOD OVERRIDING, POLYMORPHISM, ENCAPSULATION
 *
 * Extends the abstract Question class to represent a multiple-choice question
 * with four options (A-D) and automatic evaluation.
 */
public class MCQQuestion extends Question {

    // Encapsulation: private fields specific to MCQ questions
    private String[] options;
    private char correctOption;

    /**
     * Constructor initializing both parent Question fields and MCQ-specific fields.
     *
     * @param questionId    Unique question ID.
     * @param questionText  Question prompt.
     * @param options       Array of exactly 4 option strings.
     * @param correctOption Correct choice ('A', 'B', 'C', or 'D').
     * @param maxMarks      Marks for choosing the right option.
     */
    public MCQQuestion(int questionId, String questionText, String[] options,
                       char correctOption, double maxMarks) {
        // Calls the parent class (Question) constructor
        super(questionId, questionText, maxMarks);
        setOptions(options);
        setCorrectOption(correctOption);
    }

    public String[] getOptions() {
        // Return a defensive copy to preserve encapsulation
        return options.clone();
    }

    public void setOptions(String[] options) {
        if (options == null || options.length != 4) {
            throw new IllegalArgumentException("MCQQuestion must have exactly 4 options.");
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i] == null || options[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Option " + (char) ('A' + i) + " cannot be empty.");
            }
        }
        this.options = new String[4];
        for (int i = 0; i < 4; i++) {
            this.options[i] = options[i].trim();
        }
    }

    public char getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(char correctOption) {
        char upper = Character.toUpperCase(correctOption);
        if (upper < 'A' || upper > 'D') {
            throw new IllegalArgumentException("Correct option must be A, B, C, or D.");
        }
        this.correctOption = upper;
    }

    /**
     * Method Overriding: Provides the MCQ-specific display format.
     */
    @Override
    public void displayQuestion() {
        displayHeader();
        for (int i = 0; i < options.length; i++) {
            char label = (char) ('A' + i);
            System.out.println("   " + label + ") " + options[i]);
        }
    }

    /**
     * Method Overriding: Identifies this question's evaluation type.
     */
    @Override
    public String getEvaluationType() {
        return "Automatic Evaluation";
    }

    /**
     * Method Overriding & Runtime Polymorphism:
     * UI-independent automatic evaluation comparing the student's selected option
     * against the correct answer.
     */
    @Override
    public double evaluate(String studentAnswer) {
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            return 0.0;
        }
        char chosen = Character.toUpperCase(studentAnswer.trim().charAt(0));
        return (chosen == correctOption) ? getMaxMarks() : 0.0;
    }

    /**
     * Method Overriding & Runtime Polymorphism:
     * Console evaluation wrapper reusing the core automatic grading logic.
     */
    @Override
    public double evaluate(String studentAnswer, Scanner scanner) {
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            System.out.println("Q" + getQuestionId() + " [MCQ]: No answer provided. Marks: 0.0 / " + getMaxMarks());
            return 0.0;
        }

        double score = evaluate(studentAnswer);
        char chosen = Character.toUpperCase(studentAnswer.trim().charAt(0));
        if (score > 0.0) {
            System.out.println("Q" + getQuestionId() + " [MCQ]: Correct! (Your answer: " + chosen
                    + ") Marks: " + score + " / " + getMaxMarks());
        } else {
            System.out.println("Q" + getQuestionId() + " [MCQ]: Incorrect. (Your answer: " + chosen
                    + ", Correct answer: " + correctOption + ") Marks: 0.0 / " + getMaxMarks());
        }
        return score;
    }
}
