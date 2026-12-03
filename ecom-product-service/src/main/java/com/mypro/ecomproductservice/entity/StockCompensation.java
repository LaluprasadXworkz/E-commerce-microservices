
package com.mypro.ecomproductservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "stock_compensations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_stock_compensation_id",
                        columnNames = "compensation_id"
                )
        }
)
@Getter
@Setter
public class StockCompensation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "compensation_id", nullable = false, unique = true)
    private String compensationId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Long quantity;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
