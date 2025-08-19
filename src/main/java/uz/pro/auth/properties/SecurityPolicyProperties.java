package uz.pro.auth.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "security.policy")
public class SecurityPolicyProperties {
    private Password password = new Password();
    private Lockout lockout = new Lockout();
    private Verification verification = new Verification();

    @Getter @Setter
    public static class Password {
        private int minLength = 12;
        private boolean requireUpper = true;
        private boolean requireLower = true;
        private boolean requireDigit = true;
        private boolean requireSymbol = true;
        private int historyEntries = 5;   // oxirgi N
        private boolean enablePwnedCheck = false; // k-anonymity integratsiyasi bo'lsa yoqasiz
    }

    @Getter @Setter
    public static class Lockout {
        private int captchaThreshold = 5;   // 15 daqiqada
        private int lockThreshold = 10;     // 15 daqiqada
        private int firstLockMinutes = 60;  // 1 soat
        private int secondLockHours = 24;   // 1 kun
        private int thirdLockDays = 3;      // 3 kun
    }

    @Getter @Setter
    public static class Verification {
        private int resendCooldownSeconds = 60;
        private int dailyResendLimit = 5;
        private int otpLength = 6;
        private int emailTokenLength = 32; // bytes -> base64url uzunroq bo'ladi
        private int tokenTtlMinutes = 30;
    }
}
