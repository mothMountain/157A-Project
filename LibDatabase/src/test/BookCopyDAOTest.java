package test;

import dao.*;
import db.*;
import model.*;

public class BookCopyDAOTest {
    public static void main(String[] args) throws Exception {
        BookCopyDAO dao = new BookCopyDAO();

        System.out.println("--- READ: which branches have book 1? ---");
        for (BookCopy c : dao.getCopiesByBook(1)) System.out.println(c);

        System.out.println("--- CREATE: add a copy of book 1 at branch 5 ---");
        int newId = dao.addCopy(1, 5);
        System.out.println(dao.getCopyById(newId));

        System.out.println("--- UPDATE: move it to branch 6 ---");
        dao.moveCopy(newId, 6);
        System.out.println(dao.getCopyById(newId));

        System.out.println("--- DELETE ---");
        System.out.println("Deleted? " + dao.deleteCopy(newId));
        System.out.println("Still there? " + dao.getCopyById(newId));   // should print null

        System.out.println("--- READ: book 1 again (back to the original copies) ---");
        for (BookCopy c : dao.getCopiesByBook(1)) System.out.println(c);
    }
}
