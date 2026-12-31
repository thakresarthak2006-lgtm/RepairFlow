
package com.repairflow.repairflow.service;

import com.repairflow.repairflow.dto.LoginRequest;
import com.repairflow.repairflow.dto.LoginResponse;
import com.repairflow.repairflow.dto.RegisterRequest;
import com.repairflow.repairflow.entity.Role;
import com.repairflow.repairflow.entity.User;
import com.repairflow.repairflow.exception.DuplicateResourceException;
import com.repairflow.repairflow.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String registerCustomer(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered!"
            );
        }

        if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new DuplicateResourceException(
                    "Mobile number already registered!"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setMobileNumber(request.getMobileNumber());
        user.setEmail(request.getEmail());

        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.CUSTOMER);
        user.setUserCode("C" + System.currentTimeMillis());

        userRepository.save(user);

        return "Customer registered successfully!";
    }

    public LoginResponse login(LoginRequest request) {

        // 1. Find user using email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid email or password!"
                        )
                );

        // 2. Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException(
                    "Invalid email or password!"
            );
        }

        // 3. Check whether account is active
        if (!user.isActive()) {
            throw new DisabledException(
                    "Your account is inactive!"
            );
        }

        // 4. Generate JWT token
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        // 5. Return login response with database ID
        return new LoginResponse(
                token,
                user.getId(),
                user.getUserCode(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
