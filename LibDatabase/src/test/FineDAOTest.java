package test;

import dao.*;
import db.*;
import model.*;

import java.math.BigDecimal;

public class FineDAOTest {
    public static void main(String[] args) throws Exception {
        FineDAO dao = new FineDAO();

        System.out.println("--- READ: unpaid fines (from the sample data) ---");
        for (Fine f : dao.getUnpaidFines()) System.out.println(f);

        System.out.println("\n--- READ: Priya Patel's (member 3) unpaid total ---");
        System.out.println("$" + dao.getUnpaidTotal(3));

        System.out.println("\n--- CREATE: $10.00 Damage fine on borrow record 1 ---");
        int fineId = dao.addFine(1, "Damage", new BigDecimal("10.00"));
        System.out.println(dao.getFineById(fineId));

        System.out.println("\n--- Rule check: a $0 fine (should be refused) ---");
        try {
            dao.addFine(1, "Damage", BigDecimal.ZERO);
        } catch (IllegalArgumentException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        System.out.println("\n--- UPDATE: lower it to $7.50 ---");
        dao.updateFine(fineId, "Damage", new BigDecimal("7.50"));
        System.out.println(dao.getFineById(fineId));

        System.out.println("\n--- CREATE (payment): pay it by Card ---");
        dao.payFine(fineId, "Card");
        System.out.println(dao.getFineById(fineId));

        System.out.println("\n--- Rule check: pay it again (should be refused) ---");
        try {
            dao.payFine(fineId, "Cash");
        } catch (IllegalStateException e) {
            System.out.println("Refused: " + e.getMessage());
        }

        System.out.println("\n--- DELETE ---");
        System.out.println("Deleted? " + dao.deleteFine(fineId));
        System.out.println("Still there? " + dao.getFineById(fineId));   // should print null
    }
}