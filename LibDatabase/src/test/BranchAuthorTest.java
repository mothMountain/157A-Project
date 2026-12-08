package test;

import dao.*;
import db.*;
import model.*;

public class BranchAuthorTest {
    public static void main(String[] args) throws Exception {

        // ===================== BRANCH =====================
        BranchDAO branchDao = new BranchDAO();

        // Clean up leftovers from any earlier crashed run
        for (Branch b : branchDao.searchBranches("Test Branch"))   branchDao.deleteBranch(b.getBranchId());
        for (Branch b : branchDao.searchBranches("Updated Branch")) branchDao.deleteBranch(b.getBranchId());

        System.out.println("=== BRANCH: CREATE ===");
        branchDao.addBranch("Test Branch", "1 Test St, San Jose, CA", "408-555-9999");

        System.out.println("=== BRANCH: READ (all) ===");
        for (Branch b : branchDao.getAllBranches()) System.out.println(b);

        System.out.println("=== BRANCH: READ (search) ===");
        Branch branch = branchDao.searchBranches("Test Branch").get(0);
        System.out.println(branch);

        System.out.println("=== BRANCH: UPDATE ===");
        branchDao.updateBranch(branch.getBranchId(), "Updated Branch", "2 New Ave, San Jose, CA", "408-555-8888");
        System.out.println(branchDao.searchBranches("Updated Branch"));

        System.out.println("=== BRANCH: DELETE ===");
        System.out.println("Deleted? " + branchDao.deleteBranch(branch.getBranchId()));
        System.out.println("Still there? " + branchDao.searchBranches("Updated Branch"));   // should print []

        // ===================== AUTHORS =====================
        AuthorDAO authorDao = new AuthorDAO();

        for (Author a : authorDao.searchAuthors("Testauthor")) authorDao.deleteAuthor(a.getAuthorId());

        System.out.println("\n=== AUTHOR: CREATE ===");
        authorDao.addAuthor("Tess", "Testauthor", "A made-up author for testing.");

        System.out.println("=== AUTHOR: READ (all) ===");
        for (Author a : authorDao.getAllAuthors()) System.out.println(a);

        System.out.println("=== AUTHOR: READ (search) ===");
        Author author = authorDao.searchAuthors("Testauthor").get(0);
        System.out.println(author);

        System.out.println("=== AUTHOR: UPDATE ===");
        authorDao.updateAuthor(author.getAuthorId(), "Tessa", "Testauthor", "Bio has been updated.");
        System.out.println(authorDao.searchAuthors("Testauthor"));

        System.out.println("=== AUTHOR: DELETE ===");
        System.out.println("Deleted? " + authorDao.deleteAuthor(author.getAuthorId()));
        System.out.println("Still there? " + authorDao.searchAuthors("Testauthor"));   // should print []
    }
}
