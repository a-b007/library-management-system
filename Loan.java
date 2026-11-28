import java.util.Objects;

import Exceptions.BorrowLimitExceededException;
import Exceptions.ItemNotAvailableException;

public class Loan {
    Member borrower;
    Borrowable borrowable;
    LibraryItem item;
    int borrowDate;
    int dueDate;

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Loan l))
            return false;

        return (borrower.equals(l.getBorrower()) && item.equals(l.getItem()));
    }

    @Override
    public int hashCode() {
        return Objects.hash(borrower, item);
    }

    public Loan(Member borrower, LibraryItem item, int date)
            throws ItemNotAvailableException, BorrowLimitExceededException {
        if (!(item instanceof Borrowable)) {
            throw new ItemNotAvailableException(item.getId() + " cannot be borrowed");
        }

        if (borrower.getBorrowed() >= borrower.getMaxItem()) {
            throw new BorrowLimitExceededException(
                    borrower.getId() + " has reached the limit of " + borrower.getMaxItem());
        }

        this.borrower = borrower;
        this.item = item;
        this.borrowable = (Borrowable) item;

        borrower.addBorrowed();
        borrowable.borrowItem();

        borrowDate = date;
        dueDate = date + borrower.getLoanPeriod();
    }

    public Member getBorrower() {
        return borrower;
    }

    public LibraryItem getItem() {
        return item;
    }

    public int getBorrowDate() {
        return borrowDate;
    }

    public int getDueDate() {
        return dueDate;
    }

    public int calculateFine(int date) {

        if (date > dueDate) {
            if (item instanceof Book b) {
                return b.getFineRate() * (date - dueDate);
            }

            else if (item instanceof Magazine m) {
                return m.getFineRate() * (date - dueDate);
            }
        }
        return 0;
    }

    public int daysLate(int date) {
        return Math.max(0, date - dueDate);
    }

}
