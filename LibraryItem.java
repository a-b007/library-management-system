import java.util.ArrayDeque;
import java.util.Queue;

abstract class LibraryItem {
    private String id;
    private String title;

    String getId() {
        return id;
    }

    String getTitle() {
        return title;
    }
    
} 

interface Borrowable {
    void borrowItem();
    void returnItem();
    boolean isAvailable();
    int getBorrowDate();
    void addReservation(Member member);
    int getFineRate();
    
}

class Book extends LibraryItem implements Borrowable{
    private String author;
    private boolean available;
    private Queue<Member> reservation = new ArrayDeque<>();
    private static final int fineRate = 2;
    private int borrowDate;

    @Override 
    public void borrowItem() {
        if (!available) {
            throw new ItemNotAvailableException();
        }
    }
}

class Magazine extends LibraryItem implements Borrowable {

}

class ReferenceBook extends LibraryItem {

}

