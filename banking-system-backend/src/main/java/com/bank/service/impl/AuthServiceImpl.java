package com.bank.service.impl;

import com.bank.dto.AuthResponse;
import com.bank.dto.LoginRequest;
import com.bank.dto.RegisterRequest;
import com.bank.enums.Role;
import com.bank.model.BranchLocation;
import com.bank.model.RoleDefinition;
import com.bank.model.User;
import com.bank.repository.BranchLocationRepository;
import com.bank.repository.RoleDefinitionRepository;
import com.bank.repository.UserRepository;
import com.bank.security.JwtUtil;
import com.bank.service.AuditLogService;
import com.bank.service.AuthService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleDefinitionRepository roleDefinitionRepository;
    private final BranchLocationRepository branchLocationRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleDefinitionRepository roleDefinitionRepository,
            BranchLocationRepository branchLocationRepository,
            AuditLogService auditLogService,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil
    ) {
        this.userRepository = userRepository;
        this.roleDefinitionRepository = roleDefinitionRepository;
        this.branchLocationRepository = branchLocationRepository;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Creates a new USER login, assigns a branch, records audit history, and returns a signed session.
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (request.phoneNumber() != null && userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        User user = new User(request.username(), passwordEncoder.encode(request.password()), Role.USER);
        user.setName(request.name() != null ? request.name() : request.username());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setAddress(request.address());
        user.setPinCode(request.pinCode());
        user.setDateOfBirth(request.dateOfBirth());
        user.setGender(request.gender());
        RoleDefinition userRole = roleDefinitionRepository.findByCode(Role.USER)
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        user.setRoleDefinition(userRole);
        BranchLocation branch = request.branchId() != null
                ? branchLocationRepository.findById(request.branchId()).orElseThrow(() -> new EntityNotFoundException("Branch not found"))
                : branchLocationRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> new IllegalStateException("No branch is configured. Please add a branch before registering users."));
        user.setBranch(branch);
        User savedUser = userRepository.save(user);
        auditLogService.logAsync(savedUser.getUsername(), savedUser.getRole().name(), "REGISTER", "User registered");
        return toAuthResponse(savedUser);
    }

    /**
     * Authenticates username/password credentials and issues a JWT-backed response for the user.
     */
    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        auditLogService.logAsync(user.getUsername(), user.getRole().name(), "LOGIN", "User logged in");
        return toAuthResponse(user);
    }

    /**
     * Converts the domain user into the auth payload expected by the frontend after login/register.
     */
    private AuthResponse toAuthResponse(User user) {
        UserDetails details = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
        Long branchId = user.getBranch() != null ? user.getBranch().getId() : null;
        return new AuthResponse(
                jwtUtil.generateToken(details, user.getId(), user.getRole(), branchId),
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getRole(),
                branchId
        );
    }
}
