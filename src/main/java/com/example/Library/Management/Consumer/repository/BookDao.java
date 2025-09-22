package com.example.Library.Management.Consumer.repository;

import com.datastax.oss.driver.api.core.cql.Row;
import com.example.Library.Management.Consumer.*;
import com.example.Library.Management.Consumer.Model.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.cassandra.core.CassandraTemplate;
import org.springframework.data.cassandra.core.cql.CqlTemplate;
import org.springframework.data.cassandra.core.cql.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class BookDao {

    @Autowired
    private CassandraTemplate cassandraTemplate;

    @Autowired
    private CqlTemplate cqlTemplate;

    public void save(Book book) {
        String cql = "INSERT INTO books (bid, bookname, isbn, author, edition, category, availability) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        cqlTemplate.execute(cql,
                book.getKey().getBid(), book.getKey().getBookname(), book.getIsbn(),
                book.getAuthor(), book.getEdition(), book.getCategory(),
                book.getAvailability());
    }

    public void saveTest(Book book) {
        String cql = "INSERT INTO books (bid, bookname, isbn, author, edition, category, availability) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        cqlTemplate.execute(cql,
                book.getKey().getBookname(), book.getIsbn(),
                book.getAuthor(), book.getEdition(), book.getCategory(),
                book.getAvailability());
    }

    public Book findByIsbn(Integer bid, String bookname, String isbn) {
        String cql = "SELECT * FROM books WHERE bid = ? AND bookname = ? AND isbn = ? ALLOW FILTERING";

        return cqlTemplate.queryForObject(
                cql,
                new BookRowMapper(),   // use your custom mapper
                bid, bookname, isbn
        );
    }

    public List<Book> findByBid(String bookname) {
        String cql = "SELECT * FROM books WHERE bookname = ? ALLOW FILTERING";

        return cqlTemplate.query(
                cql,
                new BookRowMapper(),   // use your custom mapper
                bookname
        );
    }

    /**
     * Transaction wont work in cassandra as it is a nosql database. We have multiple options, we do Manual Rollback like how we do in production systems
     **/
    public boolean insertBooks(Book book1, Book book2) {

        List<Runnable> rollbackActions = new ArrayList<>();
        try{

            cassandraTemplate.insert(book1);
            rollbackActions.add(() -> cassandraTemplate.delete(book1));

            saveTest(book2);
            rollbackActions.add(() -> cassandraTemplate.delete(book2));

            return true;
        }
        catch (Exception e){
            // Manual rollback
            for(Runnable action : rollbackActions){
                try{
                    action.run();
                } catch (Exception ex){
                    // Log the exception
                    System.err.println("Rollback action failed: " + ex.getMessage());
                }
            }
            return false;
        }
    }
}

class BookRowMapper implements RowMapper<Book> {
    @Override
    public Book mapRow(Row row, int rowNum) {
        return new Book(
                row.getInt("bid"),
                row.getString("bookname"),
                row.getString("isbn"),
                row.getString("author"),
                row.getString("edition"),
                row.getString("category"),
                row.getInt("availability")
        );
    }
}

