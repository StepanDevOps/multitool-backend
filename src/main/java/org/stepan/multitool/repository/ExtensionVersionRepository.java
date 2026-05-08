package org.stepan.multitool.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.stepan.multitool.model.entity.ExtensionVersion;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExtensionVersionRepository extends JpaRepository<ExtensionVersion, Long> {

    List<ExtensionVersion> findByExtensionIdOrderByReleasedAtDesc(Long extensionId);

    Optional<ExtensionVersion> findByExtensionIdAndVersionNumber(Long extensionId, String versionNumber);

    Optional<ExtensionVersion> findTopByExtensionIdOrderByReleasedAtDesc(Long extensionId);
}

