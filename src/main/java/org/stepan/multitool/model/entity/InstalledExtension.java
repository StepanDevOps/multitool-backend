package org.stepan.multitool.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "installed_extensions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstalledExtension {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long extensionId;

    @Column(nullable = false)
    private String installedVersion;

    @Builder.Default
    @Column(nullable = false)
    private Boolean isEnabled = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime installedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "extension_id", insertable = false, updatable = false)
    private Extension extension;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @PrePersist
    public void prePersist() {
        if (this.installedAt == null) {
            this.installedAt = LocalDateTime.now();
        }
    }
}

