package com.bank.controller;

import com.bank.config.BankProperties;
import com.bank.dto.BankInfoResponse;
import com.bank.dto.BranchResponse;
import com.bank.repository.BranchLocationRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final BankProperties bankProperties;
    private final BranchLocationRepository branchLocationRepository;

    public PublicController(BankProperties bankProperties, BranchLocationRepository branchLocationRepository) {
        this.bankProperties = bankProperties;
        this.branchLocationRepository = branchLocationRepository;
    }

    @GetMapping("/bank-info")
    public BankInfoResponse bankInfo() {
        List<BranchResponse> branches = branchLocationRepository.findAll().stream()
                .map(BranchResponse::from)
                .toList();
        return new BankInfoResponse(
                bankProperties.getName(),
                bankProperties.getEmail(),
                bankProperties.getPhoneNumber(),
                branches
        );
    }
}
