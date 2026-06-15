package main.java.com.example;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class StudentGradeTracker {

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Student Grade Tracker!");
        while (true) {
            System.out.println("1. Add a student");
            System.out.println("2. View all students");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    addStudent(students, scanner);
                    break;
                case 2:
                    viewAllStudents(students);
                    break;
                case 3:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addStudent(List<Student> students, Scanner scanner) {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();
        List<Integer> grades = new ArrayList<>();
        while (true) {
            System.out.print("Enter grade (or 'q' to finish): ");
            String input = scanner.nextLine();
            if ("q".equalsIgnoreCase(input)) break;
            try {
                int grade = Integer.parseInt(input);
                grades.add(grade);
            } catch (NumberFormatException e) {
                System.out.println("Invalid grade. Please enter a valid number.");
            }
        }
        students.add(new Student(name, grades));
        System.out.println("Student added successfully!");
    }

    private static void viewAllStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("No students to display.");
            return;
        }

        for (Student student : students) {
            System.out.println("Name: " + student.getName());
            System.out.print("Grades: ");
            for (int grade : student.getGrades()) {
                System.out.print(grade + " ");
            }
            System.out.println();
            System.out.println("Average Grade: " + student.calculateAverageGrade());
            System.out.println("Highest Grade: " + student.findHighestGrade());
            System.out.println("Lowest Grade: " + student.findLowestGrade());
            System.out.println("--------------------");
        }
    }

    static class Student {
        private String name;
        private List<Integer> grades;

        public Student(String name, List<Integer> grades) {
            this.name = name;
            this.grades = grades;
        }

        public String getName() {
            return name;
        }

        public List<Integer> getGrades() {
            return grades;
        }

        public double calculateAverageGrade() {
            if (grades.isEmpty()) return 0.0;
            int sum = 0;
            for (int grade : grades) {
                sum += grade;
            }
            return (double) sum / grades.size();
        }

        public int findHighestGrade() {
            if (grades.isEmpty()) return -1;
            return grades.stream().max(Integer::compare).orElse(-1);
        }

        public int findLowestGrade() {
            if (grades.isEmpty()) return -1;
            return grades.stream().min(Integer::compare).orElse(-1);
        }
    }
}
