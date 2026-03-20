import java.util.*;

public class User {
    String email, password, role;
    double deposit = 1500;
    double fine = 0;

    List<Book> borrowedBooks = new ArrayList<>();
    List<String> fineHistory = new ArrayList<>();
    List<String> borrowHistory = new ArrayList<>();

    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
    }
}