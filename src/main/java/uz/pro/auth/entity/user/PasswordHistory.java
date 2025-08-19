package uz.pro.auth.entity.user;

import jakarta.persistence.*;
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
        name = "password_history",
        indexes = {
                @Index(name = "ix_pwd_hist_tenant_user_created", columnList = "tenant_id,user_id,created_at")
        }
)
@SQLDelete(sql = "UPDATE password_history SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PasswordHistory extends BaseTenantEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_pwd_hist_user"))
    private User user;

    @Column(name = "password_hash", nullable = false, length = 200)
    private String passwordHash;

}
