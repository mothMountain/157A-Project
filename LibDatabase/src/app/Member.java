package app;

public class Member {
    private int memberID;
    private String name;
    private String contact;

    public Member(int memberID, String name, String contact){
        this.memberID = memberID;
        this.name = name;
        this.contact = contact;
    }

    public int getMemberID() { return memberID; }
    public String getName() { return name; }
    public String getContact() { return contact; }

    @Override
    public String toString(){
        return memberID + " | " + name + " | " + contact;
    }
}
