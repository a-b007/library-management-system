import java.util.ArrayDeque;
import java.util.Queue;

abstract class LibraryItem {
    String id;
    String title;

    @Override 
    public boolean equals(Object other) {
        if (this == other)  return true;

        if (!(other instanceof LibraryItem l)) return false;

        return id.equals(l.getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    String getId() {
        return id;
    }

    String getTitle() {
        return title;
    }
    
} 

interface Borrowable {
    void borrowItem() throws ItemNotAvailableException;
    void returnItem() throws ItemNotOnLoanException;
    boolean isAvailable();
    void addReservation(Member member) throws ItemNotOnLoanException;
    int getFineRate();
    
}

class Book extends LibraryItem implements Borrowable{
    private String author;
    private boolean available = true;
    private Queue<Member> reservation = new ArrayDeque<>();
    private static final int fineRate = 2;


    public Book(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    @Override 
    public void borrowItem() throws ItemNotAvailableException {
        if (!available) {
            throw new ItemNotAvailableException(id + " is on loan");
        }
        available = false;

    }

    @Override
    public void returnItem() throws ItemNotOnLoanException{
        if (available) {
            throw new ItemNotOnLoanException(id + " is not on loan");
        }
        available = true;
    }

    @Override 
    public boolean isAvailable() {
        return available;
    }

    @Override 
    public void addReservation(Member member) throws ItemNotOnLoanException{
        if (available) {
            throw new ItemNotOnLoanException(id + " is not on loan");
        }
        reservation.add(member);
    }

    @Override 
    public int getFineRate() {
        return fineRate;
    }

}

class Magazine extends LibraryItem implements Borrowable {
    private String issue;
    private boolean available = true;
    private Queue<Member> reservation = new ArrayDeque<>();
    private static final int fineRate = 1;


    public Magazine(String id, String title, String issue) {
        super(id, title);
        this.issue = issue;
    }

    public String getIssue() {
        return issue;
    }

    @Override 
    public void borrowItem() throws ItemNotAvailableException {
        if (!available) {
            throw new ItemNotAvailableException(id + " is on loan");
        }
        available = false;

    }

    @Override
    public void returnItem() throws ItemNotOnLoanException{
        if (available) {
            throw new ItemNotOnLoanException(id + " is not on loan");
        }
        available = true;
    }

    @Override 
    public boolean isAvailable() {
        return available;
    }

    @Override 
    public void addReservation(Member member) throws ItemNotOnLoanException{
        if (available) {
            throw new ItemNotOnLoanException(id + " is not on loan");
        }
        reservation.add(member);
    }

    @Override 
    public int getFineRate() {
        return fineRate;
    }

}

class ReferenceBook extends LibraryItem {
    String author;

    ReferenceBook(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }
}

