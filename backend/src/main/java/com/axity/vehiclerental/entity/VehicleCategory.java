package com.axity.vehiclerental.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "vehicle_categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VehicleCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(name = "default_daily_rate", nullable = false)
    private BigDecimal defaultDailyRate;
}
