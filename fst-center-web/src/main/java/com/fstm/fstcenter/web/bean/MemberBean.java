package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.command.CreateMemberDTO;
import com.fstm.fstcenter.application.dto.command.UpdateMemberDTO;
import com.fstm.fstcenter.application.dto.filter.MemberFilterDTO;
import com.fstm.fstcenter.application.dto.view.MemberViewDTO;
import com.fstm.fstcenter.application.service.MemberService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * View-scoped backing bean for member management.
 * Supports CRUD operations and AJAX-based filtering.
 */
@Named
@ViewScoped
public class MemberBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 10;

    @Inject
    private MemberService memberService;

    // Filter state
    private String searchName;
    private String searchLegalNumber;
    private Boolean hasActiveLoans;
    private int currentPage = 0;
    private long totalCount;

    // Member list
    private List<MemberViewDTO> members = new ArrayList<>();

    // Form state for create/edit
    private String formFullName;
    private String formLegalNumber;
    private UUID editingMemberId;
    private boolean editMode;
    private boolean showModal;

    // Selected member for details
    private MemberViewDTO selectedMember;

    @PostConstruct
    public void init() {
        search();
    }

    /**
     * Search members with current filter criteria.
     */
    public void search() {
        MemberFilterDTO filter = buildFilter();
        members = memberService.search(filter);
        totalCount = memberService.count(filter);
    }

    /**
     * Reset filters and search.
     */
    public void resetFilters() {
        searchName = null;
        searchLegalNumber = null;
        hasActiveLoans = null;
        currentPage = 0;
        search();
        addMessage(FacesMessage.SEVERITY_INFO, "Filters Reset", "Showing all members.");
    }

    /**
     * Go to next page.
     */
    public void nextPage() {
        if (hasNextPage()) {
            currentPage++;
            search();
        }
    }

    /**
     * Go to previous page.
     */
    public void previousPage() {
        if (hasPreviousPage()) {
            currentPage--;
            search();
        }
    }

    public boolean hasNextPage() {
        return (currentPage + 1) * PAGE_SIZE < totalCount;
    }

    public boolean hasPreviousPage() {
        return currentPage > 0;
    }

    /**
     * Create a new member.
     */
    public void createMember() {
        try {
            CreateMemberDTO dto = new CreateMemberDTO(formFullName, formLegalNumber);
            memberService.createMember(dto);
            
            clearForm();
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Member created successfully.");
        } catch (IllegalStateException e) {
            // Conflict - e.g., duplicate legal number
            addMessage(FacesMessage.SEVERITY_WARN, "Conflict", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Validation Error", e.getMessage());
        }
    }

    /**
     * Open modal to create a new member.
     */
    public void prepareCreate() {
        clearForm();
        showModal = true;
    }

    /**
     * Prepare form for editing a member.
     */
    public void prepareEdit(MemberViewDTO member) {
        editingMemberId = member.getId();
        formFullName = member.getFullName();
        formLegalNumber = member.getLegalNumber();
        editMode = true;
        showModal = true;
    }

    /**
     * Update the currently editing member.
     */
    public void updateMember() {
        try {
            UpdateMemberDTO dto = new UpdateMemberDTO(editingMemberId, formFullName);
            memberService.updateMember(dto);
            
            clearForm();
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Member updated successfully.");
        } catch (IllegalStateException e) {
            addMessage(FacesMessage.SEVERITY_WARN, "Conflict", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Delete a member.
     */
    public void deleteMember(UUID memberId) {
        try {
            memberService.deleteMember(memberId);
            search();
            addMessage(FacesMessage.SEVERITY_INFO, "Success", "Member deleted successfully.");
        } catch (IllegalStateException e) {
            // Cannot delete - has active loans
            addMessage(FacesMessage.SEVERITY_WARN, "Cannot Delete", e.getMessage());
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
        }
    }

    /**
     * Cancel editing and clear form.
     */
    public void cancelEdit() {
        clearForm();
    }

    /**
     * Load member details.
     */
    public void loadMemberDetails(UUID memberId) {
        selectedMember = memberService.findById(memberId);
    }

    /**
     * Filter to show only members with active loans.
     */
    public void filterByActiveLoans() {
        hasActiveLoans = true;
        currentPage = 0;
        search();
        addMessage(FacesMessage.SEVERITY_INFO, "Filter Applied", 
                "Showing " + totalCount + " member(s) with active loans.");
    }

    /**
     * Get formatted page info.
     */
    public String getPageInfo() {
        int start = currentPage * PAGE_SIZE + 1;
        int end = Math.min((currentPage + 1) * PAGE_SIZE, (int) totalCount);
        return String.format("Showing %d-%d of %d", start, end, totalCount);
    }

    private MemberFilterDTO buildFilter() {
        MemberFilterDTO filter = new MemberFilterDTO();
        filter.setFullName(searchName);
        filter.setLegalNumber(searchLegalNumber);
        filter.setHasActiveLoans(hasActiveLoans);
        filter.setPage(currentPage);
        filter.setPageSize(PAGE_SIZE);
        return filter;
    }

    private void clearForm() {
        formFullName = null;
        formLegalNumber = null;
        editingMemberId = null;
        editMode = false;
        showModal = false;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }

    // Getters and Setters

    public String getSearchName() {
        return searchName;
    }

    public void setSearchName(String searchName) {
        this.searchName = searchName;
    }

    public String getSearchLegalNumber() {
        return searchLegalNumber;
    }

    public void setSearchLegalNumber(String searchLegalNumber) {
        this.searchLegalNumber = searchLegalNumber;
    }

    public Boolean getHasActiveLoans() {
        return hasActiveLoans;
    }

    public void setHasActiveLoans(Boolean hasActiveLoans) {
        this.hasActiveLoans = hasActiveLoans;
    }

    public List<MemberViewDTO> getMembers() {
        return members;
    }

    public String getFormFullName() {
        return formFullName;
    }

    public void setFormFullName(String formFullName) {
        this.formFullName = formFullName;
    }

    public String getFormLegalNumber() {
        return formLegalNumber;
    }

    public void setFormLegalNumber(String formLegalNumber) {
        this.formLegalNumber = formLegalNumber;
    }

    public boolean isEditMode() {
        return editMode;
    }

    public boolean isShowModal() {
        return showModal;
    }

    public void setShowModal(boolean showModal) {
        this.showModal = showModal;
    }

    public MemberViewDTO getSelectedMember() {
        return selectedMember;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public int getCurrentPage() {
        return currentPage;
    }
}
