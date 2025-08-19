package uz.pro.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pro.auth.entity.user.UserSecurity;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
public interface UserSecurityRepository extends JpaRepository<UserSecurity, Long> {
}
