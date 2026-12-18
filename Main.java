import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Class: Main
 * Project: ExamPro - Examination Management System
 *
 * Entry point of the application providing a console-based menu
 * to register students, log in, take the examination, and view results.
 */
public class Main {

    public static void main(String[] args) {
        // Launch Swing GUI by default without requiring terminal interaction.
        // Pass --console to run the original console-based menu.
        if (args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            runConsoleMode();
        } else {
            ExamProGUI.launch();
        }
    }

    /**
     * Original console-based examination interface preserved for backward compatibility.
     */
    public static void runConsoleMode() {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();
        ArrayList<Result> results = new ArrayList<>();
        Student loggedInStudent = null;

        Exam exam = new Exam("Java OOP Fundamentals Examination");
        exam.loadDefaultQuestions();

        System.out.println("Welcome to ExamPro - Examination Management System!");

        boolean running = true;
        while (running) {
            printMenu(loggedInStudent);

            int choice;
            try {
                System.out.print("Enter your choice (1-5): ");
                String input = scanner.nextLine().trim();
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number between 1 and 5.");
                continue;
            } catch (NoSuchElementException e) {
                System.out.println("\nInput stream closed. Exiting ExamPro.");
                break;
            }

            try {
                switch (choice) {
                    case 1:
                        Student.registerStudent(students, scanner);
                        break;

                    case 2:
                        Student student = Student.loginStudent(students, scanner);
                        if (student != null) {
                            loggedInStudent = student;
                        }
                        break;

                    case 3:
                        if (loggedInStudent == null) {
                            System.out.println("Please login first (Option 2) before starting the examination.");
                        } else {
                            Result newResult = exam.startExam(loggedInStudent, scanner);
                            if (newResult != null) {
                                saveOrUpdateResult(results, newResult);
                            }
                        }
                        break;

                    case 4:
                        if (loggedInStudent == null) {
                            System.out.println("Please login first (Option 2) to view your result.");
                        } else {
                            Result result = findResultByStudentId(results, loggedInStudent.getStudentId());
                            if (result == null) {
                                System.out.println("No result found for " + loggedInStudent.getName()
                                        + ". Please complete the examination first (Option 3).");
                            } else {
                                result.displayResult();
                            }
                        }
                        break;

                    case 5:
                        System.out.println("Thank you for using ExamPro. Goodbye!");
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid choice! Please select an option from 1 to 5.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("\nInput stream closed unexpectedly. Exiting ExamPro.");
                running = false;
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }

        scanner.close();
    }

    /**
     * Prints the main console menu.
     */
    private static void printMenu(Student loggedInStudent) {
        System.out.println("\n=========================================");
        System.out.println(" ExamPro - Examination Management System");
        System.out.println("=========================================");
        if (loggedInStudent != null) {
            System.out.println("Logged in: " + loggedInStudent.getName()
                    + " (" + loggedInStudent.getStudentId() + ")");
            System.out.println("-----------------------------------------");
        }
        System.out.println("1. Register Student");
        System.out.println("2. Student Login");
        System.out.println("3. Start Examination");
        System.out.println("4. View Result");
        System.out.println("5. Exit");
        System.out.println("=========================================");
    }

    /**
     * Stores a student's result in the results list, replacing any previous attempt
     * for the same student ID.
     */
    private static void saveOrUpdateResult(ArrayList<Result> results, Result newResult) {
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
     * Searches for a student's latest result by student ID.
     */
    private static Result findResultByStudentId(ArrayList<Result> results, String studentId) {
        for (Result r : results) {
            if (r.getStudent().getStudentId().equalsIgnoreCase(studentId)) {
                return r;
            }
        }
        return null;
    }
}
