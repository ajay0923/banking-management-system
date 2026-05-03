package com.bank.service;

import com.bank.config.BankProperties;
import com.bank.config.MailProperties;
import com.bank.config.OtpProperties;
import com.bank.enums.OtpStatus;
import com.bank.model.UserOtp;
import com.bank.repository.UserOtpRepository;
import java.security.SecureRandom;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService {

    private static final String DEFAULT_OTP = "111111";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] UID_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();

    private final UserOtpRepository userOtpRepository;
    private final OtpProperties otpProperties;
    private final MailProperties mailProperties;
    private final EmailService emailService;
    private final BankProperties bankProperties;

    public OtpService(
            UserOtpRepository userOtpRepository,
            OtpProperties otpProperties,
            MailProperties mailProperties,
            EmailService emailService,
            BankProperties bankProperties
    ) {
        this.userOtpRepository = userOtpRepository;
        this.otpProperties = otpProperties;
        this.mailProperties = mailProperties;
        this.emailService = emailService;
        this.bankProperties = bankProperties;
    }

    /**
     * Creates and stores a new OTP challenge, then attempts to deliver it by email.
     */
    @Transactional
    public UserOtp sendOtp(String mobileNumber, String email, String purpose) {
        String otp = mailProperties.isEnable() ? "%06d".formatted(RANDOM.nextInt(1_000_000)) : DEFAULT_OTP;
        String uid = generateUid();
        Instant expiresAt = Instant.now().plusSeconds((long) otpProperties.getExpireMinutes() * 60);
        UserOtp userOtp = userOtpRepository.save(new UserOtp(mobileNumber, otp, uid, expiresAt));
        emailService.sendTextEmail(
                email,
                bankProperties.getName() + " OTP " + uid,
                "OTP UID: " + uid + "\nOTP: " + otp + "\nPurpose: " + (purpose == null ? "Verification" : purpose)
        );
        return userOtp;
    }

    /**
     * Validates an OTP attempt and moves the challenge through SENT, VERIFIED, EXPIRED, or BLOCKED states.
     */
    @Transactional
    public boolean verifyOtp(String mobileNumber, String otpUid, String otp) {
        UserOtp userOtp = userOtpRepository.findFirstByMobileNumberAndOtpUidOrderBySentAtDesc(mobileNumber, otpUid)
                .orElseThrow(() -> new IllegalArgumentException("OTP not found"));
        if (userOtp.getOtpStatus() == OtpStatus.BLOCKED || userOtp.getAttemptCount() >= otpProperties.getMaxAttempts()) {
            userOtp.setOtpStatus(OtpStatus.BLOCKED);
            return false;
        }
        if (Instant.now().isAfter(userOtp.getExpiresAt())) {
            userOtp.setOtpStatus(OtpStatus.EXPIRED);
            return false;
        }
        if (!userOtp.getOtp().equals(otp)) {
            userOtp.setAttemptCount(userOtp.getAttemptCount() + 1);
            if (userOtp.getAttemptCount() >= otpProperties.getMaxAttempts()) {
                userOtp.setOtpStatus(OtpStatus.BLOCKED);
            }
            return false;
        }
        userOtp.setOtpStatus(OtpStatus.VERIFIED);
        return true;
    }

    private String generateUid() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            builder.append(UID_CHARS[RANDOM.nextInt(UID_CHARS.length)]);
        }
        return builder.toString();
    }
}
