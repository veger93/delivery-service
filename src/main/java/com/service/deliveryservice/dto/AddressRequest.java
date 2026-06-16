package com.service.deliveryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressRequest {

    @NotBlank(message = "Метка адреса обязательна")
    @Size(max = 50, message = "Метка не более 50 символов")
    private String label;

    @NotBlank(message = "Город обязателен")
    private String city;

    @NotBlank(message = "Улица обязательна")
    private String street;

    @NotBlank(message = "Номер дома обязателен")
    private String building;

    private String apartment;

    @Size(max = 500, message = "Комментарий не более 500 символов")
    private String comment;

    private Boolean isDefault;
}
