package uz.pro.auth.service.security;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pro.auth.entity.user.LoginAttempt;
import uz.pro.auth.entity.user.User;
import uz.pro.auth.entity.user.UserSecurity;
import uz.pro.auth.properties.SecurityPolicyProperties;
import uz.pro.auth.repository.LoginAttemptRepository;
import uz.pro.auth.repository.UserSecurityRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Service
@RequiredArgsConstructor
public class LockoutService {

    private final SecurityPolicyProperties props;
    private final LoginAttemptRepository attemptRepo;
    private final UserSecurityRepository userSecRepo;

    @Transactional
    public void recordAttempt(Long tenantId, String usernameOrEmail, String ip, boolean success) {
        LoginAttempt la = new LoginAttempt();
        la.setTenantId(tenantId);
        la.setUsernameOrEmail(usernameOrEmail);
        la.setIp(ip);
        la.setSuccess(success);
        attemptRepo.save(la);
    }

    /** 15 daqiqalik oynada hisob (faqat muvaffaqiyatsiz urinishlar) */
    public WindowStats getWindowStats(Long tenantId, String usernameOrEmail, String ip) {
        Instant now = Instant.now();
        Instant from = now.minus(15, ChronoUnit.MINUTES);

        long byUser = attemptRepo.countFailedByLoginInWindow(tenantId, usernameOrEmail, from, now);
        long byIp   = (ip == null || ip.isBlank())
                ? 0L
                : attemptRepo.countFailedByIpInWindow(tenantId, ip, from, now);

        return new WindowStats(safeInt(byUser), safeInt(byIp));
    }

    /** long → int xavfsiz kastyovka (agar juda katta bo‘lsa, MAX_VALUE ga kiritamiz) */
    private static int safeInt(long v) {
        return v > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) v;
    }


    /** Eskalatsiya va lock belgilash */
    @Transactional
    public void maybeLock(User user, WindowStats stats) {
        SecurityPolicyProperties.Lockout l = props.getLockout();
        UserSecurity sec = user.getSecurity();
        if (sec == null) return;

        int userFails = stats.failedByUser(); // biz soddalashtirdik: umumiy count
        if (userFails >= l.getLockThreshold()) {
            // birinchi/ikkinchi/uchinchi eskalatsiyani policyga bog'lab qilishingiz mumkin
            sec.setLockedUntil(Instant.now().plus(l.getFirstLockMinutes(), ChronoUnit.MINUTES));
            userSecRepo.save(sec);
        }
    }

    public boolean requireCaptcha(WindowStats stats) {
        return stats.failedByUser() >= props.getLockout().getCaptchaThreshold();
    }

    public record WindowStats(int failedByUser, int failedByIp) {}
}