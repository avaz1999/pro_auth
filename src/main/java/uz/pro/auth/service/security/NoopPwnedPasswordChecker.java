package uz.pro.auth.service.security;

import org.springframework.stereotype.Component;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Component
public class NoopPwnedPasswordChecker implements PwnedPasswordChecker{
    @Override
    public boolean isPwned(String raw) {
        return false;
    }
}
