package com.example.Library.Management.Consumer.Service;

import com.example.Library.Management.Consumer.Model.Book;
import com.example.Library.Management.Consumer.constant.Constant;
import com.example.Library.Management.Consumer.repository.BookDao;
import com.example.Library.Management.Consumer.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class BookService {

    @Autowired
    private BookRepository bookCassandraRepository;

    @Autowired
    private BookDao bookDao;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    public List<Book> getAllBooks() {
        return bookCassandraRepository.findAll();
    }

    public Book saveBook(Book cassandraBook){

        try {
            bookCassandraRepository.save(cassandraBook);
        }
        catch (Exception e) {
            throw new RuntimeException("Error saving book to Cassandra");
        }

        return cassandraBook;
    }

    // Get Book by bid + bookname
    public Optional<Book> getBook(Long bid, String bookname) {
        return bookCassandraRepository.findByKeyBidAndKeyBookname(bid, bookname);
    }

    public Book findBookByIsbn(Integer bid, String bookname, String isbn) {
        return bookDao.findByIsbn(bid, bookname, isbn);
    }

    public List<Book> findBookByBid( String bookname) {
        return bookDao.findByBid(bookname);
    }

    /**
     * Transaction wont work in cassandra as it is a nosql database. We have multiple options, we do Manual Rollback like how we do in production systems
     **/

    public boolean insertBooks(Book book1, Book book2) {
        return bookDao.insertBooks(book1, book2);
    }

    @KafkaListener(topics = Constant.TOPIC_NAME_1, groupId = "library-management-group")
    public void receiveBookFromTopic(String payload) {
        try{
            Book book = objectMapper.readValue(payload, Book.class); // Convert JSON string to Book object
            log.info("Received Book from Kafka Topic: {}", book);   // convertValue = Object to Object

            saveBook(book);
        }
        catch (Exception e){
            log.error("Error in receiving message from topic {}", Constant.TOPIC_NAME_1, e);
        }
    }

    @KafkaListener(topicPartitions = @TopicPartition(topic = Constant.TOPIC_NAME_1, partitions = {Constant.PARTITION0})) // To recieve message from Particular Partition
    public void recieveMesgFromPartition(String message) {

        log.info("Received Message from Kafka Topic: {}, Partition: {} ", Constant.TOPIC_NAME_1, Constant.PARTITION0);

        System.out.println("Partition 0: " + message);
    }

}
