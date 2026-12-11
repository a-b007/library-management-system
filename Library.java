import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import Exceptions.BorrowLimitExceededException;
import Exceptions.ItemNotAvailableException;
import Exceptions.ItemNotFoundException;
import Exceptions.ItemNotOnLoanException;
import Exceptions.MemberNotFoundException;
import Exceptions.NegativeDaysException;
import Exceptions.ReservationNotAllowedException;

public class Library {
    private static int date = 0;
    private static Map<String, LibraryItem> catalog = new HashMap<>();
    private static Map<String, Member> members = new HashMap<>();
    private static Map<String, Loan> loans = new HashMap<>();

    void addItem(LibraryItem item) {
        if (catalog.containsKey(item.getId())) {
            throw new IllegalArgumentException("item " + item.getId() + " already exists");
        }
        catalog.put(item.getId(), item);
    }

    void registerMember(Member member) {
        if (members.containsKey(member.getId())) {
            throw new IllegalArgumentException("member " + member.getId() + " already exists");
        }
        members.put(member.getId(), member);
    }

    int issueItem(Member member, LibraryItem item) throws ItemNotAvailableException, BorrowLimitExceededException {
        Loan loan = new Loan(member, item, date);
        loans.put(item.getId(), loan);
        return loan.getDueDate();
    }

    int returnItem(LibraryItem item)
            throws ItemNotOnLoanException, ItemNotAvailableException, BorrowLimitExceededException {
        String item_id = item.getId();
        if (!loans.containsKey(item_id)) {
            throw new ItemNotOnLoanException(item_id + " is not on loan");
        }
        Loan l = loans.get(item_id);
        Borrowable li = (Borrowable) catalog.get(item_id);
        Member m = l.getBorrower();
        li.returnItem();
        m.returnBorrowed();

        int fine = l.calculateFine(date);
        loans.remove(item_id);

        // issue to the first waiting member who is below their limit
        Iterator<Member> waiting = li.getReservations().iterator();
        while (waiting.hasNext()) {
            Member next = waiting.next();
            if (next.getBorrowed() < next.getMaxItem()) {
                waiting.remove();
                loans.put(item_id, new Loan(next, item, date));
                break;
            }
        }
        return fine;
    }

    void reserveItem(Member member, LibraryItem item)
            throws ItemNotAvailableException, ReservationNotAllowedException {
        if (!(item instanceof Borrowable b)) {
            throw new ItemNotAvailableException(item.getId() + " cannot be borrowed");
        }
        Loan current = loans.get(item.getId());
        if (current != null && current.getBorrower().equals(member)) {
            throw new ReservationNotAllowedException(member.getId() + " already has " + item.getId());
        }
        b.addReservation(member); // throws if available or already reserved
    }

    Map<String, LibraryItem> getCatalog() {
        return catalog;
    }

    Map<String, Member> getMembers() {
        return members;
    }

    Map<String, Loan> getLoans() {
        return loans;
    }

    List<LibraryItem> search(String text) {
        return catalog.values().stream()
                .filter(item -> item.getTitle().toLowerCase().contains(text.toLowerCase()))
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    List<Loan> getMemberLoans(String memberId) {
        return loans.values().stream()
                .filter(loan -> loan.getBorrower().getId().equals(memberId))
                .sorted(Comparator.comparing(Loan::getDueDate)
                        .thenComparing(loan -> loan.getItem().getId()))
                .toList();
    }

    List<Loan> getOverdueLoans() {
        return loans.values().stream()
                .filter(loan -> loan.getDueDate() < date)
                .sorted(Comparator.comparingInt((Loan loan) -> date - loan.getDueDate()).reversed()
                        .thenComparing(loan -> loan.getItem().getId()))
                .toList();
    }

    void advance(int days) throws NegativeDaysException {
        if (days < 0) throw new NegativeDaysException("Cannot advance by negative days");
        date += days;
    }

    public int getDate() {
        return date;
    }

    static String formatStatus(LibraryItem item, Member member) {
        if (!(item instanceof Borrowable i)) {
            return "NOT_BORROWABLE";
        }
        if (i.isAvailable()) {
            return "AVAILABLE";
        }
        return "ON_LOAN|" + member.getId();
    }

    // Checks the argument count and that no argument is blank.
    static void validateArgs(String[] command, int expected) {
        if (command.length - 1 != expected) {
            throw new IllegalArgumentException(
                    command[0] + " expects " + expected + " argument" + (expected == 1 ? "" : "s"));
        }
        for (int i = 1; i < command.length; i++) {
            if (command[i].isEmpty()) {
                throw new IllegalArgumentException(command[0] + " arguments must not be empty");
            }
        }
    }

    public static void main(String[] args) {
        Library library = new Library();

        try (Scanner sc = new Scanner(System.in)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty())
                    continue;

                String[] command = line.split("\\|", -1); // -1 keeps trailing empty fields
                for (int i = 0; i < command.length; i++) {
                    command[i] = command[i].trim();
                }
                try {
                    int expectedArgs = switch (command[0]) {
                        case "ADD_BOOK", "ADD_MAGAZINE", "ADD_REFERENCE", "ADD_MEMBER" -> 3;
                        case "BORROW", "RESERVE" -> 2;
                        case "RETURN", "ADVANCE", "SEARCH", "LOANS" -> 1;
                        case "OVERDUE", "INVENTORY" -> 0;
                        default -> throw new IllegalArgumentException("unknown command " + command[0]);
                    };
                    validateArgs(command, expectedArgs);

                    switch (command[0]) {
                        case "ADD_BOOK" -> {
                            LibraryItem li = new Book(command[1], command[2], command[3]);
                            library.addItem(li);
                            System.out.println("OK");
                        }

                        case "ADD_MAGAZINE" -> {
                            LibraryItem li = new Magazine(command[1], command[2], command[3]);
                            library.addItem(li);
                            System.out.println("OK");
                        }

                        case "ADD_REFERENCE" -> {
                            LibraryItem li = new Reference(command[1], command[2], command[3]);
                            library.addItem(li);
                            System.out.println("OK");
                        }

                        case "ADD_MEMBER" -> {
                            Member m = switch (command[3]) {
                                case "STUDENT" -> new Student(command[1]);
                                case "STAFF" -> new Staff(command[1]);
                                case "FACULTY" -> new Faculty(command[1]);
                                default -> throw new IllegalArgumentException("Unknown member role: " + command[3]);
                            };
                            library.registerMember(m);
                            System.out.println("OK");
                        }

                        case "BORROW" -> {
                            String item_id = command[2], member_id = command[1];
                            if (!catalog.containsKey(item_id)) {
                                throw new ItemNotFoundException("item " + item_id + " not found");
                            }
                            if (!members.containsKey(member_id)) {
                                throw new MemberNotFoundException("member " + member_id + " not found");
                            }
                            int dueDate = library.issueItem(members.get(member_id), catalog.get(item_id));
                            System.out.println("OK due on day " + dueDate);
                        }

                        case "RETURN" -> {
                            String item_id = command[1];
                            if (!catalog.containsKey(item_id)) {
                                throw new ItemNotFoundException("item " + item_id + " not found");
                            }
                            int fine = library.returnItem(catalog.get(item_id));
                            Loan next = loans.get(item_id); // non-null only if a waiting member got it
                            if (next == null) {
                                System.out.println("OK fine " + fine);
                            } else {
                                System.out.println("OK fine " + fine + ", issued to "
                                        + next.getBorrower().getId() + " due on day " + next.getDueDate());
                            }
                        }

                        case "RESERVE" -> {
                            String member_id = command[1], item_id = command[2];
                            if (!catalog.containsKey(item_id)) {
                                throw new ItemNotFoundException("item " + item_id + " not found");
                            }
                            if (!members.containsKey(member_id)) {
                                throw new MemberNotFoundException("member " + member_id + " not found");
                            }
                            library.reserveItem(members.get(member_id), catalog.get(item_id));
                            System.out.println("OK reserved");
                        }

                        case "ADVANCE" -> {
                            int days;
                            try {
                                days = Integer.parseInt(command[1]);
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("days must be a whole number");
                            }
                            if (days < 0) {
                                throw new IllegalArgumentException("days must not be negative");
                            }
                            library.advance(days);
                            System.out.println("OK today is day " + date);
                        }

                        case "SEARCH" -> {
                            List<LibraryItem> search_list = library.search(command[1]);
                            if (search_list.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                search_list.forEach(item -> System.out.println(
                                        item.getId() + "|" + item.getClass().getSimpleName().toUpperCase() + "|"
                                                + item.getTitle()));
                            }
                        }

                        case "LOANS" -> {
                            String member_id = command[1];
                            if (!(members.containsKey(member_id))) {
                                throw new MemberNotFoundException("member " + member_id + " not found");
                            }
                            List<Loan> loan_list = library.getMemberLoans(member_id);
                            if (loan_list.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                loan_list.forEach(loan -> System.out
                                        .println(loan.getItem().getId() + "|" + loan.getItem().getTitle() + "|"
                                                + loan.getDueDate()));
                            }
                        }

                        case "OVERDUE" -> {
                            List<Loan> loan_list = library.getOverdueLoans();
                            if (loan_list.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                loan_list.forEach(loan -> System.out
                                        .println(loan.getItem().getId() + "|" + loan.getBorrower().getId() + "|"
                                                + (date - loan.getDueDate()) + "|" + loan.calculateFine(date)));
                            }
                        }

                        case "INVENTORY" -> {
                            if (catalog.isEmpty()) {
                                System.out.println("NONE");
                            } else {
                                catalog.values().stream()
                                        .sorted(Comparator.comparing(LibraryItem::getId))
                                        .forEach(item -> {
                                            Loan activeLoan = loans.get(item.getId());
                                            Member borrower = activeLoan != null ? activeLoan.getBorrower() : null;
                                            System.out.println(
                                                    item.getId() + "|" + item.getClass().getSimpleName().toUpperCase()
                                                            + "|"
                                                            + formatStatus(item, borrower));
                                        });
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println("ERROR " + e.getMessage());
                }
            }
        }
    }
}