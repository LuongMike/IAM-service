package com.team4.LaboratoryManagement.scheduler;

import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.repository.AuditLogRepository;
import com.team4.LaboratoryManagement.repository.UserRepository;
import com.team4.LaboratoryManagement.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserCleanupScheduler {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    // Runs at 00:00:00 every day
    public void deactiveInactiveAccounts(){
        log.info("Starting scheduled job: Deactivating inactive accounts...");

        // Calculate the time 30 days ago compared to the present
        LocalDateTime thresholdDate = LocalDateTime.now().minusDays(30);

        // Tìm các user phù hợp
        List<User> inactiveUsers = userRepository.findByActivatedTrueAndLastLoginDateBefore(thresholdDate);

        if (inactiveUsers.isEmpty()) {
            log.info("No inactive accounts found to deactivate.");
            return;
        }

        int count = 0;
        for (User user : inactiveUsers) {
            try {
                // Vô hiệu hóa tài khoản
                user.setActivated(false);
                userRepository.save(user);

                // Ghi log hệ thống
                auditLogService.logAction(user, "SYSTEM_DEACTIVATION",
                        "Account automatically deactivated due to inactivity since " + user.getLastLoginDate());

                count++;
            } catch (Exception e) {
                log.error("Failed to deactivate user: {}", user.getEmail(), e);
            }
        }

        log.info("Completed scheduled job. Deactivated {} accounts.", count);
    }
}
