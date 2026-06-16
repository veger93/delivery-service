package com.service.deliveryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeliveryRequest {

    @NotNull(message = "ID заказа обязателен")
    private Long orderId;

    @NotBlank(message = "Email пользователя обязателен")
    private String userEmail;

    @NotBlank(message = "Адрес доставки обязателен")
    private String deliveryAddress;
}
