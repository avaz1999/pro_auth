package uz.pro.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.Accessors;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseEntity;
import uz.pro.auth.status.TenantStatus;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Entity
@Table(name = "tenant",
        indexes = {
                @Index(name = "ix_tenant_slug", columnList = "slug"),
                @Index(name = "ix_tenant_status", columnList = "status")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_tenant_name", columnNames = {"name"}),
                @UniqueConstraint(name = "uk_tenant_slug", columnNames = {"slug"})
        })

@SQLDelete(sql = "UPDATE tenant SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class Tenant extends BaseEntity {

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "slug", nullable = false, length = 120)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private TenantStatus status = TenantStatus.ACTIVE;
}
