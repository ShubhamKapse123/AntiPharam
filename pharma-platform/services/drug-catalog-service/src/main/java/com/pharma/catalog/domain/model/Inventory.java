package com.pharma.catalog.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drug_id", unique = true, nullable = false)
    private Long drugId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "reserved_qty", nullable = false)
    private Integer reservedQty;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Version
    private Long version;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (reservedQty == null) {
            reservedQty = 0;
        }
    }
}
