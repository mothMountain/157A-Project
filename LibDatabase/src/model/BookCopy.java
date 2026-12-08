package model;

public class BookCopy {
    private int copyId;
    private int bookId;
    private String title;
    private int branchId;
    private String branchName;
    private boolean available;

    public BookCopy(int copyId, int bookId, String title, int branchId, String branchName, boolean available) {
        this.copyId = copyId;
        this.bookId = bookId;
        this.title = title;
        this.branchId = branchId;
        this.branchName = branchName;
        this.available = available;
    }

    public int getCopyId()        { return copyId; }
    public int getBookId()        { return bookId; }
    public String getTitle()      { return title; }
    public int getBranchId()      { return branchId; }
    public String getBranchName() { return branchName; }
    public boolean isAvailable()  { return available; }

    @Override
    public String toString() {
        return "Copy " + copyId + " | " + title + " | " + branchName
                + " | " + (available ? "Available" : "Checked out");
    }

}
