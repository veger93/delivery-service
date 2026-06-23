package com.service.deliveryservice.controller;

import com.service.deliveryservice.dto.AddressRequest;
import com.service.deliveryservice.dto.AddressResponse;
import com.service.deliveryservice.service.AddressService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/delivery/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    private String getUserEmail(HttpServletRequest request) {
        String email = (String) request.getAttribute("X-User-Email");
        if (email == null) throw new RuntimeException("Пользователь не авторизован");
        return email;
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getUserAddresses(
            HttpServletRequest request) {
        return ResponseEntity.ok(addressService.getUserAddresses(getUserEmail(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponse> getAddressById(
            HttpServletRequest request,
            @PathVariable Long id) {
        return ResponseEntity.ok(
                addressService.getAddressById(getUserEmail(request), id));
    }

    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(
            HttpServletRequest request,
            @Valid @RequestBody AddressRequest body) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(addressService.createAddress(getUserEmail(request), body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> updateAddress(
            HttpServletRequest request,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest body) {
        return ResponseEntity.ok(
                addressService.updateAddress(getUserEmail(request), id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(
            HttpServletRequest request,
            @PathVariable Long id) {
        addressService.deleteAddress(getUserEmail(request), id);
        return ResponseEntity.noContent().build();
    }
}
