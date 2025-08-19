package uz.pro.auth.entity.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseTenantEntity;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Entity
@Table(
        name = "login_attempt",
        indexes = {
                @Index(name = "ix_login_attempt_user_window", columnList = "tenant_id,username_or_email,created_at"),
                @Index(name = "ix_login_attempt_ip_window", columnList = "tenant_id,ip,created_at")
        }
)
@SQLDelete(sql = "UPDATE login_attempt SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class LoginAttempt extends BaseTenantEntity {

    @Column(name = "username_or_email", length = 150, nullable = false)
    private String usernameOrEmail;

    @Column(name = "ip", length = 64)
    private String ip;

    @Column(name = "success", nullable = false)
    private boolean success;
}