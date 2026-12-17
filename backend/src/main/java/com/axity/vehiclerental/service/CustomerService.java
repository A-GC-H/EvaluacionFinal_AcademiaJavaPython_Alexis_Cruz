package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.CustomerRequest;
import com.axity.vehiclerental.dto.CustomerResponse;
import com.axity.vehiclerental.entity.Customer;
import com.axity.vehiclerental.exception.ResourceNotFoundException;
import com.axity.vehiclerental.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CustomerResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public CustomerResponse create(CustomerRequest request) {
        Customer customer = Customer.builder()
                .fullName(request.fullName())
                .address(request.address())
                .birthDate(request.birthDate())
                .phoneNumber(request.phoneNumber())
                .build();
        return toResponse(customerRepository.save(customer));
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getOrThrow(id);
        customer.setFullName(request.fullName());
        customer.setAddress(request.address());
        customer.setBirthDate(request.birthDate());
        customer.setPhoneNumber(request.phoneNumber());
        return toResponse(customerRepository.save(customer));
    }

    public void delete(Long id) {
        Customer customer = getOrThrow(id);
        customerRepository.delete(customer);
    }

    private Customer getOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getFullName(), c.getAddress(), c.getBirthDate(), c.getPhoneNumber());
    }
}
