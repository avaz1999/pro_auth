package uz.pro.auth.service.security;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import uz.pro.auth.entity.user.User;
import uz.pro.auth.entity.user.UserVerification;
import uz.pro.auth.properties.SecurityPolicyProperties;
import uz.pro.auth.repository.UserVerificationRepository;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final SecurityPolicyProperties props;
    private final UserVerificationRepository verRepo;
    private final PasswordEncoder encoder;
    private final SecureRandom random = new SecureRandom();

    /**
     * Email token yuborish (hash saqlanadi) + throttling
     */
    @Transactional
    public String issueEmailToken(User user) {
        UserVerification v = user.getVerification();
        if (v == null) throw new IllegalStateException("Verification record not found");

        var p = props.getVerification();
        Instant now = Instant.now();
        if (v.getLastSentAt() != null && now.isBefore(v.getLastSentAt().plusSeconds(p.getResendCooldownSeconds()))) {
            throw new IllegalStateException("Too many requests. Try later.");
        }

        // token generatsiya (raw return qilamiz — yuborish uchun), DBda hash saqlaymiz
        byte[] buf = new byte[p.getEmailTokenLength()];
        random.nextBytes(buf);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);

        v.setEmailTokenHash(encoder.encode(raw));
        v.setEmailTokenExpiresAt(now.plusSeconds(p.getTokenTtlMinutes() * 60L));
        v.setLastSentAt(now);
        verRepo.save(v);

        return raw; // yuborish uchun (emailga qo'yasiz)
    }

    /**
     * Email tokenni tekshirish
     */
    @Transactional
    public void verifyEmailToken(User user, String rawToken) {
        UserVerification v = user.getVerification();
        if (v == null) throw new IllegalStateException("Verification record not found");
        if (v.getEmailTokenExpiresAt() == null || Instant.now().isAfter(v.getEmailTokenExpiresAt()))
            throw new IllegalStateException("Token expired");

        if (!encoder.matches(rawToken, v.getEmailTokenHash()))
            throw new IllegalArgumentException("Invalid token");

        v.setEmailVerified(true);
        v.setEmailTokenHash(null);
        v.setEmailTokenExpiresAt(null);
        verRepo.save(v);
    }

    /**
     * SMS OTP generatsiya (string ko'rinishida), DBda hash saqlanadi
     */
    @Transactional
    public String issueSmsOtp(User user) {
        UserVerification v = user.getVerification();
        if (v == null) throw new IllegalStateException("Verification record not found");

        var p = props.getVerification();
        String rawOtp = genNumericOtp(p.getOtpLength());
        v.setSmsCodeHash(encoder.encode(rawOtp));
        v.setSmsExpiresAt(Instant.now().plusSeconds(p.getTokenTtlMinutes() * 60L));
        v.setLastSentAt(Instant.now());
        verRepo.save(v);
        return rawOtp; // yuborish uchun
    }

    @Transactional
    public void verifySms(User user, String rawOtp) {
        UserVerification v = user.getVerification();
        if (v == null) throw new IllegalStateException("Verification record not found");
        if (v.getSmsExpiresAt() == null || Instant.now().isAfter(v.getSmsExpiresAt()))
            throw new IllegalStateException("OTP expired");
        if (!encoder.matches(rawOtp, v.getSmsCodeHash()))
            throw new IllegalArgumentException("Invalid OTP");

        v.setPhoneVerified(true);
        v.setSmsCodeHash(null);
        v.setSmsExpiresAt(null);
        verRepo.save(v);
    }

    private String genNumericOtp(int len) {
        String digits = "0123456789";
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(digits.charAt(random.nextInt(digits.length())));
        }
        return sb.toString();
    }
}
