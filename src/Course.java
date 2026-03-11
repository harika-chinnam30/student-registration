public class Course {
    private int id, credits, maxCapacity, currentEnrollment;
    private String courseCode, courseName, instructor, schedule, semester, status;

    public Course(int id, String courseCode, String courseName, String instructor,
                  int credits, int maxCapacity, int currentEnrollment,
                  String schedule, String semester, String status) {
        this.id = id; this.courseCode = courseCode; this.courseName = courseName;
        this.instructor = instructor; this.credits = credits;
        this.maxCapacity = maxCapacity; this.currentEnrollment = currentEnrollment;
        this.schedule = schedule; this.semester = semester; this.status = status;
    }

    public int getId()                { return id; }
    public String getCourseCode()     { return courseCode; }
    public String getCourseName()     { return courseName; }
    public String getInstructor()     { return instructor; }
    public int getCredits()           { return credits; }
    public int getMaxCapacity()       { return maxCapacity; }
    public int getCurrentEnrollment() { return currentEnrollment; }
    public String getSchedule()       { return schedule; }
    public String getSemester()       { return semester; }
    public String getStatus()         { return status; }
    public int getAvailableSeats()    { return maxCapacity - currentEnrollment; }
}