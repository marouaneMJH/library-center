package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.view.DashboardViewDTO;
import com.fstm.fstcenter.application.dto.view.LoanViewDTO;
import com.fstm.fstcenter.application.service.DashboardService;
import com.fstm.fstcenter.application.service.LoanService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * View-scoped backing bean for the dashboard.
 * Displays library statistics and recent activity.
 */
@Named
@ViewScoped
public class DashboardBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private DashboardService dashboardService;

    @Inject
    private LoanService loanService;

    private DashboardViewDTO stats;
    private List<LoanViewDTO> recentOverdueLoans;

    @PostConstruct
    public void init() {
        loadDashboard();
    }

    /**
     * Load dashboard data.
     */
    public void loadDashboard() {
        stats = dashboardService.getDashboardStats();
        recentOverdueLoans = loanService.findOverdueLoans();
        // Limit to 5 most recent
        if (recentOverdueLoans.size() > 5) {
            recentOverdueLoans = recentOverdueLoans.subList(0, 5);
        }
    }

    /**
     * Refresh dashboard data.
     */
    public void refresh() {
        loadDashboard();
    }

    // Getters

    public DashboardViewDTO getStats() {
        return stats;
    }

    public List<LoanViewDTO> getRecentOverdueLoans() {
        return recentOverdueLoans;
    }

    public boolean getHasOverdueLoans() {
        return recentOverdueLoans != null && !recentOverdueLoans.isEmpty();
    }
}
