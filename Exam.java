import java.util.ArrayList;
import java.util.Scanner;

/**
 * Class: Exam
 * OOP Concepts: RUNTIME POLYMORPHISM, ABSTRACTION, ENCAPSULATION, COLLECTIONS
 *
 * Manages a collection of Question objects (both MCQQuestion and DescriptiveQuestion)
 * stored inside an ArrayList<Question>, conducts the examination, triggers
 * polymorphic evaluation, and produces a Result object.
 */
public class Exam {

    private String examTitle;
    // Polymorphism: ArrayList holds parent type Question references
    // that point to MCQQuestion and DescriptiveQuestion objects at runtime.
    private ArrayList<Question> questions;

    /**
     * Constructor to create an Exam with a given title.
     *
     * @param examTitle Title of the examination.
     */
    public Exam(String examTitle) {
        setExamTitle(examTitle);
        this.questions = new ArrayList<>();
    }

    // Getters and Setters (Encapsulation)

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        if (examTitle == null || examTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam title cannot be empty.");
        }
        this.examTitle = examTitle.trim();
    }

    public ArrayList<Question> getQuestions() {
        return new ArrayList<>(questions);
    }

    /**
     * Adds any subclass of Question (MCQQuestion or DescriptiveQuestion) to the exam.
     */
    public void addQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null.");
        }
        questions.add(question);
    }

    /**
     * Loads a sample set of Java OOP examination questions (4 MCQs + 2 Descriptive).
     * Total Marks = (4 * 2) + (2 * 6) = 20 marks.
     */
    public void loadDefaultQuestions() {
        questions.clear();

        // 4 Multiple-Choice Questions (2 marks each = 8 marks)
        addQuestion(new MCQQuestion(
                1,
                "Which OOP concept allows hiding internal data using private fields and public getters/setters?",
                new String[]{"Inheritance", "Encapsulation", "Polymorphism", "Overloading"},
                'B',
                2.0
        ));

        addQuestion(new MCQQuestion(
                2,
                "Which keyword is used in Java to inherit a class from another class?",
                new String[]{"implements", "super", "extends", "import"},
                'C',
                2.0
        ));

        addQuestion(new MCQQuestion(
                3,
                "Can an abstract class in Java be instantiated directly using the 'new' keyword?",
                new String[]{"Yes, always", "No, never", "Only inside main()", "Only with static methods"},
                'B',
                2.0
        ));

        addQuestion(new MCQQuestion(
                4,
                "Which feature enables a parent class reference to invoke an overridden subclass method at runtime?",
                new String[]{"Dynamic Method Dispatch (Runtime Polymorphism)", "Constructor Chaining", "Type Casting", "Package Visibility"},
                'A',
                2.0
        ));

        // 2 Descriptive Questions (6 marks each = 12 marks)
        addQuestion(new DescriptiveQuestion(
                5,
                "Explain the difference between an abstract class and an interface in Java.",
                "Abstract class can have constructors, instance variables, and concrete/abstract methods; a class extends one abstract class. Interface defines a contract (abstract methods, constants, default/static methods); a class can implement multiple interfaces.",
                6.0
        ));

        addQuestion(new DescriptiveQuestion(
                6,
                "What is method overriding? Give a real-world example of how it enables polymorphism.",
                "Method overriding occurs when a subclass provides its own implementation of a method declared in its parent class with the same signature. Example: Question.evaluate() overridden by MCQQuestion (auto-graded) and DescriptiveQuestion (manually graded).",
                6.0
        ));
    }

    /**
     * Calculates the sum of maximum marks across all questions.
     */
    public double getTotalMarks() {
        double total = 0.0;
        for (Question q : questions) {
            total += q.getMaxMarks();
        }
        return total;
    }

    /**
     * Displays all questions in the exam polymorphically.
     */
    public void displayAllQuestions() {
        for (Question q : questions) {
            q.displayQuestion();
        }
    }

    /**
     * Calculates the total maximum marks for all MCQ questions.
     */
    public double getMcqMaxMarks() {
        double total = 0.0;
        for (Question q : questions) {
            if (q instanceof MCQQuestion) {
                total += q.getMaxMarks();
            }
        }
        return total;
    }

    /**
     * Calculates the total maximum marks for all descriptive questions.
     */
    public double getDescriptiveMaxMarks() {
        double total = 0.0;
        for (Question q : questions) {
            if (q instanceof DescriptiveQuestion) {
                total += q.getMaxMarks();
            }
        }
        return total;
    }

    /**
     * Automatically evaluates only the MCQ questions via their Evaluation interface reference.
     *
     * @param studentAnswers Answers aligned by index with getQuestions().
     * @return Total MCQ marks earned.
     */
    public double evaluateMcqMarks(ArrayList<String> studentAnswers) {
        if (studentAnswers == null || studentAnswers.size() != questions.size()) {
            throw new IllegalArgumentException("Answer count does not match question count.");
        }
        double mcqTotal = 0.0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            if (q instanceof MCQQuestion) {
                Evaluation evaluator = q;
                mcqTotal += evaluator.evaluate(studentAnswers.get(i));
            }
        }
        return mcqTotal;
    }

    /**
     * Checks whether this exam contains any descriptive questions requiring manual evaluation.
     */
    public boolean hasDescriptiveQuestions() {
        for (Question q : questions) {
            if (q instanceof DescriptiveQuestion) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resets evaluation state on all descriptive questions before a new attempt.
     */
    public void resetEvaluations() {
        for (Question q : questions) {
            if (q instanceof DescriptiveQuestion) {
                ((DescriptiveQuestion) q).resetEvaluation();
            }
        }
    }

    /**
     * GUI-ready polymorphic evaluation method.
     * Evaluates every question through its Evaluation interface reference
     * (automatic grading for MCQs and examiner-recorded marks for Descriptive).
     *
     * @param student        Candidate who attempted the exam.
     * @param studentAnswers Answers aligned by index with getQuestions().
     * @return Calculated Result object.
     */
    public Result evaluateAnswers(Student student, ArrayList<String> studentAnswers) {
        if (questions.isEmpty()) {
            throw new IllegalStateException("No questions available in this examination.");
        }
        if (studentAnswers == null || studentAnswers.size() != questions.size()) {
            throw new IllegalArgumentException("Answer count does not match question count.");
        }

        double mcqMarks = 0.0;
        double descriptiveMarks = 0.0;
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            Evaluation evaluator = q;
            double score = evaluator.evaluate(studentAnswers.get(i));
            if (q instanceof MCQQuestion) {
                mcqMarks += score;
            } else {
                descriptiveMarks += score;
            }
        }

        return new Result(student, examTitle,
                mcqMarks, getMcqMaxMarks(),
                descriptiveMarks, getDescriptiveMaxMarks());
    }

    /**
     * Runs the complete examination flow for the logged-in student:
     * 1. Displays each question and collects the student's answer.
     * 2. Evaluates all answers using runtime polymorphism (Evaluation interface).
     * 3. Calculates and returns the final Result object.
     *
     * @param student Currently logged-in student.
     * @param scanner Scanner for console input.
     * @return Result object containing marks, percentage, grade, and pass/fail status.
     */
    public Result startExam(Student student, Scanner scanner) {
        if (questions.isEmpty()) {
            System.out.println("No questions available in this examination.");
            return null;
        }

        double totalMarks = getTotalMarks();
        System.out.println("\n===========================================");
        System.out.println("   " + examTitle);
        System.out.println("===========================================");
        System.out.println("Candidate      : " + student.getName() + " (" + student.getStudentId() + ")");
        System.out.println("Total Questions: " + questions.size());
        System.out.printf("Total Marks    : %.2f%n", totalMarks);
        System.out.println("Instructions   : For MCQs enter A, B, C, or D (or press Enter to skip).");
        System.out.println("                 For Descriptive questions, type your answer and press Enter.");
        System.out.println("===========================================");

        ArrayList<String> studentAnswers = new ArrayList<>();

        // Phase 1: Display questions and collect answers
        for (Question question : questions) {
            // Runtime Polymorphism: calls MCQQuestion.displayQuestion() or DescriptiveQuestion.displayQuestion()
            question.displayQuestion();

            if (question instanceof MCQQuestion) {
                while (true) {
                    System.out.print("Your Answer (A/B/C/D or Enter to skip): ");
                    String input = scanner.nextLine().trim().toUpperCase();
                    if (input.isEmpty()) {
                        studentAnswers.add("");
                        break;
                    }
                    if (input.length() == 1 && input.charAt(0) >= 'A' && input.charAt(0) <= 'D') {
                        studentAnswers.add(input);
                        break;
                    }
                    System.out.println("Invalid option! Please enter A, B, C, or D.");
                }
            } else {
                System.out.print("Your Answer: ");
                String input = scanner.nextLine();
                studentAnswers.add(input);
            }
        }

        // Phase 2: Evaluate all answers via the Evaluation interface reference
        System.out.println("\n===========================================");
        System.out.println("            EVALUATION PHASE");
        System.out.println("===========================================");
        double obtainedMarks = 0.0;

        for (int i = 0; i < questions.size(); i++) {
            // Interface reference + Runtime Polymorphism:
            // JVM decides at runtime whether to invoke MCQQuestion.evaluate()
            // or DescriptiveQuestion.evaluate().
            Evaluation evaluator = questions.get(i);
            obtainedMarks += evaluator.evaluate(studentAnswers.get(i), scanner);
        }

        Result result = new Result(student, examTitle, obtainedMarks, totalMarks);
        System.out.println("\nExamination submitted and evaluated successfully!");
        System.out.println("Select option 4 from the menu to view your complete result.");
        return result;
    }
}
