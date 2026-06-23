package com.service.deliveryservice.service;

import com.service.deliveryservice.dto.AddressRequest;
import com.service.deliveryservice.dto.AddressResponse;
import com.service.deliveryservice.entity.Address;
import com.service.deliveryservice.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;

    public List<AddressResponse> getUserAddresses(String userEmail) {
        return addressRepository.findByUserEmail(userEmail)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public AddressResponse getAddressById(String userEmail, Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Адрес не найден с id: " + id));

        if (!address.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Доступ запрещён");
        }

        return toResponse(address);
    }

    @Transactional
    public AddressResponse createAddress(String userEmail, AddressRequest request) {
        boolean makeDefault = Boolean.TRUE.equals(request.getIsDefault());

        // Если новый адрес помечен как дефолтный — снимаем флаг со старого
        if (makeDefault) {
            addressRepository.findByUserEmailAndIsDefaultTrue(userEmail)
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        addressRepository.save(existing);
                    });
        }

        // Если это первый адрес пользователя — автоматически делаем его дефолтным
        boolean isFirstAddress = !addressRepository.existsByUserEmail(userEmail);

        Address address = Address.builder()
                .userEmail(userEmail)
                .label(request.getLabel())
                .city(request.getCity())
                .street(request.getStreet())
                .building(request.getBuilding())
                .apartment(request.getApartment())
                .comment(request.getComment())
                .isDefault(makeDefault || isFirstAddress)
                .build();

        return toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(String userEmail,
                                         Long id,
                                         AddressRequest request) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Адрес не найден с id: " + id));

        if (!address.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Доступ запрещён");
        }

        // Если делаем этот адрес дефолтным — снимаем флаг со старого
        if (Boolean.TRUE.equals(request.getIsDefault()) && !address.getIsDefault()) {
            addressRepository.findByUserEmailAndIsDefaultTrue(userEmail)
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        addressRepository.save(existing);
                    });
            address.setIsDefault(true);
        }

        address.setLabel(request.getLabel());
        address.setCity(request.getCity());
        address.setStreet(request.getStreet());
        address.setBuilding(request.getBuilding());
        address.setApartment(request.getApartment());
        address.setComment(request.getComment());

        return toResponse(addressRepository.save(address));
    }

    @Transactional
    public void deleteAddress(String userEmail, Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Адрес не найден с id: " + id));

        if (!address.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Доступ запрещён");
        }

        addressRepository.delete(address);
    }

    private AddressResponse toResponse(Address address) {
        // Собираем полный адрес одной строкой
        String fullAddress = String.format("%s, %s, д. %s%s",
                address.getCity(),
                address.getStreet(),
                address.getBuilding(),
                address.getApartment() != null
                        ? ", кв. " + address.getApartment() : "");

        return AddressResponse.builder()
                .id(address.getId())
                .label(address.getLabel())
                .city(address.getCity())
                .street(address.getStreet())
                .building(address.getBuilding())
                .apartment(address.getApartment())
                .comment(address.getComment())
                .isDefault(address.getIsDefault())
                .fullAddress(fullAddress)
                .build();
    }
}
