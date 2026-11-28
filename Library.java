import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import Exceptions.BorrowLimitExceededException;
import Exceptions.ItemNotAvailableException;
import Exceptions.ItemNotFoundException;
import Exceptions.ItemNotOnLoanException;
import Exceptions.MemberNotFoundException;

public class Library {
    private static int date = 0;
    private static Map<String, LibraryItem> catalog = new HashMap<>();
    private static Map<String, Member> members = new HashMap<>();
    private static Map<String, Loan> loans = new HashMap<>();

    void addItem(LibraryItem item) {
        catalog.put(item.getId(), item);
    }

    void registerMember(Member member) {
        members.put(member.getId(), member);
    }

    int issueItem(Member member, LibraryItem item) throws ItemNotAvailableException, BorrowLimitExceededException {
        Loan loan = new Loan(member, item, date);
        loans.put(item.getId(), loan);
        return loan.getDueDate();
    }

    int returnItem(LibraryItem item) throws ItemNotOnLoanException {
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
        return fine;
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

    void advance(int days) {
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

    public static void main(String[] args) {
        Library library = new Library();

        try (Scanner sc = new Scanner(System.in)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty())
                    continue;

                String[] command = line.split("\\|");
                try {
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
                                throw new ItemNotFoundException(item_id);
                            }
                            int fine = library.returnItem(catalog.get(item_id));
                            System.out.println("OK fine " + fine);
                        }

                        case "ADVANCE" -> {
                            int days = Integer.parseInt(command[1]);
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
                            List<Loan> loan_list = library.getMemberLoans(command[1]);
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