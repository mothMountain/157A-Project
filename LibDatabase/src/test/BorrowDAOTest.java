package test;

import dao.*;
import db.*;
import model.*;

import java.time.LocalDate;

public class BorrowDAOTest {

    public static void main(String[] args) throws Exception {
        BorrowDAO dao = new BorrowDAO();
        BookCopyDAO copyDao = new BookCopyDAO();

        System.out.println("--- READ: overdue right now (from the sample data) ---");
        for (BorrowRecord r : dao.getOverdue()) System.out.println(r);

        System.out.println("\n--- CREATE: member 1 checks out copy 1 today ---");
        int rec1 = dao.checkoutBook(1, 1);
        System.out.println(dao.getRecordById(rec1));
        System.out.println(copyDao.getCopyById(1));

        System.out.println("\n--- Rule check: copy 1 again (should be refused) ---");
        try {
            dao.checkoutBook(2, 1);
        } catch (IllegalStateException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        System.out.println("\n--- UPDATE: renew record " + rec1 + " ---");
        System.out.println("New due date: " + dao.renewLoan(rec1));

        System.out.println("\n--- CREATE (return): copy 1 back on time at branch 2 ---");
        System.out.println("Fine: $" + dao.returnBook(rec1, 2));
        System.out.println(dao.getRecordById(rec1));
        System.out.println(copyDao.getCopyById(1));

        System.out.println("\n--- Overdue case: copy 2 checked out 20 days ago, returned today ---");
        int rec2 = dao.checkoutBook(1, 2, LocalDate.now().minusDays(20));
        System.out.println(dao.getRecordById(rec2));
        System.out.println("Fine: $" + dao.returnBook(rec2, 2) + "  (6 days late x $0.25)");

        System.out.println("\n--- DELETE: remove the two test records ---");
        System.out.println("Deleted " + rec1 + "? " + dao.deleteRecord(rec1));
        System.out.println("Deleted " + rec2 + "? " + dao.deleteRecord(rec2));
        copyDao.moveCopy(1, 1);   // put copy 1 back at Central Library
        System.out.println(copyDao.getCopyById(1));
    }

}
