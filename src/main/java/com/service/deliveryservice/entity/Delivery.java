package com.service.deliveryservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Привязка к заказу из order-service
    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "user_email", nullable = false)
    private String userEmail;

    @Column(name = "delivery_address", nullable = false)
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    // Имя курьера — назначается когда заказ берут в работу
    @Column(name = "courier_name")
    private String courierName;

    // Телефон курьера для связи
    @Column(name = "courier_phone")
    private String courierPhone;

    // Ожидаемое время доставки
    @Column(name = "estimated_time")
    private LocalDateTime estimatedTime;

    // Фактическое время доставки — заполняется когда статус DELIVERED
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = DeliveryStatus.PENDING;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum DeliveryStatus {
        // Ожидает назначения курьера
        PENDING,
        // Курьер назначен и едет за заказом
        ASSIGNED,
        // Курьер забрал заказ из ресторана/склада
        PICKED_UP,
        // Курьер в пути к клиенту
        ON_THE_WAY,
        // Доставлено
        DELIVERED,
        // Доставка отменена
        CANCELLED
    }
}
