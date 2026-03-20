import java.util.Date;

public class Transaction {
    Book book;
    Date borrowDate;
    Date returnDate;

    public Transaction(Book book, Date borrowDate) {
        this.book = book;
        this.borrowDate = borrowDate;
    }
}