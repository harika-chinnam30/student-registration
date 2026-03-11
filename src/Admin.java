public class Admin {
    private int id;
    private String adminId;
    private String name;
    private String email;

    public Admin(int id, String adminId, String name, String email) {
        this.id = id;
        this.adminId = adminId;
        this.name = name;
        this.email = email;
    }

    public int getId()        { return id; }
    public String getAdminId(){ return adminId; }
    public String getName()   { return name; }
    public String getEmail()  { return email; }

    public String toString() {
        return "\n--- Admin Profile ---" +
               "\nAdmin ID : " + adminId +
               "\nName     : " + name +
               "\nEmail    : " + email;
    }
}
