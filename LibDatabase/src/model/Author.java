package model;

public class Author {
    private int authorId;
    private String firstName;
    private String lastName;
    private String bio;

    public Author(int authorId, String firstName, String lastName, String bio) {
        this.authorId = authorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.bio = bio;
    }

    public int getAuthorId()     { return authorId; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getBio()       { return bio; }

    @Override
    public String toString() {
        return authorId + " | " + firstName + " " + lastName + " | " + bio;
    }
}
