import java.util.*;
import java.text.*;

public class LibrarySystem {

    static Scanner sc = new Scanner(System.in);
    static List<User> users = new ArrayList<>();
    static List<Book> books = new ArrayList<>();
    static Map<User, List<Transaction>> transactions = new HashMap<>();

    public static void main(String[] args) {

        users.add(new User("admin@gmail.com", "admin", "admin"));

        while (true) {
            System.out.println("\n=== LIBRARY SYSTEM ===");
            System.out.print("Enter Email: ");
            String email = sc.next();
            System.out.print("Enter Password: ");
            String pass = sc.next();

            User user = authenticate(email, pass);

            if (user == null) {
                System.out.println("Invalid Login!");
            } else {
                if (user.role.equals("admin")) adminMenu(user);
                else borrowerMenu(user);
            }
        }
    }

    static User authenticate(String email, String pass) {
        for (User u : users) {
            if (u.email.equals(email) && u.password.equals(pass)) return u;
        }
        return null;
    }


    static void adminMenu(User admin) {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1.Add Book");
            System.out.println("2.Modify Book");
            System.out.println("3.Delete Book");
            System.out.println("4.View Books");
            System.out.println("5.Search Book");
            System.out.println("6.Add User");
            System.out.println("7.Reports");
            System.out.println("8.Logout");

            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> addBook();
                case 2 -> modifyBook();
                case 3 -> deleteBook();
                case 4 -> viewBooks();
                case 5 -> searchBook();
                case 6 -> addUser();
                case 7 -> reports();
                case 8 -> { return; }
            }
        }
    }

  
    static void addBook() {
        System.out.print("Name: ");
        String name = sc.next();
        System.out.print("ISBN: ");
        String isbn = sc.next();
        System.out.print("Quantity: ");
        int qty = sc.nextInt();
        System.out.print("Cost: ");
        double cost = sc.nextDouble();

        books.add(new Book(name, isbn, qty, cost));
    }

    static void modifyBook() {
        System.out.print("Enter ISBN: ");
        String isbn = sc.next();

        for (Book b : books) {
            if (b.isbn.equals(isbn)) {
                System.out.print("New Quantity: ");
                b.quantity = sc.nextInt();
                return;
            }
        }
    }

    static void deleteBook() {
        System.out.print("Enter ISBN: ");
        String isbn = sc.next();
        books.removeIf(b -> b.isbn.equals(isbn));
    }

    static void viewBooks() {
        books.sort(Comparator.comparing(b -> b.name));
        for (Book b : books) {
            System.out.println(b.name + " | Qty: " + b.quantity);
        }
    }

    static void searchBook() {
        System.out.print("Enter Name/ISBN: ");
        String key = sc.next();

        for (Book b : books) {
            if (b.name.equals(key) || b.isbn.equals(key)) {
                System.out.println("Found: " + b.name);
            }
        }
    }

    static void addUser() {
        System.out.print("Email: ");
        String email = sc.next();
        System.out.print("Password: ");
        String pass = sc.next();
        System.out.print("Role (admin/borrower): ");
        String role = sc.next();

        users.add(new User(email, pass, role));
    }

    
    static void borrowerMenu(User user) {
        while (true) {
            System.out.println("\n--- BORROWER MENU ---");
            System.out.println("1.View Books");
            System.out.println("2.Borrow Book");
            System.out.println("3.Return Book");
            System.out.println("4.Pay Fine");
            System.out.println("5.History");
            System.out.println("6.Logout");

            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> viewBooks();
                case 2 -> borrowBook(user);
                case 3 -> returnBook(user);
                case 4 -> payFine(user);
                case 5 -> history(user);
                case 6 -> { return; }
            }
        }
    }

    static void borrowBook(User user) {
        if (user.borrowedBooks.size() >= 3) {
            System.out.println("Max 3 books only!");
            return;
        }

        if (user.deposit < 500) {
            System.out.println("Deposit below 500!");
            return;
        }

        System.out.print("Enter ISBN: ");
        String isbn = sc.next();

        for (Book b : books) {
            if (b.isbn.equals(isbn) && b.quantity > 0) {

                if (user.borrowedBooks.contains(b)) {
                    System.out.println("Already borrowed!");
                    return;
                }

                user.borrowedBooks.add(b);
                b.quantity--;
                b.borrowCount++;
                b.everBorrowed = true;

                transactions.putIfAbsent(user, new ArrayList<>());
                transactions.get(user).add(new Transaction(b, new Date()));

                user.borrowHistory.add("Borrowed " + b.name);

                System.out.println("Book Borrowed!");
                return;
            }
        }
    }

    static void returnBook(User user) {
        System.out.print("Enter ISBN: ");
        String isbn = sc.next();

        List<Transaction> tList = transactions.get(user);
        if (tList == null) return;

        for (Transaction t : tList) {
            if (t.book.isbn.equals(isbn)) {

                System.out.print("Return Date (dd/MM/yyyy): ");
                String dateStr = sc.next();

                try {
                    Date returnDate = new SimpleDateFormat("dd/MM/yyyy").parse(dateStr);
                    long diff = returnDate.getTime() - t.borrowDate.getTime();
                    long days = diff / (1000 * 60 * 60 * 24);

                    double fine = 0;
                    if (days > 15) {
                        fine = (days - 15) * 2;
                        fine = Math.min(fine, t.book.cost * 0.8);
                    }

                    user.fine += fine;
                    user.fineHistory.add("Late fine: " + fine);

                } catch (Exception e) {}

                t.book.quantity++;
                user.borrowedBooks.remove(t.book);
                System.out.println("Returned!");
                return;
            }
        }
    }

    static void payFine(User user) {
        System.out.println("Fine: " + user.fine);
        System.out.println("1.Cash 2.Deduct Deposit");
        int ch = sc.nextInt();

        if (ch == 1) user.fine = 0;
        else {
            user.deposit -= user.fine;
            user.fine = 0;
        }
    }

    static void history(User user) {
        System.out.println("Borrow History:");
        for (String s : user.borrowHistory) System.out.println(s);

        System.out.println("Fine History:");
        for (String s : user.fineHistory) System.out.println(s);
    }

    static void reports() {

        System.out.println("1.Low Quantity");
        System.out.println("2.Never Borrowed");
        System.out.println("3.Heavily Borrowed");
        System.out.println("4.Pending Returns");

        int ch = sc.nextInt();

        switch (ch) {
            case 1 -> books.stream().filter(b -> b.quantity < 2)
                    .forEach(b -> System.out.println(b.name));

            case 2 -> books.stream().filter(b -> !b.everBorrowed)
                    .forEach(b -> System.out.println(b.name));

            case 3 -> books.stream().filter(b -> b.borrowCount > 5)
                    .forEach(b -> System.out.println(b.name));

            case 4 -> {
                for (User u : users) {
                    if (!u.borrowedBooks.isEmpty())
                        System.out.println(u.email);
                }
            }
        }
    }
}