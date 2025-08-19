package uz.pro.auth.entity.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.Hibernate;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * Created by Avaz Absamatov
 * Date: 8/19/2025
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Accessors(chain = true)
public class BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false)
    @JsonIgnore
    private Long createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    @JsonIgnore
    private Long updatedBy;

    @JsonIgnore
    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @JsonIgnore
    @Transient
    public boolean isActive() {
        return deletedAt == null;
    }

    public void markDeleted() {
        this.deletedAt = Instant.now();
    }

    public void restore() {
        this.deletedAt = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        // Hibernate proxy’larini to‘g‘ri tekshirish
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        BaseEntity that = (BaseEntity) o;
        // Yangi (transient) obyektlarda id yo‘q; id bor bo‘lsa ID bo‘yicha solishtiramiz
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        // Class-level hash: proxy muammolarini kamaytirish uchun
        return Hibernate.getClass(this).hashCode();
    }

    @Override
    public String toString() {
        return "%s{id=%s, version=%s, deletedAt=%s}"
                .formatted(Hibernate.getClass(this).getSimpleName(), id, version, deletedAt);
    }
}
