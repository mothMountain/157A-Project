package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Fine {
    private int fineId;
    private int recordId;
    private String memberName;
    private String title;
    private String fineType;
    private BigDecimal amount;
    private LocalDate issueDate;
    private LocalDate paymentDate;
    private String paymentMethod;

    public Fine(int fineId, int recordId, String memberName, String title, String fineType,
                BigDecimal amount, LocalDate issueDate, LocalDate paymentDate, String paymentMethod) {
        this.fineId = fineId;
        this.recordId = recordId;
        this.memberName = memberName;
        this.title = title;
        this.fineType = fineType;
        this.amount = amount;
        this.issueDate = issueDate;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }

    public int getFineId()            { return fineId; }
    public int getRecordId()          { return recordId; }
    public String getMemberName()     { return memberName; }
    public String getTitle()          { return title; }
    public String getFineType()       { return fineType; }
    public BigDecimal getAmount()     { return amount; }
    public LocalDate getIssueDate()   { return issueDate; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getPaymentMethod()  { return paymentMethod; }

    public boolean isPaid() {
        return paymentDate != null;
    }

    @Override
    public String toString() {
        return "Fine " + fineId + " | " + memberName + " | " + title + " | " + fineType
                + " | $" + amount + " | issued " + issueDate + " | "
                + (isPaid() ? "PAID " + paymentDate + " (" + paymentMethod + ")" : "UNPAID");
    }
}
