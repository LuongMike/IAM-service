package com.team4.LaboratoryManagement.utils.UserUtils;

import com.team4.LaboratoryManagement.repository.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class AccountCleanupScheduler {
    @Autowired
    private UserRepository userRepository;

    // Chạy hàng ngày vào lúc 02:00 sáng
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void deleteInactiveAccounts() {
        Date cutoffDate = Date.from(Instant.now().minus(15, ChronoUnit.DAYS));

        int deletedCount = userRepository.deleteByLastActiveBefore(cutoffDate);

        System.out.println("Đã xóa " + deletedCount + " tài khoản không hoạt động.");
    }
}
