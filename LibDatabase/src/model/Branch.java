package model;

public class Branch {
    private int branchId;
    private String name;
    private String address;
    private String phone;

    public Branch(int branchId, String name, String address, String phone) {
        this.branchId = branchId;
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public int getBranchId(){ return branchId; }
    public String getName() { return name; }
    public String getAddress() {return address; }
    public String getPhone() {return phone; }

    @Override
    public String toString() {
        return branchId + " | " + name + " | " + address + " | " + phone;
    }
}
