package test;

import dao.*;
import db.*;
import model.*;

public class BookDAOTest {
    public static void main(String[] args) throws Exception {
        BookDAO dao = new BookDAO();
        String testIsbn = "978-0000000001";

        System.out.println("--- CREATE ---");
        dao.addBook("Test Book", "Testing", testIsbn);

        System.out.println("--- READ (all) ---");
        for (Book b : dao.getAllBooks()) System.out.println(b);

        System.out.println("--- READ (by ISBN) ---");
        Book added = dao.getBookByIsbn(testIsbn);
        System.out.println(added);

        System.out.println("--- UPDATE ---");
        dao.updateBook(added.getBookId(), "Updated Book", "Fiction", testIsbn);
        System.out.println(dao.getBookByIsbn(testIsbn));

        System.out.println("--- DELETE ---");
        System.out.println("Deleted? " + dao.deleteBook(added.getBookId()));
        System.out.println("Still there? " + dao.getBookByIsbn(testIsbn));   // should print null

        System.out.println("--- READ (search 'code') ---");          // ← new lines here
        for (Book b : dao.searchBooks("code")) System.out.println(b);
    }
}
