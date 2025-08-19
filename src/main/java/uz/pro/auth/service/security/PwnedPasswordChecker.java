package uz.pro.auth.service.security;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
public interface PwnedPasswordChecker {
    boolean isPwned(String raw);
}
