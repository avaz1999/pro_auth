package uz.pro.auth.entity.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseTenantEntity;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Entity
@Table(
        name = "user_verification",
        indexes = {
                @Index(name = "ix_user_ver_user", columnList = "user_id"),
                @Index(name = "ix_user_ver_last_sent", columnList = "last_sent_at")
        }
)
@SQLDelete(sql = "UPDATE user_verification SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "user")
public class UserVerification extends BaseTenantEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Shared PK: BaseTenantEntity.id <-> User.id
     */
    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_verification_user")
    )
    private User user;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @Column(nullable = false)
    private boolean phoneVerified = false;

    /**
     * PRO: token’ni hash ko‘rinishida saqlaymiz.
     */
    @Column(name = "email_token_hash", length = 128)
    private String emailTokenHash;

    private Instant emailTokenExpiresAt;

    @Column(name = "sms_code_hash", length = 128)
    private String smsCodeHash;

    private Instant smsExpiresAt;

    private Instant lastSentAt;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserVerification other)) return false;
        return this.getId() != null && this.getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}