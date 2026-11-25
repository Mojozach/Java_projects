import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Gradebook {

    private static final String FILE_NAME = "students.txt";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        loadStudents(students);
        System.out.println("Welcome to the Student Gradebook!");

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = readInteger(scanner, "Enter your choice: ");

            // The menu uses conditionals to choose the requested action.
            if (choice == 1) {
                addStudent(scanner, students);
            } else if (choice == 2) {
                displayStudentInformation(students);
            } else if (choice == 3) {
                displayClassAverage(students);
            } else if (choice == 4) {
                displayGradesAndPassStatus(students);
            } else if (choice == 5) {
                saveStudents(students);
            } else if (choice == 6) {
                saveStudents(students);
                System.out.println("Goodbye!");
                running = false;
            } else {
                System.out.println("Invalid choice. Please enter a number from 1 to 6.");
            }
        }

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n--- Student Gradebook Menu ---");
        System.out.println("1. Add a student");
        System.out.println("2. Display all students and grades");
        System.out.println("3. Display class average");
        System.out.println("4. Display letter grades and pass/fail status");
        System.out.println("5. Save student records");
        System.out.println("6. Exit");
    }

    // Adds one Student object to the ArrayList.
    private static void addStudent(Scanner scanner, ArrayList<Student> students) {
        System.out.print("Enter the student's name: ");
        String name = scanner.nextLine().trim();

        while (name.isEmpty() || name.contains("|")) {
            System.out.println("Name cannot be empty or contain the | character.");
            System.out.print("Enter the student's name: ");
            name = scanner.nextLine().trim();
        }

        double grade = readGrade(scanner);
        students.add(new Student(name, grade));
        System.out.println("Student added.");
    }

    private static double readGrade(Scanner scanner) {
        while (true) {
            double grade = readDouble(scanner, "Enter the student's grade (0-100): ");
            if (grade >= 0 && grade <= 100) {
                return grade;
            }
            System.out.println("Grade must be between 0 and 100.");
        }
    }

    // Displays the name and numeric grade for every student using a loop.
    private static void displayStudentInformation(ArrayList<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students have been added yet.");
            return;
        }

        System.out.println("\n--- Student Records ---");
        for (Student student : students) {
            System.out.printf("%s: %.2f\n", student.getName(), student.getGrade());
        }
    }

    // Calculates the class average by adding all grades and dividing by the count.
    private static double calculateAverage(ArrayList<Student> students) {
        if (students.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (Student student : students) {
            total += student.getGrade();
        }
        return total / students.size();
    }

    private static void displayClassAverage(ArrayList<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No grades are available to average.");
        } else {
            System.out.printf("Class average: %.2f\n", calculateAverage(students));
        }
    }

    // Determines a letter grade and whether the student passed using if/else statements.
    private static String determineLetterGrade(double grade) {
        if (grade >= 90) {
            return "A";
        } else if (grade >= 80) {
            return "B";
        } else if (grade >= 70) {
            return "C";
        } else if (grade >= 60) {
            return "D";
        } else {
            return "F";
        }
    }

    private static void displayGradesAndPassStatus(ArrayList<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students have been added yet.");
            return;
        }

        System.out.println("\n--- Letter Grades ---");
        for (Student student : students) {
            String letterGrade = determineLetterGrade(student.getGrade());
            String passStatus;
            if (student.getGrade() >= 60) {
                passStatus = "Passed";
            } else {
                passStatus = "Failed";
            }
            System.out.printf("%s: %s (%s)\n", student.getName(), letterGrade, passStatus);
        }
    }

    private static int readInteger(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a number.");
            }
        }
    }

    // Writes each record as name|grade so it can be read again later.
    private static void saveStudents(ArrayList<Student> students) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Student student : students) {
                writer.write(student.getName() + "|" + student.getGrade());
                writer.newLine();
            }
            System.out.println("Student records saved to " + FILE_NAME + ".");
        } catch (IOException exception) {
            System.out.println("Unable to save student records: " + exception.getMessage());
        }
    }

    // Loads saved records when the program starts. A missing file is normal on the first run.
    private static void loadStudents(ArrayList<Student> students) {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    try {
                        double grade = Double.parseDouble(parts[1]);
                        if (!parts[0].trim().isEmpty() && grade >= 0 && grade <= 100) {
                            students.add(new Student(parts[0], grade));
                        }
                    } catch (NumberFormatException exception) {
                        System.out.println("Skipped an invalid saved record.");
                    }
                }
            }
            if (!students.isEmpty()) {
                System.out.println("Loaded " + students.size() + " student record(s).");
            }
        } catch (IOException exception) {
            // The file may not exist yet, which is expected on the first run.
        }
    }
}
