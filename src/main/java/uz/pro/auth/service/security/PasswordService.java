package uz.pro.auth.service.security;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uz.pro.auth.entity.user.User;
import uz.pro.auth.entity.user.UserSecurity;
import uz.pro.auth.repository.UserSecurityRepository;

import java.time.Instant;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Service
@RequiredArgsConstructor
public class PasswordService {
    private final PasswordPolicyService policy;
    private final PasswordEncoder encoder;
    private final UserSecurityRepository userSecRepo;

    @Transactional
    public void changePassword(User user, String currentRaw, String newRaw) {
        UserSecurity sec = user.getSecurity();
        if (sec == null) throw new IllegalStateException("Security record not found");

        // tekshirishlar
        if (currentRaw != null && !encoder.matches(currentRaw, sec.getPassword()))
            throw new IllegalArgumentException("Current password does not match");

        policy.validateStrength(newRaw);
        policy.validateHistory(user, newRaw);

        // xeshlash va saqlash
        String newHash = encoder.encode(newRaw);
        sec.setPassword(newHash);
        sec.setPasswordUpdatedAt(Instant.now());
        userSecRepo.save(sec);

        // historyga qo'shish
        policy.saveToHistory(user, newHash);

        // TODO: refresh family revoke + (ixtiyoriy) aktiv sessiyalarni yakunlash
    }
}
