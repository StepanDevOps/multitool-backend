package org.stepan.multitool.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.stepan.multitool.model.entity.Extension;

@Repository
public interface ExtensionRepository extends JpaRepository<Extension, Long> {

    @Query("SELECT e FROM Extension e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(e.description) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Extension> searchByNameOrDescription(String search, Pageable pageable);

    Page<Extension> findAll(Pageable pageable);
}

