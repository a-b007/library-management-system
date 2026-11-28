abstract class Member {
    int maxItem;
    int loanPeriod;
    int borrowed = 0;
    String id;

    public Member(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;

        if (!(other instanceof Member m))
            return false;

        return id.equals(m.getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    abstract public int getMaxItem();

    abstract public int getLoanPeriod();

    public String getId() {
        return id;
    }

    public int getBorrowed() {
        return borrowed;
    }

    public void addBorrowed() {
        borrowed += 1;
    }

    public void returnBorrowed() {
        borrowed -= 1;
    }
}

class Student extends Member {

    public Student(String id) {
        super(id);
    }

    @Override
    public int getMaxItem() {
        return 3;
    }

    @Override
    public int getLoanPeriod() {
        return 14;
    }

}

class Staff extends Member {

    public Staff(String id) {
        super(id);
    }

    @Override
    public int getMaxItem() {
        return 4;
    }

    @Override
    public int getLoanPeriod() {
        return 21;
    }
}

class Faculty extends Member {

    public Faculty(String id) {
        super(id);
    }

    @Override
    public int getMaxItem() {
        return 5;
    }

    @Override
    public int getLoanPeriod() {
        return 30;
    }
}
