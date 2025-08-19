package uz.pro.auth.config;

import lombok.NonNull;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import uz.pro.auth.entity.user.User;

import java.util.Optional;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
public class SecurityAuditorAware implements AuditorAware<Long> {
    @Override
    @NonNull
    public Optional<Long> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return Optional.empty();

        Object principal = auth.getPrincipal();
        if (principal instanceof User user) {
            return Optional.of(user.getId());
        }
        return Optional.empty();
    }
}
