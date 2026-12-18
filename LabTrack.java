package refer;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class LabTrack {

    static Scanner sc = new Scanner(System.in);

    static LabTrackManager manager = new LabTrackManager();

    static User currentUser;

    static final String DATA_FILE = "labtrack_data.dat";

    static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

  

    public static void main(String[] args) {

        manager.loadData();

        System.out.println("\n====================================");
        System.out.println("       WELCOME TO LABTRACK");
        System.out.println(" Online Lab Assignment & Assessment");
        System.out.println("====================================");

        while (true) {

            System.out.println("\n1. Login");
            System.out.println("2. Student Registration");
            System.out.println("3. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    login();
                    break;

                case 2:
                    registerStudent();
                    break;

                case 3:
                    manager.saveData();
                    System.out.println("Thank you for using LabTrack!");
                    return;

                default:
                    System.out.println("Invalid choice!");

            }
        }
    }


    static void login() {

        System.out.println("\n---------- LOGIN ----------");

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        currentUser = manager.authenticate(email, password);

        if (currentUser == null) {

            System.out.println("Invalid email or password!");
            return;

        }

        System.out.println("\nLogin Successful!");
        System.out.println(currentUser.displayDashboard());

        if (currentUser instanceof Teacher) {
            teacherMenu();
        } else {
            studentMenu();
        }

        currentUser = null;
    }


    static void registerStudent() {

        System.out.println("\n------ STUDENT REGISTRATION ------");

        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();

        if (manager.emailExists(email)) {
            System.out.println("Email already registered!");
            return;
        }

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        if (password.length() < 6) {
            System.out.println("Password must have at least 6 characters!");
            return;
        }

        System.out.print("Enter Roll Number: ");
        String roll = sc.nextLine().trim();

        System.out.print("Enter Batch: ");
        String batch = sc.nextLine().trim();

        System.out.print("Enter Branch: ");
        String branch = sc.nextLine().trim();

        Student student = new Student(
                manager.generateUserId(),
                name,
                email,
                password,
                roll,
                batch,
                branch
        );

        manager.users.add(student);
        manager.saveData();

        System.out.println("\nRegistration Successful!");
        System.out.println("Your Student ID: " + student.getUserId());
    }

 

    static void teacherMenu() {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       TEACHER DASHBOARD");
            System.out.println("================================");

            System.out.println("1. Create Assignment");
            System.out.println("2. View All Assignments");
            System.out.println("3. View Student Submissions");
            System.out.println("4. Grade Submission");
            System.out.println("5. Batch Marks Summary");
            System.out.println("6. Search Submissions by Student ID");
            System.out.println("7. Search Submissions by Assignment ID");
            System.out.println("8. Logout");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    createAssignment();
                    break;

                case 2:
                    viewAssignments();
                    break;

                case 3:
                    viewAllSubmissions();
                    break;

                case 4:
                    gradeSubmission();
                    break;

                case 5:
                    manager.batchSummary();
                    break;

                case 6:
                    searchByStudent();
                    break;

                case 7:
                    searchByAssignment();
                    break;

                case 8:
                    System.out.println("Teacher logged out.");
                    return;

                default:
                    System.out.println("Invalid choice!");

            }
        }
    }


    static void createAssignment() {

        System.out.println("\n------ CREATE ASSIGNMENT ------");

        System.out.print("Enter Assignment Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Enter Description: ");
        String description = sc.nextLine().trim();

        System.out.println("Enter Deadline (dd-MM-yyyy HH:mm)");

        LocalDateTime deadline;

        try {

            deadline = LocalDateTime.parse(
                    sc.nextLine().trim(), FORMAT
            );

            if (!deadline.isAfter(LocalDateTime.now())) {
                System.out.println("Deadline must be in the future!");
                return;
            }

        } catch (Exception e) {

            System.out.println("Invalid date format!");
            return;

        }

        Assignment assignment = new Assignment(
                manager.generateAssignmentId(),
                title,
                description,
                deadline,
                currentUser.getUserId()
        );

        manager.assignments.add(assignment);
        manager.saveData();

        System.out.println("\nAssignment Created Successfully!");
        System.out.println("Assignment ID: " + assignment.getAssignmentId());
    }


    static void viewAssignments() {

        System.out.println("\n------ ALL ASSIGNMENTS ------");

        if (manager.assignments.isEmpty()) {

            System.out.println("No assignments available.");
            return;

        }

        for (Assignment a : manager.assignments) {

            a.displayAssignment();

        }
    }


    static void studentMenu() {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       STUDENT DASHBOARD");
            System.out.println("================================");

            System.out.println("1. View Assignments");
            System.out.println("2. Submit Assignment");
            System.out.println("3. View My Submissions");
            System.out.println("4. View Marks and Feedback");
            System.out.println("5. Logout");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1:
                    viewAssignments();
                    break;

                case 2:
                    submitAssignment();
                    break;

                case 3:
                    viewMySubmissions();
                    break;

                case 4:
                    viewGrades();
                    break;

                case 5:
                    System.out.println("Student logged out.");
                    return;

                default:
                    System.out.println("Invalid choice!");

            }
        }
    }


    static void submitAssignment() {

        System.out.println("\n------ SUBMIT ASSIGNMENT ------");

        if (manager.assignments.isEmpty()) {

            System.out.println("No assignments available.");
            return;

        }

        viewAssignments();

        int id = readInt("Enter Assignment ID: ");

        Assignment assignment =
                manager.findAssignment(id);

        if (assignment == null) {

            System.out.println("Assignment not found!");
            return;

        }

        if (manager.findSubmission(
                id, currentUser.getUserId()) != null) {

            System.out.println("You have already submitted this assignment!");
            return;

        }

        System.out.print("Enter complete path of your file: ");

        String filePath = sc.nextLine().trim();

        File source = new File(filePath);

        if (!source.exists() || !source.isFile()) {

            System.out.println("File does not exist!");
            return;

        }

        if (source.length() > 10 * 1024 * 1024) {

            System.out.println("Maximum file size is 10 MB!");
            return;

        }

        try {

            Path folder = Paths.get("LabTrack_Submissions");

            Files.createDirectories(folder);

            String extension = "";

            String originalName = source.getName();

            int dot = originalName.lastIndexOf(".");

            if (dot >= 0) {
                extension = originalName.substring(dot);
            }

            String storedName =
                    "Submission_" +
                    assignment.getAssignmentId() + "_" +
                    currentUser.getUserId() + extension;

            Path destination = folder.resolve(storedName);

            Files.copy(
                    source.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            String status =
                    LocalDateTime.now().isAfter(assignment.getDeadline())
                    ? "LATE" : "SUBMITTED";

            Submission submission = new Submission(
                    manager.generateSubmissionId(),
                    assignment.getAssignmentId(),
                    currentUser.getUserId(),
                    originalName,
                    destination.toString(),
                    LocalDateTime.now(),
                    status
            );

            manager.submissions.add(submission);
            manager.saveData();

            System.out.println("\nAssignment Submitted Successfully!");
            System.out.println("Submission ID: " + submission.getSubmissionId());
            System.out.println("Status: " + status);

        } catch (IOException e) {

            System.out.println("Error uploading file: " + e.getMessage());

        }
    }


    static void viewAllSubmissions() {

        System.out.println("\n------ ALL SUBMISSIONS ------");

        if (manager.submissions.isEmpty()) {

            System.out.println("No submissions received.");
            return;

        }

        for (Submission s : manager.submissions) {

            s.displaySubmission(manager);

        }
    }


    static void viewMySubmissions() {

        System.out.println("\n------ MY SUBMISSIONS ------");

        boolean found = false;

        for (Submission s : manager.submissions) {

            if (s.getStudentId() == currentUser.getUserId()) {

                s.displaySubmission(manager);
                found = true;

            }
        }

        if (!found) {
            System.out.println("You have not submitted any assignments.");
        }
    }


    static void gradeSubmission() {

        System.out.println("\n------ GRADE SUBMISSION ------");

        viewAllSubmissions();

        int id = readInt("Enter Submission ID: ");

        Submission submission =
                manager.findSubmissionById(id);

        if (submission == null) {

            System.out.println("Submission not found!");
            return;

        }

        double marks = readDouble("Enter Marks (0-100): ");

        if (marks < 0 || marks > 100) {

            System.out.println("Marks must be between 0 and 100!");
            return;

        }

        System.out.print("Enter Feedback: ");
        String feedback = sc.nextLine();

        Grade grade = new Grade(
                submission.getSubmissionId(),
                marks,
                100,
                feedback
        );

        submission.setGrade(grade);

        manager.saveData();

        System.out.println("\nSubmission Graded Successfully!");
    }

    
    static void viewGrades() {

        System.out.println("\n------ MY MARKS AND FEEDBACK ------");

        boolean found = false;

        for (Submission s : manager.submissions) {

            if (s.getStudentId() == currentUser.getUserId()) {

                found = true;

                Assignment a =
                        manager.findAssignment(s.getAssignmentId());

                System.out.println("\nAssignment: " +
                        (a == null ? "Unknown" : a.getTitle()));

                System.out.println("Submission ID: " +
                        s.getSubmissionId());

                if (s.getGrade() == null) {

                    System.out.println("Status: Not Graded Yet");

                } else {

                    System.out.println("Marks: " +
                            s.getGrade().getMarksObtained()
                            + "/" + s.getGrade().getMaxMarks());

                    System.out.println("Feedback: " +
                            s.getGrade().getFeedback());

                }
            }
        }

        if (!found) {
            System.out.println("No submissions found.");
        }
    }


    static void searchByStudent() {

        int id = readInt("Enter Student ID: ");

        ArrayList<Submission> results =
                manager.searchSubmissions(id);

        displaySearchResults(results);
    }


    static void searchByAssignment() {

        int id = readInt("Enter Assignment ID: ");

        ArrayList<Submission> results =
                manager.searchSubmissionsByAssignment(id);

        displaySearchResults(results);
    }

    static void displaySearchResults(
            ArrayList<Submission> results) {

        if (results.isEmpty()) {

            System.out.println("No matching submissions found.");
            return;

        }

        for (Submission s : results) {

            s.displaySubmission(manager);

        }
    }


    static int readInt(String message) {

        while (true) {

            System.out.print(message);

            try {

                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number.");

            }
        }
    }

    static double readDouble(String message) {

        while (true) {

            System.out.print(message);

            try {

                return Double.parseDouble(sc.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number.");

            }
        }
    }


    static abstract class User implements Serializable {

        private static final long serialVersionUID = 1L;

        private int userId;
        private String name;
        private String email;
        private String password;

        public User(
                int userId,
                String name,
                String email,
                String password) {

            this.userId = userId;
            this.name = name;
            this.email = email;
            this.password = password;
        }

        public int getUserId() {
            return userId;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public boolean checkPassword(String password) {
            return this.password.equals(password);
        }

        public abstract String displayDashboard();
    }

    

    static class Student extends User {

        private static final long serialVersionUID = 1L;

        private String rollNumber;
        private String batch;
        private String branch;

        public Student(
                int id,
                String name,
                String email,
                String password,
                String rollNumber,
                String batch,
                String branch) {

            super(id, name, email, password);

            this.rollNumber = rollNumber;
            this.batch = batch;
            this.branch = branch;
        }

        public String getRollNumber() {
            return rollNumber;
        }

        public String getBatch() {
            return batch;
        }

        @Override
        public String displayDashboard() {

            return "\nWelcome Student: " + getName();
        }
    }


    static class Teacher extends User {

        private static final long serialVersionUID = 1L;

        private String facultyId;
        private String department;

        public Teacher(
                int id,
                String name,
                String email,
                String password,
                String facultyId,
                String department) {

            super(id, name, email, password);

            this.facultyId = facultyId;
            this.department = department;
        }

        @Override
        public String displayDashboard() {

            return "\nWelcome Teacher: " + getName();
        }
    }


    static class Assignment implements Serializable {

        private static final long serialVersionUID = 1L;

        private int assignmentId;
        private String title;
        private String description;
        private LocalDateTime deadline;
        private int teacherId;

        public Assignment(
                int assignmentId,
                String title,
                String description,
                LocalDateTime deadline,
                int teacherId) {

            this.assignmentId = assignmentId;
            this.title = title;
            this.description = description;
            this.deadline = deadline;
            this.teacherId = teacherId;
        }

        public int getAssignmentId() {
            return assignmentId;
        }

        public String getTitle() {
            return title;
        }

        public LocalDateTime getDeadline() {
            return deadline;
        }

        public void displayAssignment() {

            System.out.println("\n------------------------------");

            System.out.println("Assignment ID: " + assignmentId);
            System.out.println("Title: " + title);
            System.out.println("Description: " + description);
            System.out.println("Deadline: " + deadline.format(FORMAT));

            System.out.println("------------------------------");
        }
    }


    static class Grade implements Serializable {

        private static final long serialVersionUID = 1L;

        private int submissionId;
        private double marksObtained;
        private double maxMarks;
        private String feedback;

        public Grade(
                int submissionId,
                double marksObtained,
                double maxMarks,
                String feedback) {

            this.submissionId = submissionId;
            this.marksObtained = marksObtained;
            this.maxMarks = maxMarks;
            this.feedback = feedback;
        }

        public double getMarksObtained() {
            return marksObtained;
        }

        public double getMaxMarks() {
            return maxMarks;
        }

        public String getFeedback() {
            return feedback;
        }
    }


    static class Submission implements Serializable {

        private static final long serialVersionUID = 1L;

        private int submissionId;
        private int assignmentId;
        private int studentId;

        private String originalFilename;
        private String filePath;
        private LocalDateTime submittedAt;
        private String status;

        private Grade grade;

        public Submission(
                int submissionId,
                int assignmentId,
                int studentId,
                String originalFilename,
                String filePath,
                LocalDateTime submittedAt,
                String status) {

            this.submissionId = submissionId;
            this.assignmentId = assignmentId;
            this.studentId = studentId;
            this.originalFilename = originalFilename;
            this.filePath = filePath;
            this.submittedAt = submittedAt;
            this.status = status;
            this.grade = null;
        }

        public int getSubmissionId() {
            return submissionId;
        }

        public int getAssignmentId() {
            return assignmentId;
        }

        public int getStudentId() {
            return studentId;
        }

        public Grade getGrade() {
            return grade;
        }

        public void setGrade(Grade grade) {
            this.grade = grade;
        }

        public void displaySubmission(LabTrackManager manager) {

            Student student =
                    manager.findStudent(studentId);

            Assignment assignment =
                    manager.findAssignment(assignmentId);

            System.out.println("\n------------------------------");

            System.out.println("Submission ID: " + submissionId);

            System.out.println("Student: " +
                    (student == null ? "Unknown" : student.getName()));

            System.out.println("Assignment: " +
                    (assignment == null ? "Unknown" : assignment.getTitle()));

            System.out.println("File: " + originalFilename);

            System.out.println("Submitted At: " +
                    submittedAt.format(FORMAT));

            System.out.println("Status: " + status);

            if (grade != null) {

                System.out.println("Marks: " +
                        grade.getMarksObtained() +
                        "/" + grade.getMaxMarks());

                System.out.println("Feedback: " +
                        grade.getFeedback());

            } else {

                System.out.println("Marks: Not Graded");

            }

            System.out.println("------------------------------");
        }
    }


    interface AssignmentService {

        void addAssignment(Assignment assignment);

    }

    interface DatabaseOperations {

        ArrayList<Submission> searchSubmissions(int studentId);

        ArrayList<Submission> searchSubmissionsByAssignment(int assignmentId);

    }


    static class LabTrackManager
            implements AssignmentService, DatabaseOperations {

        ArrayList<User> users = new ArrayList<>();

        ArrayList<Assignment> assignments = new ArrayList<>();

        ArrayList<Submission> submissions = new ArrayList<>();

        int nextUserId = 2;
        int nextAssignmentId = 1;
        int nextSubmissionId = 1;

        public LabTrackManager() {

            users.add(new Teacher(
                    1,
                    "Demo Teacher",
                    "teacher@labtrack.com",
                    "Teacher123",
                    "FAC001",
                    "Computer Science"
            ));

        }

    

        public User authenticate(String email, String password) {

            for (User user : users) {

                if (user.getEmail().equalsIgnoreCase(email)
                        && user.checkPassword(password)) {

                    return user;
                }
            }

            return null;
        }

        public boolean emailExists(String email) {

            for (User user : users) {

                if (user.getEmail().equalsIgnoreCase(email)) {
                    return true;
                }
            }

            return false;
        }

     

        public int generateUserId() {
            return nextUserId++;
        }

        public int generateAssignmentId() {
            return nextAssignmentId++;
        }

        public int generateSubmissionId() {
            return nextSubmissionId++;
        }

    

        @Override
        public void addAssignment(Assignment assignment) {

            assignments.add(assignment);
            saveData();

        }

       

        public Assignment findAssignment(int id) {

            for (Assignment a : assignments) {

                if (a.getAssignmentId() == id) {
                    return a;
                }
            }

            return null;
        }

     

        public Student findStudent(int id) {

            for (User user : users) {

                if (user instanceof Student
                        && user.getUserId() == id) {

                    return (Student) user;
                }
            }

            return null;
        }

     

        public Submission findSubmission(int assignmentId, int studentId) {

            for (Submission s : submissions) {

                if (s.getAssignmentId() == assignmentId
                        && s.getStudentId() == studentId) {

                    return s;
                }
            }

            return null;
        }

        public Submission findSubmissionById(int id) {

            for (Submission s : submissions) {

                if (s.getSubmissionId() == id) {
                    return s;
                }
            }

            return null;
        }

     

        @Override
        public ArrayList<Submission> searchSubmissions(int studentId) {

            ArrayList<Submission> result = new ArrayList<>();

            for (Submission s : submissions) {

                if (s.getStudentId() == studentId) {
                    result.add(s);
                }
            }

            return result;
        }

       

        @Override
        public ArrayList<Submission> searchSubmissionsByAssignment(
                int assignmentId) {

            ArrayList<Submission> result = new ArrayList<>();

            for (Submission s : submissions) {

                if (s.getAssignmentId() == assignmentId) {
                    result.add(s);
                }
            }

            return result;
        }

    

        public void batchSummary() {

            System.out.println("\n------ BATCH MARKS SUMMARY ------");

            boolean found = false;

            for (User user : users) {

                if (user instanceof Student) {

                    Student student = (Student) user;

                    double total = 0;
                    int count = 0;

                    for (Submission s : submissions) {

                        if (s.getStudentId() == student.getUserId()
                                && s.getGrade() != null) {

                            total += s.getGrade().getMarksObtained();
                            count++;
                        }
                    }

                    double average = count == 0
                            ? 0 : total / count;

                    System.out.println("\nName: " + student.getName());

                    System.out.println("Roll Number: " +
                            student.getRollNumber());

                    System.out.println("Batch: " +
                            student.getBatch());

                    System.out.println("Graded Submissions: " + count);

                    if (count > 0) {

                        System.out.printf(
                                "Average Marks: %.2f%n",
                                average
                        );

                    } else {

                        System.out.println("Average Marks: Not Available");

                    }

                    found = true;
                }
            }

            if (!found) {
                System.out.println("No students registered.");
            }
        }


        public void saveData() {

            try (ObjectOutputStream out =
                         new ObjectOutputStream(
                                 new FileOutputStream(DATA_FILE))) {

                out.writeObject(users);
                out.writeObject(assignments);
                out.writeObject(submissions);

                out.writeInt(nextUserId);
                out.writeInt(nextAssignmentId);
                out.writeInt(nextSubmissionId);

            } catch (IOException e) {

                System.out.println("Error saving data: " +
                        e.getMessage());

            }
        }


        @SuppressWarnings("unchecked")
        public void loadData() {

            File file = new File(DATA_FILE);

            if (!file.exists()) {
                return;
            }

            try (ObjectInputStream in =
                         new ObjectInputStream(
                                 new FileInputStream(DATA_FILE))) {

                users = (ArrayList<User>) in.readObject();

                assignments =
                        (ArrayList<Assignment>) in.readObject();

                submissions =
                        (ArrayList<Submission>) in.readObject();

                nextUserId = in.readInt();
                nextAssignmentId = in.readInt();
                nextSubmissionId = in.readInt();

                System.out.println("Previous project data loaded.");

            } catch (IOException | ClassNotFoundException e) {

                System.out.println("Could not load previous data: " +
                        e.getMessage());

            }
        }
    }
}