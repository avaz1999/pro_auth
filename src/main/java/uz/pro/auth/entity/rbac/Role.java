package uz.pro.auth.entity.rbac;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseTenantEntity;

@Entity
@Table(
        name = "roles",
        // name per-tenant unique (soft-delete bilan qayta nom ishlatish uchun partial unique ni Flyway’da beramiz)
        indexes = {
                @Index(name = "ix_roles_tenant_system", columnList = "tenant_id,is_system")
        }
)
@SQLDelete(sql = "UPDATE roles SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class Role extends BaseTenantEntity {

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "is_system", nullable = false)
    private boolean isSystem = false;
}