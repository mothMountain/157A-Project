package model;

public class Book {
    private int bookId;
    private String title;
    private String genre;
    private String isbn;

    public Book (int bookId, String title, String genre, String isbn) {
        this.bookId = bookId;
        this.title = title;
        this.genre = genre;
        this.isbn = isbn;
    }

    public int getBookId() { return bookId; }
    public String getTitle() {return title; }
    public String getGenre() {return genre; }
    public String getIsbn() {return isbn; }

    @Override
    public String toString() {
        return bookId + " | " + title + " | " + genre + " | " + isbn;
    }
}
