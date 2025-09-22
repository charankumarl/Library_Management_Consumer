package com.example.Library.Management.Consumer.Model;


import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyClass;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;

import java.io.Serializable;
import java.util.Objects;

@PrimaryKeyClass
public class BookPrimaryKey implements Serializable {

    @PrimaryKeyColumn(name = "bid", type = PrimaryKeyType.PARTITIONED)
    private Integer bid;

    @PrimaryKeyColumn(name = "bookname", type = PrimaryKeyType.CLUSTERED)
    private String bookname;

    public BookPrimaryKey(int bid, String bookname) {
        this.bid = bid;
        this.bookname = bookname;
    }

    // getters, setters, equals, hashCode
    public Integer getBid() {
        return bid;
    }
    public void setBid(Integer bid) {
        this.bid = bid;
    }

    public String getBookname() {
        return bookname;
    }
    public void setBookname(String bookname) {
        this.bookname = bookname;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookPrimaryKey)) return false;
        BookPrimaryKey that = (BookPrimaryKey) o;
        return Objects.equals(bid, that.bid) && Objects.equals(bookname, that.bookname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bid, bookname);

    }

    @Override
    public String toString() {
        return "BookPrimaryKey{" +
                "bid=" + bid +
                ", bookname='" + bookname + '\'' +
                '}';
    }
}
