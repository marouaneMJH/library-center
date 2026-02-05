package com.fstm.fstcenter.application.mapper;

import com.fstm.fstcenter.application.dto.command.CreateBookDTO;
import com.fstm.fstcenter.application.dto.view.BookViewDTO;
import com.fstm.fstcenter.domain.model.Book;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Mapper for Book entity to/from DTOs.
 * Handles conversion at the application layer boundary.
 */
@ApplicationScoped
public class BookMapper {

    /**
     * Creates a new Book entity from a CreateBookDTO.
     */
    public Book toEntity(CreateBookDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Book(
                normalizeIsbn(dto.getIsbn()),
                dto.getTitle().trim(),
                dto.getAuthor().trim()
        );
    }

    /**
     * Converts a Book entity to a BookViewDTO.
     * Includes copy statistics.
     */
    public BookViewDTO toViewDTO(Book book, int totalCopies, int availableCopies) {
        if (book == null) {
            return null;
        }
        return new BookViewDTO(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                totalCopies,
                availableCopies
        );
    }

    /**
     * Converts a Book entity to a BookViewDTO without copy statistics.
     */
    public BookViewDTO toViewDTO(Book book) {
        return toViewDTO(book, 0, 0);
    }

    /**
     * Normalizes ISBN by removing common formatting characters.
     */
    private String normalizeIsbn(String isbn) {
        if (isbn == null) {
            return null;
        }
        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }
}
