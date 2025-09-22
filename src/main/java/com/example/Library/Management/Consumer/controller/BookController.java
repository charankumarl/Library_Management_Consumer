package com.example.Library.Management.Consumer.controller;

import com.example.Library.Management.Consumer.Model.Book;
import com.example.Library.Management.Consumer.Service.BookService;
import com.example.Library.Management.Consumer.constant.Constant;
import com.example.Library.Management.Consumer.repository.BookRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Log4j2
public class BookController {

    @Autowired
    private BookService bookServiceForCassandra;

    @GetMapping("/cassandrabooks")
    public ResponseEntity<?> getAllBooks() {

        List<Book> AllBooks = bookServiceForCassandra.getAllBooks();

        return ResponseEntity.ok(AllBooks);

    }

    @PostMapping("/cassandrabooks")
    public ResponseEntity<?> AddBook(@RequestBody Book book){

        log.info("Adding new Books to Cassandra amd Sending Book Details to Kafka Topic {}", Constant.TOPIC_NAME_1);

        Book saved = bookServiceForCassandra.saveBook(book);

        return ResponseEntity.ok().body(book);
    }

    @GetMapping(value = "/cassandrabooks/{bid}/{bookname}/{isbn}")
    public ResponseEntity<?> getBooksByIsbn(
            @PathVariable Integer bid,
            @PathVariable String bookname,
            @PathVariable String isbn
    ) {

        Book book = bookServiceForCassandra.findBookByIsbn(bid, bookname, isbn);
        if (book != null) {
            return ResponseEntity.ok(book);
        } else {
            return ResponseEntity.notFound().build();
        }

    }

    @GetMapping(value = "/cassandrabooks", params = "bookname")
    public ResponseEntity<?> getBooksByName(
            @RequestParam String bookname
    ) {

        List<Book> book = bookServiceForCassandra.findBookByBid(bookname);
        if (book != null) {
            return ResponseEntity.ok(book);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/cassandrabookstransaction")
    public ResponseEntity<?> AddBookTransaction(
            @RequestBody List<Book> books)
    {
        bookServiceForCassandra.insertBooks(books.get(0), books.get(1));
        return ResponseEntity.ok().build();
    }
}
