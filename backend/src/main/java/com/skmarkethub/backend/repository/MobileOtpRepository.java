package com.skmarkethub.backend.repository;

import com.skmarkethub.backend.entity.MobileOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface MobileOtpRepository extends JpaRepository<MobileOtp, Long> {
    Optional<MobileOtp> findTopByMobileOrderByCreatedAtDesc(String mobile);

    @Modifying
    @Transactional
    @Query("DELETE FROM MobileOtp m WHERE m.mobile = :mobile")
    void deleteByMobile(@Param("mobile") String mobile);
}
