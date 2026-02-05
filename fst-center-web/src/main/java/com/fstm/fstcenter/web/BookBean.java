package com.fstm.fstcenter.web;

import com.fstm.fstcenter.application.service.BookService;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@RequestScoped
public class BookBean {

    @Inject
    private BookService bookService;

    private String isbn;
    private String title;
    private String author;

    public void createBook() {
        bookService.createBook(isbn, title, author);

        // reset form (simple UX improvement)
        isbn = null;
        title = null;
        author = null;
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
