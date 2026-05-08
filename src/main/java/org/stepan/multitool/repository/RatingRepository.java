package org.stepan.multitool.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.stepan.multitool.model.entity.Rating;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByExtensionId(Long extensionId);

    Optional<Rating> findByUserIdAndExtensionId(Long userId, Long extensionId);

    boolean existsByUserIdAndExtensionId(Long userId, Long extensionId);
}

