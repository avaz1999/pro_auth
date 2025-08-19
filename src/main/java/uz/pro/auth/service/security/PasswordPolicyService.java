package uz.pro.auth.service.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uz.pro.auth.entity.user.PasswordHistory;
import uz.pro.auth.entity.user.User;
import uz.pro.auth.properties.SecurityPolicyProperties;
import uz.pro.auth.repository.PasswordHistoryRepository;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Service
@RequiredArgsConstructor
public class PasswordPolicyService {
    private final SecurityPolicyProperties properties;
    private final PasswordHistoryRepository historyRepo;
    private final PasswordEncoder encoder;
    private final PwnedPasswordChecker pwnedChecker;

    private static final Pattern UPPER = Pattern.compile("[A-Z]");
    private static final Pattern LOWER = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("\\d");
    private static final Pattern SYMBOL = Pattern.compile("[A-Za-z0-9]");

    public void validateStrength(String raw) {
        SecurityPolicyProperties.Password p = properties.getPassword();
        if (raw == null || raw.length() < p.getMinLength())
            throw new IllegalArgumentException("Password too short");

        if (p.isRequireUpper() && !UPPER.matcher(raw).find())
            throw new IllegalArgumentException("Password must contain uppercase letter");

        if (p.isRequireLower() && !LOWER.matcher(raw).find())
            throw new IllegalArgumentException("Password must contain lowercase letter");

        if (p.isRequireDigit() && !DIGIT.matcher(raw).find())
            throw new IllegalArgumentException("Password must contain digit");

        if (p.isRequireSymbol() && !SYMBOL.matcher(raw).find())
            throw new IllegalArgumentException("Password must contain symbol");

        if (p.isEnablePwnedCheck() && pwnedChecker.isPwned(raw))
            throw new IllegalArgumentException("Password appears in breached lists");
    }

    public void validateHistory(User user, String newRaw) {
        int n = properties.getPassword().getHistoryEntries();
        if (n <= 0) return;

        List<PasswordHistory> last = historyRepo.findTop10ByTenantIdAndUserIdOrderByCreatedAtDesc(user.getTenantId(), user.getId())
                .stream()
                .limit(n)
                .toList();

        for (PasswordHistory ph : last) {
            if (encoder.matches(newRaw, ph.getPasswordHash()))
                throw new IllegalArgumentException("Reusing recent passwords is not allowed");

        }
    }

    public void saveToHistory(User user, String encodedHash) {
        PasswordHistory ph = new PasswordHistory();
        ph.setTenantId(user.getTenantId());
        ph.setUser(user);
        ph.setPasswordHash(encodedHash);
        historyRepo.save(ph);
    }

}
