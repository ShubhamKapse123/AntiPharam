package com.pharma.catalog.infrastructure.persistence;

import com.pharma.catalog.domain.model.Drug;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DrugRepository extends JpaRepository<Drug, Long> {
    
    Optional<Drug> findByDrugCode(String drugCode);
    
    @Query(value = "SELECT * FROM drugs WHERE MATCH(name) AGAINST(?1 IN BOOLEAN MODE)", nativeQuery = true)
    Page<Drug> searchByName(String keyword, Pageable pageable);
}
