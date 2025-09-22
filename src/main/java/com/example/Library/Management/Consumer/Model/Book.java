package com.example.Library.Management.Consumer.Model;
import jakarta.persistence.*;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;

@Table(name = "book")
public class Book {

    @PrimaryKey
    private BookPrimaryKey key;

    private String author;
    private String isbn;
    private String edition;
    private String category;
    private Integer availability;

    public Book() {
    }

    public Book(BookPrimaryKey key, String isbn, String author, String edition, String category, int availability) {
        this.key = key;
        this.isbn = isbn;
        this.author = author;
        this.edition = edition;
        this.category = category;
        this.availability = availability;
    }

    public Book(int bid, String bookname, String isbn, String author, String edition, String category, int availability) {
        this.key = new BookPrimaryKey(bid, bookname); // ✅ Wrap bid & bookname into primary key
        this.isbn = isbn;
        this.author = author;
        this.edition = edition;
        this.category = category;
        this.availability = availability;
    }

    // getters and setters
    public BookPrimaryKey getKey() {
        return key;
    }
    public void setKey(BookPrimaryKey key) {
        this.key = key;
    }

    public String getAuthor() {
        return author;
    }
    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getEdition() {
        return edition;
    }
    public void setEdition(String edition) {
        this.edition = edition;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getAvailability() {
        return availability;
    }
    public void setAvailability(Integer availability) {
        this.availability = availability;
    }

    @Override
    public String toString() {
        return "Book{" +
                "key=" + key +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", edition='" + edition + '\'' +
                ", category='" + category + '\'' +
                ", availability=" + availability +
                '}';
    }
}

