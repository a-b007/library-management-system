import java.util.HashMap;
import java.util.Map;

public class Library {
    private int date;
    private Map<String, LibraryItem> catalog = new HashMap<>();
    private Map<String, Member> members = new HashMap<>();
    
    void addItem(LibraryItem item) {
        catalog.put(item.getId(), item);
    }

    void registerMember(Member member) {
        members.put(member.getId(), member);
    }

    


    public int getDate() {
        return date;
    }
    
}