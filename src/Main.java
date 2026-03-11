import java.util.List;
import java.util.Scanner;

public class Main {

    static Scanner sc        = new Scanner(System.in);
    static StudentDAO studentDAO  = new StudentDAO();
    static CourseDAO courseDAO    = new CourseDAO();
    static RegistrationDAO regDAO = new RegistrationDAO();
    static AdminDAO adminDAO      = new AdminDAO();
    static AuditLog auditLog      = new AuditLog();
    static Dashboard dashboard    = new Dashboard();

    public static void main(String[] args) {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║    🎓 STUDENT COURSE REGISTRATION SYSTEM     ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("  1. Student Login");
            System.out.println("  2. Register New Student");
            System.out.println("  3. Admin Login");
            System.out.println("  4. Register New Admin");
            System.out.println("  5. Exit");
            System.out.print("Enter choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1 -> studentMenu();
                case 2 -> registerStudent();
                case 3 -> adminMenu();
                case 4 -> registerAdmin();
                case 5 -> {
                    System.out.println("👋 Goodbye! Have a great day!");
                    DBConnection.closeConnection();
                    System.exit(0);
                }
                default -> System.out.println("❌ Invalid choice! Please enter 1-5.");
            }
        }
    }

    // ══════════════════════════════════════════
    // STUDENT REGISTRATION
    // ══════════════════════════════════════════
    static void registerStudent() {
        System.out.println("\n===== REGISTER NEW STUDENT =====");
        System.out.print("Enter Student ID (e.g. STU2024010): ");
        String studentId = getNonEmptyInput("Student ID");
        System.out.print("Enter Full Name: ");
        String name = getNonEmptyInput("Name");
        String email = getValidEmail();
        Validator.printPasswordRules();
        String password = getStrongPassword("Create Password:");
        System.out.print("Enter Department: ");
        String dept = getNonEmptyInput("Department");
        int year = getValidYear();

        boolean success = studentDAO.registerStudent(studentId, name, email, password, dept, year);
        if (success) {
            auditLog.log("STUDENT", studentId, "Registered new account");
            System.out.println("✅ Student registered successfully! You can now login.");
        }
    }

    // ══════════════════════════════════════════
    // STUDENT LOGIN & MENU
    // ══════════════════════════════════════════
    static void studentMenu() {
        System.out.println("\n===== STUDENT LOGIN =====");
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        String password = readPassword("Password:");

        Student student = studentDAO.login(email, password);
        if (student == null) return;

        auditLog.log("STUDENT", student.getStudentId(), "Logged in");
        dashboard.showStudentDashboard(student.getId(), student.getName());

        while (true) {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("  1.  View My Profile");
            System.out.println("  2.  View Available Courses");
            System.out.println("  3.  Search Course");
            System.out.println("  4.  Register for a Course");
            System.out.println("  5.  View My Registered Courses");
            System.out.println("  6.  View My Grades");
            System.out.println("  7.  View Registration History");
            System.out.println("  8.  Drop a Course");
            System.out.println("  9.  Change Password");
            System.out.println("  10. Delete My Account");
            System.out.println("  11. Logout");
            System.out.print("Enter choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1  -> System.out.println(student);
                case 2  -> viewAvailableCourses();
                case 3  -> searchCourse();
                case 4  -> registerForCourse(student);
                case 5  -> viewMyCourses(student);
                case 6  -> viewMyGrades(student);
                case 7  -> viewRegistrationHistory(student);
                case 8  -> dropCourse(student);
                case 9  -> changeStudentPassword(student);
                case 10 -> {
                    boolean deleted = deleteStudentAccount(student);
                    if (deleted) return;
                }
                case 11 -> {
                    auditLog.log("STUDENT", student.getStudentId(), "Logged out");
                    System.out.println("👋 Logged out successfully.");
                    return;
                }
                default -> System.out.println("❌ Invalid choice! Enter 1-11.");
            }
        }
    }

    static void viewAvailableCourses() {
        List<Course> courses = courseDAO.getAvailableCourses();
        if (courses.isEmpty()) { System.out.println("ℹ️  No available courses found."); return; }
        System.out.println("\n📚 AVAILABLE COURSES:");
        System.out.println("─".repeat(75));
        System.out.printf("%-5s %-10s %-28s %-15s %-7s %-8s%n",
            "ID", "Code", "Course Name", "Instructor", "Credits", "Seats");
        System.out.println("─".repeat(75));
        for (Course c : courses) {
            System.out.printf("%-5d %-10s %-28s %-15s %-7d %d/%d%n",
                c.getId(), c.getCourseCode(), c.getCourseName(),
                c.getInstructor(), c.getCredits(),
                c.getAvailableSeats(), c.getMaxCapacity());
        }
        System.out.println("─".repeat(75));
    }

    static void searchCourse() {
        System.out.print("🔍 Enter course name or code to search: ");
        String keyword = sc.nextLine().trim();
        if (keyword.isEmpty()) { System.out.println("❌ Search keyword cannot be empty!"); return; }
        List<Course> results = courseDAO.searchCourses(keyword);
        if (results.isEmpty()) { System.out.println("ℹ️  No courses found for: " + keyword); return; }
        System.out.println("\n🔍 SEARCH RESULTS for \"" + keyword + "\":");
        System.out.println("─".repeat(75));
        System.out.printf("%-5s %-10s %-28s %-15s %-7s %-8s %-8s%n",
            "ID", "Code", "Course Name", "Instructor", "Credits", "Seats", "Status");
        System.out.println("─".repeat(75));
        for (Course c : results) {
            System.out.printf("%-5d %-10s %-28s %-15s %-7d %d/%-5d %-8s%n",
                c.getId(), c.getCourseCode(), c.getCourseName(),
                c.getInstructor(), c.getCredits(),
                c.getAvailableSeats(), c.getMaxCapacity(), c.getStatus());
        }
        System.out.println("─".repeat(75));
    }

    static void registerForCourse(Student student) {
        if (regDAO.hasActiveRegistration(student.getId())) {
            System.out.println("\n❌ You are already registered for a course!");
            System.out.println("   You can only register for ONE course at a time.");
            System.out.println("   Drop your current course first (Option 8), then register again.");
            return;
        }
        viewAvailableCourses();
        System.out.print("Enter Course ID to register: ");
        int courseId = getIntInput();
        if (courseId <= 0) return;
        boolean success = regDAO.registerCourse(student.getId(), courseId);
        if (success) auditLog.log("STUDENT", student.getStudentId(), "Registered for course ID: " + courseId);
    }

    static void viewMyCourses(Student student) {
        List<String> courses = regDAO.getStudentCourses(student.getId());
        System.out.println("\n📋 MY REGISTERED COURSES:");
        System.out.println("─".repeat(70));
        if (courses.isEmpty()) System.out.println("  ℹ️  You have not registered for any courses yet.");
        else courses.forEach(System.out::println);
        System.out.println("─".repeat(70));
    }

    static void viewMyGrades(Student student) {
        System.out.println("\n🏆 MY GRADES:");
        System.out.println("─".repeat(60));
        regDAO.printStudentGrades(student.getId());
        System.out.println("─".repeat(60));
    }

    static void viewRegistrationHistory(Student student) {
        System.out.println("\n📜 MY REGISTRATION HISTORY:");
        System.out.println("─".repeat(70));
        regDAO.printRegistrationHistory(student.getId());
        System.out.println("─".repeat(70));
    }

    static void dropCourse(Student student) {
        viewMyCourses(student);
        System.out.print("Enter Course Code to drop (e.g. CS201): ");
        String courseCode = sc.nextLine().trim();
        if (courseCode.isEmpty()) { System.out.println("❌ Course code cannot be empty!"); return; }
        boolean success = regDAO.dropCourseByCode(student.getId(), courseCode);
        if (success) auditLog.log("STUDENT", student.getStudentId(), "Dropped course: " + courseCode);
    }

    static void changeStudentPassword(Student student) {
        System.out.println("\n===== CHANGE PASSWORD =====");
        String oldPass = readPassword("Current Password:");
        Validator.printPasswordRules();
        String newPass = getStrongPassword("New Password:");
        String confirm = readPassword("Confirm New Password:");
        if (!newPass.equals(confirm)) { System.out.println("❌ Passwords do not match!"); return; }
        boolean success = studentDAO.changePassword(student.getId(), oldPass, newPass);
        if (success) auditLog.log("STUDENT", student.getStudentId(), "Changed password");
    }

    static boolean deleteStudentAccount(Student student) {
        System.out.println("\n===== ⚠️  DELETE MY ACCOUNT =====");
        System.out.println("  This will permanently delete your account and all your data!");
        System.out.print("  Type your password to confirm: ");
        String password = readPassword("Confirm Password:");
        if (!password.equals(student.getPassword())) {
            System.out.println("❌ Wrong password! Account not deleted.");
            return false;
        }
        System.out.print("  Are you absolutely sure? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) {
            System.out.println("❌ Account deletion cancelled.");
            return false;
        }
        boolean success = studentDAO.deleteStudent(student.getId());
        if (success) {
            auditLog.log("STUDENT", student.getStudentId(), "Deleted own account");
            System.out.println("✅ Your account has been deleted. Goodbye!");
            return true;
        }
        return false;
    }

    // ══════════════════════════════════════════
    // ADMIN REGISTRATION
    // ══════════════════════════════════════════
    static void registerAdmin() {
        System.out.println("\n===== REGISTER NEW ADMIN =====");
        System.out.print("Enter Admin ID (e.g. ADMIN001): ");
        String adminId = getNonEmptyInput("Admin ID");
        System.out.print("Enter Full Name: ");
        String name = getNonEmptyInput("Name");
        String email = getValidEmail();
        Validator.printPasswordRules();
        String password = getStrongPassword("Create Password:");
        String confirm  = readPassword("Confirm Password:");
        if (!password.equals(confirm)) { System.out.println("❌ Passwords do not match!"); return; }
        boolean success = adminDAO.registerAdmin(adminId, name, email, password);
        if (success) {
            auditLog.log("ADMIN", adminId, "Registered new admin account");
            System.out.println("✅ Admin registered successfully! You can now login.");
        }
    }

    // ══════════════════════════════════════════
    // ADMIN MENU
    // ══════════════════════════════════════════
    static void adminMenu() {
        System.out.println("\n===== ADMIN LOGIN =====");
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        String password = readPassword("Password:");

        Admin admin = adminDAO.login(email, password);
        if (admin == null) return;

        auditLog.log("ADMIN", admin.getAdminId(), "Logged in");
        dashboard.showAdminDashboard();

        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("  1.  View All Students");
            System.out.println("  2.  Search Student");
            System.out.println("  3.  View Students + Registered Courses");
            System.out.println("  4.  Delete Student");
            System.out.println("  5.  View All Courses");
            System.out.println("  6.  Search Course");
            System.out.println("  7.  Add New Course");
            System.out.println("  8.  Delete Course");
            System.out.println("  9.  View All Registrations");
            System.out.println("  10. Assign Grade to Student");
            System.out.println("  11. View Activity Logs");
            System.out.println("  12. Change My Password");
            System.out.println("  13. Delete My Account");
            System.out.println("  14. Logout");
            System.out.print("Enter choice: ");

            int choice = getIntInput();
            switch (choice) {
                case 1  -> viewAllStudents();
                case 2  -> searchStudent();
                case 3  -> viewAllStudentsWithCourses();
                case 4  -> deleteStudent(admin);
                case 5  -> viewAllCourses();
                case 6  -> searchCourse();
                case 7  -> addNewCourse(admin);
                case 8  -> deleteCourse(admin);
                case 9  -> regDAO.printAllRegistrations();
                case 10 -> assignGrade(admin);
                case 11 -> auditLog.printRecentLogs();
                case 12 -> changeAdminPassword(admin);
                case 13 -> {
                    boolean deleted = deleteAdminAccount(admin);
                    if (deleted) return;
                }
                case 14 -> {
                    auditLog.log("ADMIN", admin.getAdminId(), "Logged out");
                    System.out.println("👋 Admin logged out.");
                    return;
                }
                default -> System.out.println("❌ Invalid choice! Enter 1-14.");
            }
        }
    }

    static void viewAllStudents() {
        List<Student> students = studentDAO.getAllStudents();
        if (students.isEmpty()) { System.out.println("ℹ️  No students found."); return; }
        System.out.println("\n👨‍🎓 ALL STUDENTS:");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s %-12s %-22s %-25s %-15s %-5s%n",
            "ID", "StudentID", "Name", "Email", "Department", "Year");
        System.out.println("─".repeat(80));
        for (Student s : students) {
            System.out.printf("%-5d %-12s %-22s %-25s %-15s %-5d%n",
                s.getId(), s.getStudentId(), s.getName(),
                s.getEmail(), s.getDepartment(), s.getYear());
        }
        System.out.println("─".repeat(80));
        System.out.println("  Total: " + students.size() + " student(s)");
    }

    static void searchStudent() {
        System.out.print("🔍 Enter student name or ID to search: ");
        String keyword = sc.nextLine().trim();
        if (keyword.isEmpty()) { System.out.println("❌ Search keyword cannot be empty!"); return; }
        List<Student> results = studentDAO.searchStudents(keyword);
        if (results.isEmpty()) { System.out.println("ℹ️  No students found for: " + keyword); return; }
        System.out.println("\n🔍 RESULTS for \"" + keyword + "\":");
        System.out.println("─".repeat(80));
        System.out.printf("%-5s %-12s %-22s %-25s %-15s %-5s%n",
            "ID", "StudentID", "Name", "Email", "Department", "Year");
        System.out.println("─".repeat(80));
        for (Student s : results) {
            System.out.printf("%-5d %-12s %-22s %-25s %-15s %-5d%n",
                s.getId(), s.getStudentId(), s.getName(),
                s.getEmail(), s.getDepartment(), s.getYear());
        }
        System.out.println("─".repeat(80));
    }

    static void viewAllStudentsWithCourses() {
        List<Student> students = studentDAO.getAllStudents();
        System.out.println("\n👨‍🎓 STUDENTS WITH REGISTERED COURSES:");
        System.out.println("═".repeat(70));
        int count = 0;
        for (Student s : students) {
            List<String> courses = regDAO.getStudentCourses(s.getId());
            if (!courses.isEmpty()) {
                count++;
                System.out.println("\n┌─ Student ─────────────────────────────────────────");
                System.out.printf("│  ID: %-12s  Name: %-20s  Dept: %s%n",
                    s.getStudentId(), s.getName(), s.getDepartment());
                System.out.println("├─ Registered Courses ──────────────────────────────");
                for (String course : courses) System.out.println("│  " + course);
                System.out.println("└───────────────────────────────────────────────────");
            }
        }
        if (count == 0) System.out.println("  ℹ️  No students have registered for any courses yet.");
        System.out.println("═".repeat(70));
        System.out.println("  Total registered students: " + count);
    }

    static void viewAllCourses() {
        List<Course> courses = courseDAO.getAllCourses();
        if (courses.isEmpty()) { System.out.println("ℹ️  No courses found."); return; }
        System.out.println("\n📚 ALL COURSES:");
        System.out.println("─".repeat(85));
        System.out.printf("%-5s %-10s %-25s %-15s %-7s %-12s %-8s%n",
            "ID", "Code", "Name", "Instructor", "Credits", "Enrollment", "Status");
        System.out.println("─".repeat(85));
        for (Course c : courses) {
            System.out.printf("%-5d %-10s %-25s %-15s %-7d %d/%-9d %-8s%n",
                c.getId(), c.getCourseCode(), c.getCourseName(),
                c.getInstructor(), c.getCredits(),
                c.getCurrentEnrollment(), c.getMaxCapacity(), c.getStatus());
        }
        System.out.println("─".repeat(85));
        System.out.println("  Total: " + courses.size() + " course(s)");
    }

    static void addNewCourse(Admin admin) {
        System.out.println("\n===== ADD NEW COURSE =====");
        System.out.print("Course Code (e.g. CS401): ");
        String code = getNonEmptyInput("Course Code");
        System.out.print("Course Name: ");
        String name = getNonEmptyInput("Course Name");
        System.out.print("Instructor: ");
        String instructor = getNonEmptyInput("Instructor");
        System.out.print("Credits: ");
        int credits = getPositiveInt("Credits");
        System.out.print("Max Capacity: ");
        int cap = getPositiveInt("Max Capacity");
        System.out.print("Schedule (e.g. Mon/Wed 9:00-10:30): ");
        String schedule = getNonEmptyInput("Schedule");
        System.out.print("Semester (e.g. Spring 2025): ");
        String semester = getNonEmptyInput("Semester");

        boolean success = courseDAO.addCourse(code, name, instructor, credits, cap, schedule, semester);
        if (success) {
            auditLog.log("ADMIN", admin.getAdminId(), "Added course: " + code);
            System.out.println("✅ Course added successfully!");
        }
    }

    static void deleteStudent(Admin admin) {
        viewAllStudents();
        System.out.print("Enter Student DB ID to delete: ");
        int studentId = getIntInput();
        if (studentId <= 0) return;
        Student student = studentDAO.getStudentById(studentId);
        if (student == null) { System.out.println("❌ Student not found!"); return; }
        System.out.println("⚠️  You are about to delete: " + student.getName() + " (" + student.getStudentId() + ")");
        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) { System.out.println("❌ Deletion cancelled."); return; }
        boolean success = studentDAO.deleteStudent(studentId);
        if (success) {
            auditLog.log("ADMIN", admin.getAdminId(), "Deleted student: " + student.getStudentId());
            System.out.println("✅ Student deleted successfully!");
        }
    }

    static void deleteCourse(Admin admin) {
        viewAllCourses();
        System.out.print("Enter Course ID to delete: ");
        int courseId = getIntInput();
        if (courseId <= 0) return;
        System.out.print("⚠️  Are you sure? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) { System.out.println("❌ Deletion cancelled."); return; }
        boolean success = courseDAO.deleteCourse(courseId);
        if (success) {
            auditLog.log("ADMIN", admin.getAdminId(), "Deleted course ID: " + courseId);
            System.out.println("✅ Course deleted successfully!");
        }
    }

    static void assignGrade(Admin admin) {
        System.out.println("\n===== ASSIGN GRADE =====");
        System.out.print("Enter Student ID (e.g. STU001): ");
        String studentId = sc.nextLine().trim();
        System.out.print("Enter Course Code (e.g. CS201): ");
        String courseCode = sc.nextLine().trim();
        System.out.print("Enter Grade (A/B/C/D/F): ");
        String grade = sc.nextLine().trim().toUpperCase();
        if (!Validator.isValidGrade(grade)) { System.out.println("❌ Invalid grade! Only A,B,C,D,F allowed."); return; }
        boolean success = regDAO.assignGradeByCode(studentId, courseCode, grade);
        if (success) auditLog.log("ADMIN", admin.getAdminId(),
            "Assigned grade " + grade + " to " + studentId + " for " + courseCode);
    }

    static void changeAdminPassword(Admin admin) {
        System.out.println("\n===== CHANGE PASSWORD =====");
        String oldPass = readPassword("Current Password:");
        Validator.printPasswordRules();
        String newPass = getStrongPassword("New Password:");
        String confirm = readPassword("Confirm New Password:");
        if (!newPass.equals(confirm)) { System.out.println("❌ Passwords do not match!"); return; }
        boolean success = adminDAO.changePassword(admin.getId(), oldPass, newPass);
        if (success) auditLog.log("ADMIN", admin.getAdminId(), "Changed password");
    }

    static boolean deleteAdminAccount(Admin admin) {
        System.out.println("\n===== ⚠️  DELETE MY ADMIN ACCOUNT =====");
        System.out.println("  This will permanently delete your admin account!");
        String password = readPassword("Confirm Password:");
        if (!password.equals(adminDAO.getPasswordById(admin.getId()))) {
            System.out.println("❌ Wrong password! Account not deleted.");
            return false;
        }
        System.out.print("  Are you absolutely sure? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) {
            System.out.println("❌ Account deletion cancelled.");
            return false;
        }
        boolean success = adminDAO.deleteAdmin(admin.getId());
        if (success) {
            auditLog.log("ADMIN", admin.getAdminId(), "Deleted own account");
            System.out.println("✅ Admin account deleted. Goodbye!");
            return true;
        }
        return false;
    }

    // ══════════════════════════════════════════
    // INPUT HELPERS
    // ══════════════════════════════════════════
    static int getIntInput() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("❌ Please enter a valid number."); return -1; }
    }

    static int getPositiveInt(String field) {
        while (true) {
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                if (val > 0) return val;
                System.out.print("❌ " + field + " must be > 0. Try again: ");
            } catch (NumberFormatException e) {
                System.out.print("❌ Enter a valid number for " + field + ": ");
            }
        }
    }

    static String getNonEmptyInput(String field) {
        while (true) {
            String val = sc.nextLine().trim();
            if (!val.isEmpty()) return val;
            System.out.print("❌ " + field + " cannot be empty. Try again: ");
        }
    }

    static String getValidEmail() {
        while (true) {
            System.out.print("Enter Email: ");
            String email = sc.nextLine().trim();
            if (Validator.isValidEmail(email)) return email;
            System.out.println("❌ Invalid email! Example: name@example.com");
        }
    }

    static int getValidYear() {
        while (true) {
            System.out.print("Enter Year (1/2/3/4): ");
            try {
                int year = Integer.parseInt(sc.nextLine().trim());
                if (Validator.isValidYear(year)) return year;
                System.out.println("❌ Year must be 1 to 4!");
            } catch (NumberFormatException e) { System.out.println("❌ Enter a valid year (1-4)."); }
        }
    }

    static String getStrongPassword(String label) {
        while (true) {
            String pwd = readPassword(label);
            if (Validator.isStrongPassword(pwd)) return pwd;
            System.out.println("❌ Weak password! Min 6 chars + at least 1 number required.");
        }
    }

    static String readPassword(String label) {
        while (true) {
            System.out.println(label);
            System.out.println("  1. Hide password (shows ***)");
            System.out.println("  2. Show password");
            System.out.print("Choose (1/2): ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                // Use Console if available (works outside VS Code)
                java.io.Console console = System.console();
                if (console != null) {
                    System.out.print("Password: ");
                    char[] pwd = console.readPassword();
                    if (pwd != null && pwd.length > 0) return new String(pwd);
                    System.out.println("❌ Password cannot be empty!");
                } else {
                    // VS Code terminal — show * as user types using masked thread
                    String pwd = readMaskedPassword();
                    if (!pwd.isEmpty()) return pwd;
                    System.out.println("❌ Password cannot be empty!");
                }
            } else if (choice.equals("2")) {
                System.out.print("Password: ");
                String pwd = sc.nextLine().trim();
                if (!pwd.isEmpty()) return pwd;
                System.out.println("❌ Password cannot be empty!");
            } else {
                System.out.println("❌ Invalid choice! Enter 1 or 2.");
            }
        }
    }

    static String readMaskedPassword() {
        StringBuilder password = new StringBuilder();
        System.out.print("Password: ");
        try {
            java.io.InputStream in = System.in;
            int ch;
            while (true) {
                ch = in.read();
                // Enter key pressed
                if (ch == '\r' || ch == '\n') {
                    System.out.println();
                    break;
                }
                // Backspace
                else if (ch == 8 || ch == 127) {
                    if (password.length() > 0) {
                        password.deleteCharAt(password.length() - 1);
                        System.out.print("\b \b");
                    }
                }
                // Normal character
                else if (ch >= 32) {
                    password.append((char) ch);
                    System.out.print("*");
                }
            }
        } catch (Exception e) {
            // Fallback if raw input fails — use existing scanner
            System.out.print("\n(type password here): ");
            String fallback = sc.nextLine().trim();
            password.setLength(0);
            password.append(fallback);
        }
        return password.toString().trim();
    }
}