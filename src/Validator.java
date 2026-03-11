public class Validator {

    // Check if string is empty
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Validate email format
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    // Validate password strength (min 6 chars, at least 1 number)
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 6) return false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) { hasDigit = true; break; }
        }
        return hasDigit;
    }

    // Validate year (1-4)
    public static boolean isValidYear(int year) {
        return year >= 1 && year <= 4;
    }

    // Validate grade
    public static boolean isValidGrade(String grade) {
        return grade != null && grade.matches("[A-FaF]");
    }

    // Print password rules
    public static void printPasswordRules() {
        System.out.println("  ℹ️  Password must be at least 6 characters and contain at least 1 number.");
    }
}
