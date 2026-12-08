package model;

import java.time.LocalDate;

public class BorrowRecord {
    private int recordId;
    private int memberId;
    private String memberName;
    private int copyId;
    private String title;
    private String checkoutBranchName;
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private String returnBranchName;
    private LocalDate returnDate;

    public BorrowRecord(int recordId, int memberId, String memberName, int copyId, String title,
                        String checkoutBranchName, LocalDate checkoutDate, LocalDate dueDate,
                        String returnBranchName, LocalDate returnDate) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.copyId = copyId;
        this.title = title;
        this.checkoutBranchName = checkoutBranchName;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.returnBranchName = returnBranchName;
        this.returnDate = returnDate;
    }

    public int getRecordId()              { return recordId; }
    public int getMemberId()              { return memberId; }
    public String getMemberName()         { return memberName; }
    public int getCopyId()                { return copyId; }
    public String getTitle()              { return title; }
    public String getCheckoutBranchName() { return checkoutBranchName; }
    public LocalDate getCheckoutDate()    { return checkoutDate; }
    public LocalDate getDueDate()         { return dueDate; }
    public String getReturnBranchName()   { return returnBranchName; }
    public LocalDate getReturnDate()      { return returnDate; }


    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue() {
        return !isReturned() && LocalDate.now().isAfter(dueDate);
    }

    public String getStatus() {
        if (isReturned()) return "Returned " + returnDate + " at " + returnBranchName;
        return isOverdue() ? "OVERDUE" : "Checked out";
    }

    @Override
    public String toString() {
        return "Record " + recordId + " | " + memberName + " | Copy " + copyId + " " + title
                + " | out " + checkoutDate + " from " + checkoutBranchName
                + " | due " + dueDate + " | " + getStatus();
    }
}
