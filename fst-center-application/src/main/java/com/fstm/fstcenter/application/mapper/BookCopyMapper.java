package com.fstm.fstcenter.application.mapper;

import com.fstm.fstcenter.application.dto.view.BookCopyViewDTO;
import com.fstm.fstcenter.domain.model.BookCopy;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Mapper for BookCopy entity to/from DTOs.
 */
@ApplicationScoped
public class BookCopyMapper {

    /**
     * Converts a BookCopy entity to a BookCopyViewDTO.
     */
    public BookCopyViewDTO toViewDTO(BookCopy copy) {
        if (copy == null) {
            return null;
        }
        return new BookCopyViewDTO(
                copy.getId(),
                copy.getBook().getId(),
                copy.getBook().getTitle(),
                copy.getBook().getIsbn(),
                copy.isAvailable() ? "AVAILABLE" : "LOANED",
                copy.isAvailable()
        );
    }
}
