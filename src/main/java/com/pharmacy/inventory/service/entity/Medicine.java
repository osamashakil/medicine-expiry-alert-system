package com.pharmacy.inventory.service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "medicine_name", nullable = false)
    private String medicineName;

    @Column(name = "description")
    private String description;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "stock", nullable = false)
    private Long stock;
    @Column(name = "batch_number", nullable = false)
    private String batchNumber;

    @Column(name = "manufacturer_name", nullable = false)
    private String manufacturer;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @JsonFormat(pattern = "dd/MM/yy HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "dd/MM/yy HH:mm:ss")
    @Column(name = "last_updated_at", nullable = false)
    private LocalDateTime lastUpdatedAt;
    @Column(name = "minimum_stock")
    private Long minStock;

    @Column(name = "expiry_Alert_Sent" )
    private boolean expiryAlertSent; // Prevents your app from sending the same WhatsApp/email alert every day once a batch enters the expiry window.

    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean default false")
    private boolean deleted = false;
    @JsonFormat(pattern = "dd/MM/yy HH:mm:ss")
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;


    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.lastUpdatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastUpdatedAt = LocalDateTime.now();
    }
}
