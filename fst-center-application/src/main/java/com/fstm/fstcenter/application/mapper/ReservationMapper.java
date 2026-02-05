package com.fstm.fstcenter.application.mapper;

import com.fstm.fstcenter.application.dto.view.ReservationViewDTO;
import com.fstm.fstcenter.domain.model.Reservation;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Mapper for Reservation entity to/from DTOs.
 */
@ApplicationScoped
public class ReservationMapper {

    /**
     * Converts a Reservation entity to a ReservationViewDTO.
     */
    public ReservationViewDTO toViewDTO(Reservation reservation, int queuePosition) {
        if (reservation == null) {
            return null;
        }

        return new ReservationViewDTO(
                reservation.getId(),
                reservation.getMember().getId(),
                reservation.getMember().getFullName(),
                reservation.getMember().legalNumber(),
                reservation.getBook().getId(),
                reservation.getBook().getTitle(),
                reservation.getBook().getIsbn(),
                reservation.getReservationDate(),
                reservation.getStatus().name(),
                queuePosition
        );
    }
}
