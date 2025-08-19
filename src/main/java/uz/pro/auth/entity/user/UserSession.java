package uz.pro.auth.entity.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseTenantEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Entity
@Table(
        name = "user_sessions",
        indexes = {
                @Index(name = "idx_user_sessions_user", columnList = "user_id"),
                @Index(name = "idx_user_sessions_revoked_at", columnList = "revoked_at"),
                @Index(name = "idx_user_sessions_user_revoked", columnList = "user_id, revoked"),
                @Index(name = "idx_user_sessions_tenant_session", columnList = "tenant_id, session_id", unique = true)
        }
)
@SQLDelete(sql = "UPDATE user_sessions SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "user")
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class UserSession extends BaseTenantEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id",
            foreignKey = @ForeignKey(name = "fk_user_sessions_user"))
    private User user;

    @Column(name = "session_id", nullable = false, length = 36, updatable = false)
    private String sessionId;

    @Column(name = "device_id", length = 128)
    private String deviceId;

    @Column(name = "user_agent", length = 512)
    private String userAgent;

    @Column(name = "ip", length = 64)
    private String ip;

    @Column(name = "issued_at")
    private Instant issuedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked = false;

    @PrePersist
    public void prePersist() {
        if (sessionId == null) sessionId = UUID.randomUUID().toString();
        if (issuedAt == null) issuedAt = Instant.now();
    }

    public void revokedNow() {
        this.revoked = true;
        this.revokedAt = Instant.now();
    }

    public boolean isActive() {
        return !revoked;
    }
}
