package test;

import dao.*;
import db.*;
import model.*;

public class MemberDAOTest {
    public static void main(String[] args) throws Exception {
        MemberDAO dao = new MemberDAO();

        System.out.println("--- CREATE ---");
        dao.addMember("Test Person", "test.person@example.com");

        System.out.println("--- READ (all) ---");
        for (Member m : dao.getAllMembers()) System.out.println(m);

        System.out.println("--- READ (search 'test') ---");
        Member added = dao.searchMembers("test").get(0);
        System.out.println(added);

        System.out.println("--- UPDATE ---");
        dao.updateMember(added.getMemberId(), "Updated Person", "updated@example.com");
        System.out.println(dao.searchMembers("updated"));

        System.out.println("--- DELETE ---");
        System.out.println("Deleted? " + dao.deleteMember(added.getMemberId()));
        System.out.println("Still there? " + dao.searchMembers("updated"));   // should print []
    }
}
