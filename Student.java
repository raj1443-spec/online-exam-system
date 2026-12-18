import java.util.ArrayList;
import java.util.Scanner;

/**
 * Class: Student
 * OOP Concepts: CLASSES & OBJECTS, ENCAPSULATION
 *
 * Represents a registered student and provides registration and login
 * operations using an ArrayList<Student>.
 */
public class Student {

    // Encapsulation: private fields protect student data and password
    private String studentId;
    private String name;
    private String email;
    private String password;

    /**
     * Constructor to create a new Student object.
     *
     * @param studentId Unique student ID (e.g., S101).
     * @param name      Full name of the student.
     * @param email     Email address.
     * @param password  Account password.
     */
    public Student(String studentId, String name, String email, String password) {
        setStudentId(studentId);
        setName(name);
        setEmail(email);
        setPassword(password);
    }

    // Getters and Setters with validation (Encapsulation)

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        this.studentId = studentId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = email.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        this.password = password;
    }

    /**
     * Checks whether the provided password matches this student's password.
     */
    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    /**
     * Registers a new student and adds the object to the students ArrayList.
     *
     * @param students List storing all registered students.
     * @param scanner  Scanner for reading user input.
     * @return The newly created Student object, or null if registration fails.
     */
    public static Student registerStudent(ArrayList<Student> students, Scanner scanner) {
        System.out.println("\n--- Student Registration ---");

        System.out.print("Enter Student ID (e.g., S101): ");
        String id = scanner.nextLine().trim();

        // Check for duplicate student ID (case-insensitive)
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(id)) {
                System.out.println("Registration failed: Student ID '" + id + "' is already registered.");
                return null;
            }
        }

        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter Email Address: ");
        String email = scanner.nextLine().trim();

        System.out.print("Create Password (min 4 characters): ");
        String password = scanner.nextLine();

        try {
            Student newStudent = new Student(id, name, email, password);
            students.add(newStudent);
            System.out.println("Registration successful! Welcome, " + newStudent.getName() + ".");
            return newStudent;
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
            return null;
        }
    }

    /**
     * Authenticates an existing student from the students ArrayList.
     *
     * @param students List of registered students.
     * @param scanner  Scanner for reading credentials.
     * @return The logged-in Student object, or null if authentication fails.
     */
    public static Student loginStudent(ArrayList<Student> students, Scanner scanner) {
        System.out.println("\n--- Student Login ---");

        if (students.isEmpty()) {
            System.out.println("No students registered yet. Please register first.");
            return null;
        }

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(id)) {
                if (s.verifyPassword(password)) {
                    System.out.println("Login successful! Logged in as " + s.getName()
                            + " (" + s.getStudentId() + ").");
                    return s;
                } else {
                    System.out.println("Login failed: Incorrect password.");
                    return null;
                }
            }
        }

        System.out.println("Login failed: Student ID '" + id + "' not found.");
        return null;
    }

    /**
     * GUI-friendly student registration overload (no Scanner / console prompts).
     *
     * @param students List storing all registered students.
     * @param id       Unique student ID.
     * @param name     Full name of the student.
     * @param email    Email address.
     * @param password Password (min 4 characters).
     * @return The newly registered Student object.
     * @throws IllegalArgumentException if ID is duplicate or any field is invalid.
     */
    public static Student registerStudent(ArrayList<Student> students, String id,
                                          String name, String email, String password) {
        String cleanId = (id == null) ? "" : id.trim();
        if (cleanId.isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(cleanId)) {
                throw new IllegalArgumentException("Student ID '" + cleanId + "' is already registered.");
            }
        }
        Student newStudent = new Student(cleanId, name, email, password);
        students.add(newStudent);
        return newStudent;
    }

    /**
     * GUI-friendly student login overload (no Scanner / console prompts).
     *
     * @param students List of registered students.
     * @param id       Student ID.
     * @param password Account password.
     * @return Authenticated Student object.
     * @throws IllegalArgumentException if no students exist, ID is not found, or password is wrong.
     */
    public static Student loginStudent(ArrayList<Student> students, String id, String password) {
        if (students.isEmpty()) {
            throw new IllegalArgumentException("No students registered yet. Please register first.");
        }
        String cleanId = (id == null) ? "" : id.trim();
        if (cleanId.isEmpty()) {
            throw new IllegalArgumentException("Please enter your Student ID.");
        }
        for (Student s : students) {
            if (s.getStudentId().equalsIgnoreCase(cleanId)) {
                if (s.verifyPassword(password)) {
                    return s;
                }
                throw new IllegalArgumentException("Incorrect password. Please try again.");
            }
        }
        throw new IllegalArgumentException("Student ID '" + cleanId + "' not found.");
    }

    @Override
    public String toString() {
        return name + " (ID: " + studentId + ", Email: " + email + ")";
    }
}
