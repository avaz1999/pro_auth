package uz.pro.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pro.auth.entity.user.User;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
public interface UserRepository extends JpaRepository<User, Long> {
}
