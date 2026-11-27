abstract class Member {
    int maxItem;
    int loanPeriod;
    String id;

    abstract public int getMaxItem();

    abstract public int getLoanPeriod();

    public String getId() {
        return id;
    }
}

class Student extends Member {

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
    @Override 
    public int getMaxItem() {
        return 5;
    }

    @Override 
    public int getLoanPeriod() {
        return 30;
    }
}
