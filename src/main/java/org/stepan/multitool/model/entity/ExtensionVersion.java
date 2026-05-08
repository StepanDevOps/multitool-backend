package org.stepan.multitool.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "extension_versions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExtensionVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long extensionId;

    @Column(nullable = false)
    private String versionNumber;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String releaseNotes;

    @Column(nullable = false)
    private LocalDateTime releasedAt;

    @Column(nullable = false)
    private Long fileSize;

    @Column(nullable = false, unique = true)
    private String sha256;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "extension_id", insertable = false, updatable = false)
    private Extension extension;
}

