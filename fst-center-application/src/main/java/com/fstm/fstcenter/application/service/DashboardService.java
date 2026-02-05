package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.view.DashboardViewDTO;
import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.application.repository.ReservationRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Application service for dashboard statistics.
 * Aggregates data from multiple repositories for the dashboard view.
 */
@ApplicationScoped
public class DashboardService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;

    protected DashboardService() {
        // CDI proxy constructor
        this.bookRepository = null;
        this.bookCopyRepository = null;
        this.memberRepository = null;
        this.loanRepository = null;
        this.reservationRepository = null;
    }

    @Inject
    public DashboardService(BookRepository bookRepository,
                            BookCopyRepository bookCopyRepository,
                            MemberRepository memberRepository,
                            LoanRepository loanRepository,
                            ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Get dashboard statistics.
     * 
     * @return Dashboard view with aggregated statistics
     */
    public DashboardViewDTO getDashboardStats() {
        long totalBooks = bookRepository.countAll();
        long totalCopies = bookCopyRepository.countAll();
        long availableCopies = bookCopyRepository.countAllAvailable();
        long totalMembers = memberRepository.countAll();
        long activeLoans = loanRepository.countActiveLoans();
        long overdueLoans = loanRepository.countOverdueLoans();
        long pendingReservations = reservationRepository.countPending();

        return new DashboardViewDTO(
                totalBooks,
                totalCopies,
                availableCopies,
                totalMembers,
                activeLoans,
                overdueLoans,
                pendingReservations
        );
    }
}
