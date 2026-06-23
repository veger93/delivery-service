package com.service.deliveryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddressResponse {

    private Long id;
    private String label;
    private String city;
    private String street;
    private String building;
    private String apartment;
    private String comment;
    private Boolean isDefault;

    // Полный адрес одной строкой — удобно для отображения
    private String fullAddress;
}
