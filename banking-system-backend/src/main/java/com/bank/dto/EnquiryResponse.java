package com.bank.dto;

import com.bank.enums.EnquiryStatus;
import com.bank.enums.EnquiryType;
import com.bank.model.UserEnquiry;
import java.time.Instant;

public record EnquiryResponse(
        Long id,
        String refId,
        EnquiryType type,
        EnquiryStatus status,
        String description,
        String comments,
        String user,
        String branch,
        Instant createdAt
) {
    public static EnquiryResponse from(UserEnquiry enquiry) {
        return new EnquiryResponse(
                enquiry.getId(),
                enquiry.getRefId(),
                enquiry.getEnquiryType(),
                enquiry.getStatus(),
                enquiry.getRequestDescription(),
                enquiry.getComments(),
                enquiry.getUser() != null ? enquiry.getUser().getUsername() : null,
                enquiry.getBranch() != null ? enquiry.getBranch().getBranch() : null,
                enquiry.getCreatedAt()
        );
    }
}
