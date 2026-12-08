package model;

public class Member {
    private int memberId;
    private String name;
    private String contact;

    public Member(int memberId, String name, String contact){
        this.memberId = memberId;
        this.name = name;
        this.contact = contact;
    }

    public int getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getContact() { return contact; }

    @Override
    public String toString(){
        return memberId + " | " + name + " | " + contact;
    }
}
