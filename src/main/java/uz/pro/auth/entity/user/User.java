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
        name = "users",
        indexes = {
                @Index(name = "ix_users_tenant_enabled_deleted", columnList = "tenant_id, deleted_at"),
                @Index(name = "ix_users_tenant_locked_until", columnList = "tenant_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_users_tenant_username", columnNames = {"tenant_id", "username"})
        }
)
@SQLDelete(sql = "UPDATE users SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"security", "verification", "profileSettings"})
public class User extends BaseTenantEntity {

    /**
     * Unique handle (tenant scope’da unique).
     */
    @Column(name = "username", nullable = false, length = 120)
    private String username;

    /**
     * Optional email — tenant scope’da unique (partial index bilan).
     */
    @Column(name = "email", length = 150)
    private String email;

    /**
     * Optional phone — tenant scope’da unique (partial index bilan).
     */
    @Column(name = "phone", length = 15)
    private String phone;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "locale", length = 10)
    private String locale = "uz";

    @Column(name = "timezone", length = 64)
    private String timezone = "Asia/Tashkent";

    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    @Column(name = "position", length = 50)
    private String position;


    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, optional = false)
    private UserSecurity security;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, optional = false)
    private UserVerification verification;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserProfileSettings profileSettings;


    public void setSecurity(UserSecurity sec) {
        this.security = sec;
        if (sec != null) sec.setUser(this);
    }

    public void setVerification(UserVerification ver) {
        this.verification = ver;
        if (ver != null) ver.setUser(this);
    }

    public void setProfileSettings(UserProfileSettings prefs) {
        this.profileSettings = prefs;
        if (prefs != null) prefs.setUser(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return this.getId() != null && this.getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}