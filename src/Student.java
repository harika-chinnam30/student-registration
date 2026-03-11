public class Student {
    private int id;
    private String studentId, name, email, password, department;
    private int year;

    public Student(int id, String studentId, String name, String email,
                   String password, String department, int year) {
        this.id = id; this.studentId = studentId; this.name = name;
        this.email = email; this.password = password;
        this.department = department; this.year = year;
    }

    public int getId()            { return id; }
    public String getStudentId()  { return studentId; }
    public String getName()       { return name; }
    public String getEmail()      { return email; }
    public String getPassword()   { return password; }
    public String getDepartment() { return department; }
    public int getYear()          { return year; }

    public String toString() {
        return "\n--- My Profile ---" +
               "\nID         : " + studentId +
               "\nName       : " + name +
               "\nEmail      : " + email +
               "\nDepartment : " + department +
               "\nYear       : " + year;
    }
}