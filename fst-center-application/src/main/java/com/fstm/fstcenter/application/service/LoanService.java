package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.repository.BookCopyRepository;
import com.fstm.fstcenter.application.repository.BookRepository;
import com.fstm.fstcenter.application.repository.LoanRepository;
import com.fstm.fstcenter.application.repository.MemberRepository;
import com.fstm.fstcenter.domain.model.Book;
import com.fstm.fstcenter.domain.model.BookCopy;
import com.fstm.fstcenter.domain.model.Loan;
import com.fstm.fstcenter.domain.model.Member;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class LoanService {

    // These will be implemented in the infrastructure layer
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public LoanService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       MemberRepository memberRepository,
                       LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional
    public Loan borrowBook(UUID memberId, UUID bookId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        BookCopy availableCopy = bookCopyRepository
                .findFirstAvailableByBook(book)
                .orElseThrow(() -> new IllegalStateException("No available copy for this book"));

        Loan loan = new Loan(member, availableCopy);

        loanRepository.save(loan);

        return loan;
    }

    @Transactional
    public void returnBook(UUID loanId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        loan.returnBook();

        loanRepository.save(loan);
    }

    public List<Loan> findActiveLoans() {
        return loanRepository.findActiveLoans();
    }
}
