package com.bank.repository;

import com.bank.model.UserOtp;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOtpRepository extends JpaRepository<UserOtp, Long> {

    Optional<UserOtp> findFirstByMobileNumberAndOtpUidOrderBySentAtDesc(String mobileNumber, String otpUid);
}
