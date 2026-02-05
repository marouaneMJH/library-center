package com.fstm.fstcenter.web;

import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.domain.model.Book;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@RequestScoped
public class BookBean {

    @Inject
    private BookRepository bookRepository;

    private String isbn;
    private String title;
    private String author;

    public void createBook() {
        Book book = new Book(isbn, title, author);
        bookRepository.save(book);
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
}
