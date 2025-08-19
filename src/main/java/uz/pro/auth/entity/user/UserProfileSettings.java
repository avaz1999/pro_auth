package uz.pro.auth.entity.user;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import uz.pro.auth.entity.base.BaseTenantEntity;
import uz.pro.auth.utils.JsonbStringMapConverter;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@Entity
@Table(
        name = "user_profile_settings",
        indexes = {
                @Index(name = "ix_user_profile_settings_user", columnList = "user_id")
        }
)
@SQLDelete(sql = "UPDATE user_profile_settings SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "user")
public class UserProfileSettings extends BaseTenantEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Shared PK: BaseTenantEntity.id <-> user.id
     *
     * @MapsId bilan bir xil identifikator ishlatiladi.
     */
    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_prefs_user")
    )
    private User user;

    @Convert(converter = JsonbStringMapConverter.class)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> prefs = new HashMap<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProfileSettings other)) return false;
        return this.getId() != null && this.getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
