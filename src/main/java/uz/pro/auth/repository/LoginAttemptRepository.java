package uz.pro.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.pro.auth.entity.user.LoginAttempt;

import java.time.Instant;
import java.util.List;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    @Query("""
    select count(la) from LoginAttempt la
    where la.tenantId = :tenantId
      and la.usernameOrEmail = :login
      and la.success = false
      and la.createdAt between :from and :to
    """)
    long countFailedByLoginInWindow(@Param("tenantId") Long tenantId,
                                    @Param("login") String login,
                                    @Param("from") Instant from,
                                    @Param("to") Instant to);

    @Query("""
    select count(la) from LoginAttempt la
    where la.tenantId = :tenantId
      and la.ip = :ip
      and la.success = false
      and la.createdAt between :from and :to
    """)
    long countFailedByIpInWindow(@Param("tenantId") Long tenantId,
                                 @Param("ip") String ip,
                                 @Param("from") Instant from,
                                 @Param("to") Instant to);

}
