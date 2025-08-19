package uz.pro.auth.entity.rbac;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseTenantEntity;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Entity
@Table(
        name = "role_permissions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_role_permissions_tenant_role_perm",
                        columnNames = {"tenant_id", "role_id", "permission_id"})
        },
        indexes = {
                @Index(name = "ix_role_permissions_role", columnList = "role_id"),
                @Index(name = "ix_role_permissions_perm", columnList = "permission_id")
        }
)
@SQLDelete(sql = "UPDATE role_permissions SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class RolePermission extends BaseTenantEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id",
            foreignKey = @ForeignKey(name = "fk_role_permissions_role"))
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "permission_id",
            foreignKey = @ForeignKey(name = "fk_role_permissions_permission"))
    private Permission permission;

}