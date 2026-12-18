import java.util.Scanner;

/**
 * Interface: Evaluation
 * OOP Concept: INTERFACE & ABSTRACTION
 *
 * Defines the contract for evaluating examination questions.
 * Any class implementing this interface (directly or via a parent class)
 * must define how an answer is evaluated and what type of evaluation it uses.
 */
public interface Evaluation {

    /**
     * Evaluates a student's answer and returns the marks awarded.
     *
     * @param studentAnswer The answer submitted by the student.
     * @param scanner       Scanner object for examiner input during manual evaluation.
     * @return Marks obtained for the question.
     */
    double evaluate(String studentAnswer, Scanner scanner);

    /**
     * UI-independent evaluation method used by GUI workflows.
     *
     * @param studentAnswer The answer submitted by the student.
     * @return Marks obtained for the question.
     */
    double evaluate(String studentAnswer);

    /**
     * Returns a short description of the evaluation strategy
     * (e.g., automatic vs. manual examiner-based).
     *
     * @return Evaluation type label.
     */
    String getEvaluationType();
}
