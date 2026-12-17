package com.axity.vehiclerental.service;

import com.axity.vehiclerental.dto.LoginRequest;
import com.axity.vehiclerental.dto.LoginResponse;
import com.axity.vehiclerental.entity.Employee;
import com.axity.vehiclerental.exception.ResourceNotFoundException;
import com.axity.vehiclerental.repository.EmployeeRepository;
import com.axity.vehiclerental.security.CustomUserDetailsService;
import com.axity.vehiclerental.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.employeeNumber(), request.password())
        );

        Employee employee = employeeRepository.findByEmployeeNumber(request.employeeNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado."));

        UserDetails userDetails = userDetailsService.loadUserByUsername(employee.getEmployeeNumber());
        String token = jwtService.generateToken(userDetails);

        return new LoginResponse(token, employee.getEmployeeNumber(), employee.getFullName(), employee.getRole());
    }
}
