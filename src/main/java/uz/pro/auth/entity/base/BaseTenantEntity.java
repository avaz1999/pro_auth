package uz.pro.auth.entity.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@MappedSuperclass
@Getter
@Setter
@Accessors(chain = true)
public class BaseTenantEntity extends BaseEntity {
    @JsonIgnore
    @Column(name = "tenant_id", nullable = false, updatable = false)
    protected Long tenantId;
}
