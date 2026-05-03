package com.bank.model;

import com.bank.enums.EnquiryStatus;
import com.bank.enums.EnquiryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "user_enquiries")
public class UserEnquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "enquiry_type", nullable = false, length = 30)
    private EnquiryType enquiryType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EnquiryStatus status = EnquiryStatus.OPEN;

    @Column(name = "request_description", nullable = false, columnDefinition = "text")
    private String requestDescription;

    @Column(columnDefinition = "text")
    private String comments;

    @Column(name = "ref_id", nullable = false, unique = true, length = 40)
    private String refId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private BranchLocation branch;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    protected UserEnquiry() {
    }

    public UserEnquiry(User user, EnquiryType enquiryType, String requestDescription, String refId, BranchLocation branch) {
        this.user = user;
        this.enquiryType = enquiryType;
        this.requestDescription = requestDescription;
        this.refId = refId;
        this.branch = branch;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public EnquiryType getEnquiryType() {
        return enquiryType;
    }

    public EnquiryStatus getStatus() {
        return status;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status;
    }

    public String getRequestDescription() {
        return requestDescription;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getRefId() {
        return refId;
    }

    public BranchLocation getBranch() {
        return branch;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
