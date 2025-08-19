package uz.pro.auth.entity.rbac;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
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
        name = "permissions",
        // code per-tenant unique; partial unique ni Flyway’da beramiz
        indexes = {
                @Index(name = "ix_permissions_tenant", columnList = "tenant_id")
        }
)
@SQLDelete(sql = "UPDATE permissions SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class Permission extends BaseTenantEntity {

    @Column(name = "code", nullable = false, length = 150)
    private String code;

    @Column(name = "description", length = 500)
    private String description;
}