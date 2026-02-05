package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.view.LoanViewDTO;
import com.fstm.fstcenter.application.dto.view.ReservationViewDTO;

import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Application service for notifications.
 * Handles overdue loan notifications and reservation alerts.
 * 
 * Note: This is a logging-based implementation for demonstration.
 * In production, integrate with email/SMS/push notification services.
 */
@ApplicationScoped
public class NotificationService {

    private static final Logger LOG = Logger.getLogger(NotificationService.class.getName());
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Send notification for an overdue loan.
     * 
     * @param loan The overdue loan
     */
    public void notifyOverdueLoan(LoanViewDTO loan) {
        String message = String.format(
                "[%s] OVERDUE LOAN NOTIFICATION - Member: %s (%s), Book: %s, Due Date: %s, Days Overdue: %d",
                LocalDateTime.now().format(FORMATTER),
                loan.getMemberName(),
                loan.getMemberLegalNumber(),
                loan.getBookTitle(),
                loan.getDueDate(),
                loan.getDaysOverdue()
        );
        LOG.warning(message);
    }

    /**
     * Send batch notifications for all overdue loans.
     * 
     * @param overdueLoans List of overdue loans
     */
    public void notifyAllOverdueLoans(List<LoanViewDTO> overdueLoans) {
        LOG.info(String.format("[%s] Processing %d overdue loan notifications",
                LocalDateTime.now().format(FORMATTER), overdueLoans.size()));

        for (LoanViewDTO loan : overdueLoans) {
            notifyOverdueLoan(loan);
        }

        LOG.info(String.format("[%s] Completed overdue loan notifications",
                LocalDateTime.now().format(FORMATTER)));
    }

    /**
     * Send notification when a reservation is ready for pickup.
     * 
     * @param reservation The ready reservation
     */
    public void notifyReservationReady(ReservationViewDTO reservation) {
        String message = String.format(
                "[%s] RESERVATION READY NOTIFICATION - Member: %s (%s), Book: %s is now available for pickup. Expires: %s",
                LocalDateTime.now().format(FORMATTER),
                reservation.getMemberName(),
                reservation.getMemberLegalNumber(),
                reservation.getBookTitle(),
                "2 days from now"
        );
        LOG.info(message);
    }

    /**
     * Send notification when a reservation is about to expire.
     * 
     * @param reservation The expiring reservation
     */
    public void notifyReservationExpiring(ReservationViewDTO reservation) {
        String message = String.format(
                "[%s] RESERVATION EXPIRING SOON - Member: %s (%s), Book: %s reservation expires soon",
                LocalDateTime.now().format(FORMATTER),
                reservation.getMemberName(),
                reservation.getMemberLegalNumber(),
                reservation.getBookTitle()
        );
        LOG.warning(message);
    }

    /**
     * Send notification when a reservation has expired.
     * 
     * @param reservation The expired reservation
     */
    public void notifyReservationExpired(ReservationViewDTO reservation) {
        String message = String.format(
                "[%s] RESERVATION EXPIRED - Member: %s (%s), Book: %s reservation has expired",
                LocalDateTime.now().format(FORMATTER),
                reservation.getMemberName(),
                reservation.getMemberLegalNumber(),
                reservation.getBookTitle()
        );
        LOG.info(message);
    }

    /**
     * Send welcome notification to new member.
     * 
     * @param memberName The member's name
     * @param legalNumber The member's legal number
     */
    public void notifyNewMember(String memberName, String legalNumber) {
        String message = String.format(
                "[%s] WELCOME NOTIFICATION - New member registered: %s (%s)",
                LocalDateTime.now().format(FORMATTER),
                memberName,
                legalNumber
        );
        LOG.info(message);
    }

    /**
     * Send notification for upcoming due date (reminder).
     * 
     * @param loan The loan with upcoming due date
     * @param daysUntilDue Days until due date
     */
    public void notifyUpcomingDueDate(LoanViewDTO loan, int daysUntilDue) {
        String message = String.format(
                "[%s] DUE DATE REMINDER - Member: %s (%s), Book: %s is due in %d day(s) on %s",
                LocalDateTime.now().format(FORMATTER),
                loan.getMemberName(),
                loan.getMemberLegalNumber(),
                loan.getBookTitle(),
                daysUntilDue,
                loan.getDueDate()
        );
        LOG.info(message);
    }

    /**
     * Log a system notification.
     * 
     * @param message The notification message
     */
    public void logSystemNotification(String message) {
        LOG.info(String.format("[%s] SYSTEM: %s",
                LocalDateTime.now().format(FORMATTER), message));
    }
}
