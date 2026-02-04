package com.fstm.fstcenter.domain.model;


import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;


@Entity()
@Table(name = "book_copies")
public class BookCopy {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;
    
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name="book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    protected BookCopy()
    {
    }



    public BookCopy(Book book)
    {
        this.id = UUID.randomUUID();
        this.book = book;
        this.status = Status.AVAILABLE;
    }


    public UUID getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }

    public void markAsLoaned() {
        if (status == Status.LOANED)
            throw new IllegalStateException("Book copy is already loaned");

        this.status = Status.LOANED;
    }
    

     @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookCopy)) return false;
        BookCopy copy = (BookCopy) o;
        return id != null && id.equals(copy.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }


    public void markAsReturned() {
        this.status = Status.AVAILABLE;


    }



    public enum Status {
        AVAILABLE,
        LOANED
    }
}
