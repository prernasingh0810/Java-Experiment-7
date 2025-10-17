// Main class with main method (make this public!)
public class partC {
    public static void main(String[] args) {  
        try {
            StudentController controller = new StudentController();
            java.util.Scanner sc = new java.util.Scanner(System.in);

            while (true) {
                System.out.println("\nStudent Management Menu:");
                System.out.println("1. Add Student");
                System.out.println("2. View All Students");
                System.out.println("3. Update Student");
                System.out.println("4. Delete Student");
                System.out.println("5. Exit");
                System.out.print("Choose an option: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter StudentID: ");
                        int id = sc.nextInt(); sc.nextLine();
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Department: ");
                        String dept = sc.nextLine();
                        System.out.print("Enter Marks: ");
                        double marks = sc.nextDouble();
                        Student s = new Student(id, name, dept, marks);
                        controller.addStudent(s);
                        System.out.println("Student added successfully!");
                        break;

                    case 2:
                        java.util.List<Student> students = controller.viewAllStudents();
                        System.out.println("StudentID | Name | Department | Marks");
                        for (Student stu : students) {
                            System.out.println(stu);
                        }
                        break;

                    case 3:
                        System.out.print("Enter StudentID to update: ");
                        int uid = sc.nextInt(); sc.nextLine();
                        System.out.print("Enter new Name: ");
                        String uname = sc.nextLine();
                        System.out.print("Enter new Department: ");
                        String udept = sc.nextLine();
                        System.out.print("Enter new Marks: ");
                        double umarks = sc.nextDouble();
                        Student us = new Student(uid, uname, udept, umarks);
                        controller.updateStudent(us);
                        System.out.println("Student updated successfully!");
                        break;

                    case 4:
                        System.out.print("Enter StudentID to delete: ");
                        int did = sc.nextInt();
                        controller.deleteStudent(did);
                        System.out.println("Student deleted successfully!");
                        break;

                    case 5:
                        controller.close();
                        System.out.println("Exiting...");
                        System.exit(0);

                    default:
                        System.out.println("Invalid choice!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// Model class (remove public)
class Student {
    private int studentID;
    private String name;
    private String department;
    private double marks;

    public Student(int studentID, String name, String department, double marks) {
        this.studentID = studentID;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public int getStudentID() { return studentID; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return studentID + " | " + name + " | " + department + " | " + marks;
    }
}

// Controller class (remove public)
class StudentController {
    private java.sql.Connection conn;

    public StudentController() throws Exception {
        String url = "jdbc:mysql://localhost:3306/your_database";
        String user = "your_username";
        String password = "your_password";
        Class.forName("com.mysql.cj.jdbc.Driver");
        conn = java.sql.DriverManager.getConnection(url, user, password);
    }

    public void addStudent(Student student) throws Exception {
        String sql = "INSERT INTO Student (StudentID, Name, Department, Marks) VALUES (?, ?, ?, ?)";
        java.sql.PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, student.getStudentID());
        ps.setString(2, student.getName());
        ps.setString(3, student.getDepartment());
        ps.setDouble(4, student.getMarks());
        ps.executeUpdate();
        ps.close();
    }

    public java.util.List<Student> viewAllStudents() throws Exception {
        java.util.List<Student> students = new java.util.ArrayList<>();
        String sql = "SELECT * FROM Student";
        java.sql.PreparedStatement ps = conn.prepareStatement(sql);
        java.sql.ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Student s = new Student(
                    rs.getInt("StudentID"),
                    rs.getString("Name"),
                    rs.getString("Department"),
                    rs.getDouble("Marks")
            );
            students.add(s);
        }
        rs.close();
        ps.close();
        return students;
    }

    public void updateStudent(Student student) throws Exception {
        String sql = "UPDATE Student SET Name=?, Department=?, Marks=? WHERE StudentID=?";
        java.sql.PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, student.getName());
        ps.setString(2, student.getDepartment());
        ps.setDouble(3, student.getMarks());
        ps.setInt(4, student.getStudentID());
        ps.executeUpdate();
        ps.close();
    }

    public void deleteStudent(int studentID) throws Exception {
        String sql = "DELETE FROM Student WHERE StudentID=?";
        java.sql.PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, studentID);
        ps.executeUpdate();
        ps.close();
    }

    public void close() throws Exception {
        if (conn != null) conn.close();
    }
}