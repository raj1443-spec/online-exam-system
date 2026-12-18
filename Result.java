/**
 * Class: Result
 * OOP Concepts: CLASSES & OBJECTS, ENCAPSULATION
 *
 * Calculates and stores a student's examination marks, percentage,
 * grade, and pass/fail status.
 */
public class Result {

    private static final double PASS_PERCENTAGE = 40.0;

    // Encapsulation: private fields keep calculated metrics consistent
    private Student student;
    private String examTitle;
    private double obtainedMarks;
    private double totalMarks;
    private double percentage;
    private boolean passed;
    private String grade;
    private double mcqMarks;
    private double mcqMaxMarks;
    private double descriptiveMarks;
    private double descriptiveMaxMarks;
    private boolean hasBreakdown;

    /**
     * Constructor initializing the result and automatically computing metrics.
     *
     * @param student       The student who took the exam.
     * @param examTitle     Title of the examination.
     * @param obtainedMarks Total marks scored by the student.
     * @param totalMarks    Maximum possible marks for the exam.
     */
    public Result(Student student, String examTitle, double obtainedMarks, double totalMarks) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (examTitle == null || examTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam title cannot be empty.");
        }
        if (totalMarks <= 0) {
            throw new IllegalArgumentException("Total marks must be greater than zero.");
        }
        if (obtainedMarks < 0 || obtainedMarks > totalMarks) {
            throw new IllegalArgumentException(
                    "Obtained marks must be between 0 and " + totalMarks + ".");
        }

        this.student = student;
        this.examTitle = examTitle.trim();
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
        this.hasBreakdown = false;
        calculateResult();
    }

    /**
     * Overloaded constructor storing MCQ and descriptive mark breakdown
     * alongside the overall total.
     */
    public Result(Student student, String examTitle,
                  double mcqMarks, double mcqMaxMarks,
                  double descriptiveMarks, double descriptiveMaxMarks) {
        this(student, examTitle, mcqMarks + descriptiveMarks, mcqMaxMarks + descriptiveMaxMarks);
        if (mcqMarks < 0 || mcqMarks > mcqMaxMarks) {
            throw new IllegalArgumentException("MCQ marks must be between 0 and " + mcqMaxMarks + ".");
        }
        if (descriptiveMarks < 0 || descriptiveMarks > descriptiveMaxMarks) {
            throw new IllegalArgumentException(
                    "Descriptive marks must be between 0 and " + descriptiveMaxMarks + ".");
        }
        this.mcqMarks = mcqMarks;
        this.mcqMaxMarks = mcqMaxMarks;
        this.descriptiveMarks = descriptiveMarks;
        this.descriptiveMaxMarks = descriptiveMaxMarks;
        this.hasBreakdown = true;
    }

    // Getters and Setters (Encapsulation)

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        this.student = student;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        if (examTitle == null || examTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam title cannot be empty.");
        }
        this.examTitle = examTitle.trim();
    }

    public double getObtainedMarks() {
        return obtainedMarks;
    }

    public void setObtainedMarks(double obtainedMarks) {
        if (obtainedMarks < 0 || obtainedMarks > totalMarks) {
            throw new IllegalArgumentException(
                    "Obtained marks must be between 0 and " + totalMarks + ".");
        }
        this.obtainedMarks = obtainedMarks;
        calculateResult();
    }

    public double getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(double totalMarks) {
        if (totalMarks <= 0) {
            throw new IllegalArgumentException("Total marks must be greater than zero.");
        }
        if (this.obtainedMarks > totalMarks) {
            throw new IllegalArgumentException("Total marks cannot be less than obtained marks.");
        }
        this.totalMarks = totalMarks;
        calculateResult();
    }

    public double getPercentage() {
        return percentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getGrade() {
        return grade;
    }

    public double getMcqMarks() {
        return mcqMarks;
    }

    public double getMcqMaxMarks() {
        return mcqMaxMarks;
    }

    public double getDescriptiveMarks() {
        return descriptiveMarks;
    }

    public double getDescriptiveMaxMarks() {
        return descriptiveMaxMarks;
    }

    public boolean hasBreakdown() {
        return hasBreakdown;
    }

    /**
     * Calculates percentage, pass/fail status, and letter grade.
     */
    public void calculateResult() {
        this.percentage = (obtainedMarks / totalMarks) * 100.0;
        this.passed = this.percentage >= PASS_PERCENTAGE;

        if (percentage >= 90) {
            this.grade = "A+";
        } else if (percentage >= 80) {
            this.grade = "A";
        } else if (percentage >= 70) {
            this.grade = "B";
        } else if (percentage >= 60) {
            this.grade = "C";
        } else if (percentage >= PASS_PERCENTAGE) {
            this.grade = "D";
        } else {
            this.grade = "F";
        }
    }

    /**
     * Displays a formatted examination result report card.
     */
    public void displayResult() {
        System.out.println("\n===========================================");
        System.out.println("            EXAMINATION RESULT");
        System.out.println("===========================================");
        System.out.println("Exam Title     : " + examTitle);
        System.out.println("Student Name   : " + student.getName());
        System.out.println("Student ID     : " + student.getStudentId());
        System.out.println("Email          : " + student.getEmail());
        System.out.println("-------------------------------------------");
        if (hasBreakdown) {
            System.out.printf("MCQ Marks      : %.2f / %.2f%n", mcqMarks, mcqMaxMarks);
            System.out.printf("Descriptive    : %.2f / %.2f%n", descriptiveMarks, descriptiveMaxMarks);
        }
        System.out.printf("Marks Obtained : %.2f / %.2f%n", obtainedMarks, totalMarks);
        System.out.printf("Percentage     : %.2f%%%n", percentage);
        System.out.println("Grade          : " + grade);
        System.out.println("Status         : " + (passed ? "PASS" : "FAIL"));
        System.out.println("===========================================");
    }
}
