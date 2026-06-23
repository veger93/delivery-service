package com.service.deliveryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeliveryResponse {

    private Long id;
    private Long orderId;
    private String userEmail;
    private String deliveryAddress;
    private String status;
    private String courierName;
    private String courierPhone;
    private LocalDateTime estimatedTime;
    private LocalDateTime deliveredAt;
    private LocalDateTime createdAt;
}