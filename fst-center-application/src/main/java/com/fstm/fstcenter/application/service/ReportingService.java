package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.filter.LoanFilterDTO;
import com.fstm.fstcenter.application.dto.view.LoanViewDTO;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Application service for generating reports.
 * Provides active loans, overdue loans, and inventory reports.
 */
@ApplicationScoped
public class ReportingService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final LoanService loanService;
    private final BookService bookService;
    private final BookCopyService bookCopyService;
    private final MemberService memberService;
    private final DashboardService dashboardService;

    protected ReportingService() {
        // CDI proxy constructor
        this.loanService = null;
        this.bookService = null;
        this.bookCopyService = null;
        this.memberService = null;
        this.dashboardService = null;
    }

    @Inject
    public ReportingService(LoanService loanService,
                            BookService bookService,
                            BookCopyService bookCopyService,
                            MemberService memberService,
                            DashboardService dashboardService) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.bookCopyService = bookCopyService;
        this.memberService = memberService;
        this.dashboardService = dashboardService;
    }

    /**
     * Generate active loans report.
     * 
     * @return Report as formatted string
     */
    public String generateActiveLoansReport() {
        List<LoanViewDTO> activeLoans = loanService.findActiveLoans();
        
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("ACTIVE LOANS REPORT\n");
        report.append("Generated: ").append(LocalDate.now().format(DATE_FORMAT)).append("\n");
        report.append("=".repeat(80)).append("\n\n");

        if (activeLoans.isEmpty()) {
            report.append("No active loans found.\n");
        } else {
            report.append(String.format("Total Active Loans: %d\n\n", activeLoans.size()));
            report.append(String.format("%-30s %-20s %-30s %-15s\n",
                    "Member", "Legal Number", "Book", "Due Date"));
            report.append("-".repeat(95)).append("\n");

            for (LoanViewDTO loan : activeLoans) {
                report.append(String.format("%-30s %-20s %-30s %-15s\n",
                        truncate(loan.getMemberName(), 28),
                        loan.getMemberLegalNumber(),
                        truncate(loan.getBookTitle(), 28),
                        loan.getDueDate().format(DATE_FORMAT)));
            }
        }

        report.append("\n").append("=".repeat(80)).append("\n");
        return report.toString();
    }

    /**
     * Generate overdue loans report.
     * 
     * @return Report as formatted string
     */
    public String generateOverdueLoansReport() {
        List<LoanViewDTO> overdueLoans = loanService.findOverdueLoans();

        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("OVERDUE LOANS REPORT\n");
        report.append("Generated: ").append(LocalDate.now().format(DATE_FORMAT)).append("\n");
        report.append("=".repeat(80)).append("\n\n");

        if (overdueLoans.isEmpty()) {
            report.append("No overdue loans found.\n");
        } else {
            report.append(String.format("Total Overdue Loans: %d\n\n", overdueLoans.size()));
            report.append(String.format("%-25s %-15s %-25s %-12s %-10s\n",
                    "Member", "Legal Number", "Book", "Due Date", "Days Over"));
            report.append("-".repeat(87)).append("\n");

            for (LoanViewDTO loan : overdueLoans) {
                report.append(String.format("%-25s %-15s %-25s %-12s %-10d\n",
                        truncate(loan.getMemberName(), 23),
                        loan.getMemberLegalNumber(),
                        truncate(loan.getBookTitle(), 23),
                        loan.getDueDate().format(DATE_FORMAT),
                        loan.getDaysOverdue()));
            }
        }

        report.append("\n").append("=".repeat(80)).append("\n");
        return report.toString();
    }

    /**
     * Generate inventory report.
     * 
     * @return Report as formatted string
     */
    public String generateInventoryReport() {
        var stats = dashboardService.getDashboardStats();

        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("LIBRARY INVENTORY REPORT\n");
        report.append("Generated: ").append(LocalDate.now().format(DATE_FORMAT)).append("\n");
        report.append("=".repeat(80)).append("\n\n");

        report.append("SUMMARY STATISTICS\n");
        report.append("-".repeat(40)).append("\n");
        report.append(String.format("Total Books (Titles):      %10d\n", stats.getTotalBooks()));
        report.append(String.format("Total Copies:              %10d\n", stats.getTotalCopies()));
        report.append(String.format("Available Copies:          %10d\n", stats.getAvailableCopies()));
        report.append(String.format("Copies on Loan:            %10d\n", stats.getTotalCopies() - stats.getAvailableCopies()));
        report.append(String.format("Availability Rate:         %9.1f%%\n", stats.getAvailabilityRate()));
        report.append("\n");
        report.append(String.format("Total Members:             %10d\n", stats.getTotalMembers()));
        report.append(String.format("Active Loans:              %10d\n", stats.getActiveLoans()));
        report.append(String.format("Overdue Loans:             %10d\n", stats.getOverdueLoans()));
        report.append(String.format("Pending Reservations:      %10d\n", stats.getPendingReservations()));

        report.append("\n").append("=".repeat(80)).append("\n");
        return report.toString();
    }

    /**
     * Generate loans report filtered by date range.
     * 
     * @param fromDate Start date (inclusive)
     * @param toDate End date (inclusive)
     * @return Report as formatted string
     */
    public String generateLoansReportByDateRange(LocalDate fromDate, LocalDate toDate) {
        LoanFilterDTO filter = new LoanFilterDTO();
        filter.setLoanDateFrom(fromDate);
        filter.setLoanDateTo(toDate);
        filter.setPageSize(1000); // Large page for report

        List<LoanViewDTO> loans = loanService.search(filter);

        StringBuilder report = new StringBuilder();
        report.append("=".repeat(80)).append("\n");
        report.append("LOANS REPORT BY DATE RANGE\n");
        report.append(String.format("Period: %s to %s\n",
                fromDate.format(DATE_FORMAT), toDate.format(DATE_FORMAT)));
        report.append("Generated: ").append(LocalDate.now().format(DATE_FORMAT)).append("\n");
        report.append("=".repeat(80)).append("\n\n");

        if (loans.isEmpty()) {
            report.append("No loans found in the specified date range.\n");
        } else {
            long active = loans.stream().filter(LoanViewDTO::isActive).count();
            long returned = loans.stream().filter(l -> !l.isActive()).count();

            report.append(String.format("Total Loans: %d (Active: %d, Returned: %d)\n\n",
                    loans.size(), active, returned));

            report.append(String.format("%-20s %-25s %-12s %-12s %-10s\n",
                    "Member", "Book", "Loan Date", "Due Date", "Status"));
            report.append("-".repeat(79)).append("\n");

            for (LoanViewDTO loan : loans) {
                report.append(String.format("%-20s %-25s %-12s %-12s %-10s\n",
                        truncate(loan.getMemberName(), 18),
                        truncate(loan.getBookTitle(), 23),
                        loan.getLoanDate().format(DATE_FORMAT),
                        loan.getDueDate().format(DATE_FORMAT),
                        loan.getStatusLabel()));
            }
        }

        report.append("\n").append("=".repeat(80)).append("\n");
        return report.toString();
    }

    /**
     * Helper to truncate strings for report formatting.
     */
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 2) + "..";
    }
}
