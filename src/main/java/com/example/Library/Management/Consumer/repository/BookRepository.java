package com.example.Library.Management.Consumer.repository;

import com.example.Library.Management.Consumer.Model.Book;
import com.example.Library.Management.Consumer.Model.BookPrimaryKey;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends CassandraRepository<Book, BookPrimaryKey> {

    Book findByKey(String bookname);

    List<Book> findByCategory(String category);

    Book findByIsbn(String isbn);

    @Query("SELECT * FROM book WHERE isbn = ?0")
    Optional<Book> getBookByIsbn(String isbn);

    Optional<Book> findByKeyBidAndKeyBookname(Long bid, String bookname);
}
