import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.List;

public class Library {
    private int date;
    private Map<String, LibraryItem> catalog = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    private Map<String, Loan> loans = new HashMap<>();
    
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
        if (!(loans.containsKey(item_id))) {
            throw new ItemNotOnLoanException(item_id + " is not on loan");
        }
        Loan l = loans.get(item_id);
        Borrowable li = (Borrowable)catalog.get(item_id);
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
        .filter(item -> item.getTitle().contains(text))
        .toList();
    }

    List<Loan> getMemberLoans(String memberId) {
        return loans.values().stream()
                .filter(loan -> loan.getBorrower().getId() == memberId)
                .toList();
    }

    List<Loan> getOverdueLoans() {
        return loans.values().stream()
        .filter(loan -> loan.getDueDate() > date)
        .toList();
    }

    public int getDate() {
        return date;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        

        sc.close();
    }
    
}