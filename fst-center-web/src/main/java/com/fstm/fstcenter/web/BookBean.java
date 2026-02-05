package com.fstm.fstcenter.web;

import com.fstm.fstcenter.application.service.BookService;
import com.fstm.fstcenter.domain.model.Book;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Named
@ViewScoped
public class BookBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private BookService bookService;

    private String isbn;
    private String title;
    private String author;

    public BookBean() {
        // Required for CDI proxy
    }

    public List<Book> getBooks() {
        return bookService.findAll();
    }

    public void createBook() {
        bookService.createBook(isbn, title, author);
        clearForm();
    }

    public void deleteBook(UUID bookId) {
        bookService.deleteBook(bookId);
    }

    private void clearForm() {
        isbn = null;
        title = null;
        author = null;
    }

    // getters / setters

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}
