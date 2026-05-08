package org.stepan.multitool.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.stepan.multitool.model.entity.InstalledExtension;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstalledExtensionRepository extends JpaRepository<InstalledExtension, Long> {

    List<InstalledExtension> findByUserId(Long userId);

    Optional<InstalledExtension> findByUserIdAndExtensionId(Long userId, Long extensionId);

    boolean existsByUserIdAndExtensionId(Long userId, Long extensionId);

    void deleteByUserIdAndExtensionId(Long userId, Long extensionId);
}

