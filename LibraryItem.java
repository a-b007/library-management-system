import java.util.ArrayDeque;
import java.util.Queue;

import Exceptions.ItemNotAvailableException;
import Exceptions.ReservationNotAllowedException;

abstract class LibraryItem {
    String id;
    String title;

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;

        if (!(other instanceof LibraryItem l))
            return false;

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

    void returnItem();

    boolean isAvailable();

    void addReservation(Member member) throws ReservationNotAllowedException;

    Queue<Member> getReservations();

    int getFineRate();

}

class Book extends LibraryItem implements Borrowable {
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
    public void returnItem() {
        available = true;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void addReservation(Member member) throws ReservationNotAllowedException {
        if (available) {
            throw new ReservationNotAllowedException(id + " is available");
        }
        if (reservation.contains(member)) {
            throw new ReservationNotAllowedException(member.getId() + " already reserved " + id);
        }
        reservation.add(member);
    }

    @Override
    public Queue<Member> getReservations() {
        return reservation;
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
    public void returnItem() {
        available = true;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void addReservation(Member member) throws ReservationNotAllowedException {
        if (available) {
            throw new ReservationNotAllowedException(id + " is available");
        }
        if (reservation.contains(member)) {
            throw new ReservationNotAllowedException(member.getId() + " already reserved " + id);
        }
        reservation.add(member);
    }

    @Override
    public Queue<Member> getReservations() {
        return reservation;
    }

    @Override
    public int getFineRate() {
        return fineRate;
    }

}

class Reference extends LibraryItem {
    String author;

    Reference(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }
}