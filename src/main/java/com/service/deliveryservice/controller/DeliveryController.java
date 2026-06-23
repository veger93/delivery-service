package com.service.deliveryservice.controller;

import com.service.deliveryservice.dto.DeliveryRequest;
import com.service.deliveryservice.dto.DeliveryResponse;
import com.service.deliveryservice.entity.Delivery;
import com.service.deliveryservice.service.DeliveryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    private String getUserEmail(HttpServletRequest request) {
        String email = (String) request.getAttribute("X-User-Email");
        if (email == null) throw new RuntimeException("Пользователь не авторизован");
        return email;
    }

    // Создать доставку для заказа
    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(
            @Valid @RequestBody DeliveryRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(deliveryService.createDelivery(request));
    }

    // Статус доставки по ID заказа — пользователь отслеживает свой заказ
    @GetMapping("/order/{orderId}")
    public ResponseEntity<DeliveryResponse> getByOrderId(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.getDeliveryByOrderId(orderId));
    }

    // История доставок текущего пользователя
    @GetMapping("/my")
    public ResponseEntity<List<DeliveryResponse>> getMyDeliveries(
            HttpServletRequest request) {
        return ResponseEntity.ok(
                deliveryService.getUserDeliveries(getUserEmail(request)));
    }

    // Обновить статус — вызывает курьер/диспетчер
    @PatchMapping("/{id}/status")
    public ResponseEntity<DeliveryResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam Delivery.DeliveryStatus status,
            @RequestParam(required = false) String courierName,
            @RequestParam(required = false) String courierPhone) {
        return ResponseEntity.ok(
                deliveryService.updateStatus(id, status, courierName, courierPhone));
    }
}