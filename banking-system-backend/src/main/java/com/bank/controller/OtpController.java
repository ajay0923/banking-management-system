package com.bank.controller;

import com.bank.dto.OtpResponse;
import com.bank.dto.OtpStartRequest;
import com.bank.dto.OtpVerifyRequest;
import com.bank.model.UserOtp;
import com.bank.service.OtpService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/send")
    public OtpResponse send(@Valid @RequestBody OtpStartRequest request) {
        UserOtp otp = otpService.sendOtp(request.mobileNumber(), request.email(), request.purpose());
        return new OtpResponse(otp.getOtpUid(), otp.getExpiresAt(), "OTP sent");
    }

    @PostMapping("/verify")
    public OtpResponse verify(@Valid @RequestBody OtpVerifyRequest request) {
        boolean verified = otpService.verifyOtp(request.mobileNumber(), request.otpUid(), request.otp());
        return new OtpResponse(request.otpUid(), null, verified ? "OTP verified" : "OTP verification failed");
    }
}
