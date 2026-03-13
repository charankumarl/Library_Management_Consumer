package com.example.Library.Management.Consumer.Service;

import com.example.Library.Management.Consumer.Model.Book;
import com.example.Library.Management.Consumer.constant.Constant;
import com.example.Library.Management.Consumer.repository.BookDao;
import com.example.Library.Management.Consumer.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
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

//    @KafkaListener(topics = Constant.TOPIC_NAME_1, groupId = "library-group-1")
//    public void receiveBookFromTopic(String payload) {
//        try{
//
//            Book book = objectMapper.readValue(payload, Book.class); // Convert JSON string to Book object
//            log.info("Received Book from Kafka Topic: {}", book);   // convertValue = Object to Object
//
//            saveBook(book);
//        }
//        catch (Exception e){
//            log.error("Error in receiving message from topic {}", Constant.TOPIC_NAME_1, e);
//        }
//    }

    /**
     All of this are new consumers, 1 Listener = 1 Consumer. So multiple consumer from same group cant read same message from same partition.
     */

    @KafkaListener(topicPartitions = @TopicPartition(topic = Constant.TOPIC_NAME_1, partitions = {Constant.PARTITION1})) // To recieve message from Particular Partition
    public void recieveMesgFromPartition(String message) {

        log.info("Received Message from Kafka Topic: {}, Partition: {} ", Constant.TOPIC_NAME_1, Constant.PARTITION1);

        System.out.println("Partition 0: " + message);
    }

    @KafkaListener(topicPartitions = @TopicPartition(topic = Constant.TOPIC_NAME_1, partitions = {Constant.PARTITION0})) // To recieve message from Particular Partition
    public void recieveMesgFromPartition0(String message) {

        log.info("Received Message from Kafka Topic: {}, Partition: {} ", Constant.TOPIC_NAME_1, Constant.PARTITION0);

        System.out.println("Partition 0: " + message);
    }

    /**
     * This consume messages from only specified partitions, not other partition.
     * From same group, no other consumer can read same message from same partition. 0 & 1.
     */

//    @KafkaListener(topicPartitions = @TopicPartition(topic = Constant.TOPIC_NAME_1, partitions = {"0","1"}), groupId = "library-group-1")
//    public void receiveFromPartitions(ConsumerRecord<String, String> record) {
//        int partition = record.partition();
//        String message = record.value();
//
//        log.info("Received message from partition {}: {}", partition, message);
//    }


}
