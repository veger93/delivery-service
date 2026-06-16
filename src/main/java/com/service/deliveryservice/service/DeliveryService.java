package com.service.deliveryservice.service;

import com.service.deliveryservice.dto.DeliveryRequest;
import com.service.deliveryservice.dto.DeliveryResponse;
import com.service.deliveryservice.entity.Delivery;
import com.service.deliveryservice.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    // Создать доставку для заказа
    @Transactional
    public DeliveryResponse createDelivery(DeliveryRequest request) {
        // Проверяем что доставка для этого заказа ещё не создана
        if (deliveryRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new RuntimeException(
                    "Доставка для заказа " + request.getOrderId() + " уже существует");
        }

        Delivery delivery = Delivery.builder()
                .orderId(request.getOrderId())
                .userEmail(request.getUserEmail())
                .deliveryAddress(request.getDeliveryAddress())
                .status(Delivery.DeliveryStatus.PENDING)
                .build();

        return toResponse(deliveryRepository.save(delivery));
    }

    // Получить доставку по ID заказа
    public DeliveryResponse getDeliveryByOrderId(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Доставка для заказа " + orderId + " не найдена"));
        return toResponse(delivery);
    }

    // История доставок пользователя
    public List<DeliveryResponse> getUserDeliveries(String userEmail) {
        return deliveryRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Обновить статус доставки — вызывает курьер или диспетчер
    @Transactional
    public DeliveryResponse updateStatus(Long deliveryId,
                                         Delivery.DeliveryStatus newStatus,
                                         String courierName,
                                         String courierPhone) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException(
                        "Доставка не найдена с id: " + deliveryId));

        validateStatusTransition(delivery.getStatus(), newStatus);

        delivery.setStatus(newStatus);

        // Назначаем курьера когда статус переходит в ASSIGNED
        if (newStatus == Delivery.DeliveryStatus.ASSIGNED) {
            delivery.setCourierName(courierName);
            delivery.setCourierPhone(courierPhone);
            // Ожидаемое время доставки — 30 минут от назначения
            delivery.setEstimatedTime(LocalDateTime.now().plusMinutes(30));
        }

        // Фиксируем время доставки
        if (newStatus == Delivery.DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());
        }

        return toResponse(deliveryRepository.save(delivery));
    }

    // Проверяем что переход между статусами логически корректен
    private void validateStatusTransition(Delivery.DeliveryStatus current,
                                          Delivery.DeliveryStatus next) {
        boolean valid = switch (current) {
            case PENDING   -> next == Delivery.DeliveryStatus.ASSIGNED
                    || next == Delivery.DeliveryStatus.CANCELLED;
            case ASSIGNED  -> next == Delivery.DeliveryStatus.PICKED_UP
                    || next == Delivery.DeliveryStatus.CANCELLED;
            case PICKED_UP -> next == Delivery.DeliveryStatus.ON_THE_WAY;
            case ON_THE_WAY -> next == Delivery.DeliveryStatus.DELIVERED;
            // Из финальных статусов выйти нельзя
            case DELIVERED, CANCELLED -> false;
        };

        if (!valid) {
            throw new RuntimeException(
                    "Нельзя перейти из статуса " + current + " в " + next);
        }
    }

    private DeliveryResponse toResponse(Delivery delivery) {
        return DeliveryResponse.builder()
                .id(delivery.getId())
                .orderId(delivery.getOrderId())
                .userEmail(delivery.getUserEmail())
                .deliveryAddress(delivery.getDeliveryAddress())
                .status(delivery.getStatus().name())
                .courierName(delivery.getCourierName())
                .courierPhone(delivery.getCourierPhone())
                .estimatedTime(delivery.getEstimatedTime())
                .deliveredAt(delivery.getDeliveredAt())
                .createdAt(delivery.getCreatedAt())
                .build();
    }
}
