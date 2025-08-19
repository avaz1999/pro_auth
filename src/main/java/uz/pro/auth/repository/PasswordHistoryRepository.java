package uz.pro.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pro.auth.entity.user.PasswordHistory;

import java.util.List;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
public interface PasswordHistoryRepository extends JpaRepository<PasswordHistory, Long> {
    List<PasswordHistory> findTop10ByTenantIdAndUserIdOrderByCreatedAtDesc(Long tenantId, Long userId);
}
