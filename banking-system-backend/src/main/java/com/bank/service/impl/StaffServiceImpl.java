package com.bank.service.impl;

import com.bank.dto.CreateUserRequest;
import com.bank.dto.UserActivityResponse;
import com.bank.dto.UserResponse;
import com.bank.dto.UserUpdateRequest;
import com.bank.enums.Role;
import com.bank.enums.UserStatus;
import com.bank.model.BranchLocation;
import com.bank.model.RoleDefinition;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.BranchLocationRepository;
import com.bank.repository.RoleDefinitionRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.service.AuditLogService;
import com.bank.service.StaffService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffServiceImpl implements StaffService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final RoleDefinitionRepository roleDefinitionRepository;
    private final BranchLocationRepository branchLocationRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;

    public StaffServiceImpl(
            UserRepository userRepository,
            AccountRepository accountRepository,
            RoleDefinitionRepository roleDefinitionRepository,
            BranchLocationRepository branchLocationRepository,
            TransactionRepository transactionRepository,
            AuditLogService auditLogService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.roleDefinitionRepository = roleDefinitionRepository;
        this.branchLocationRepository = branchLocationRepository;
        this.transactionRepository = transactionRepository;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates manager or staff users while enforcing role hierarchy and branch ownership rules.
     */
    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (performedBy.getRole() == Role.STAFF) {
            throw new AccessDeniedException("Staff cannot create portal users");
        }
        if (request.role() != Role.MANAGER && request.role() != Role.STAFF) {
            throw new AccessDeniedException("Portal users are self-registered; only staff and manager roles can be created here");
        }
        if (request.role() == Role.MANAGER && performedBy.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only admins can create manager users");
        }
        if (performedBy.getRole() == Role.MANAGER && request.role() != Role.STAFF) {
            throw new AccessDeniedException("Managers can only create STAFF users");
        }
        if (request.phoneNumber() != null && userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        User user = new User(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.role()
        );
        user.setName(request.name() != null ? request.name() : request.username());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setAddress(request.address());
        user.setPinCode(request.pinCode());
        user.setDateOfBirth(request.dateOfBirth());
        user.setGender(request.gender());
        RoleDefinition roleDefinition = roleDefinitionRepository.findByCode(request.role())
                .orElseThrow(() -> new EntityNotFoundException("Role not found"));
        user.setRoleDefinition(roleDefinition);
        BranchLocation branch = resolveBranch(request.branchId(), performedBy);
        user.setBranch(branch);
        user = userRepository.save(user);
        auditLogService.logAsync(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                "CREATE_USER",
                "Created " + user.getRole() + " user " + user.getUsername()
        );
        return UserResponse.from(user);
    }

    /**
     * Updates user profile, status, password, role, or branch information within the caller's authority.
     */
    @Override
    @Transactional
    public UserResponse updateUser(Long userId, UserUpdateRequest request, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        assertCanManageUser(performedBy, user);

        if (request.username() != null && !request.username().isBlank() && !request.username().equals(user.getUsername())
                && userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (request.phoneNumber() != null && !request.phoneNumber().equals(user.getPhoneNumber())
                && userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        if (request.name() != null) {
            user.setName(request.name());
        }
        if (request.username() != null && !request.username().isBlank()) {
            user.setUsername(request.username());
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        if (request.email() != null) {
            user.setEmail(request.email());
        }
        if (request.phoneNumber() != null) {
            user.setPhoneNumber(request.phoneNumber());
        }
        if (request.address() != null) {
            user.setAddress(request.address());
        }
        if (request.pinCode() != null) {
            user.setPinCode(request.pinCode());
        }
        if (request.dateOfBirth() != null) {
            user.setDateOfBirth(request.dateOfBirth());
        }
        if (request.gender() != null) {
            user.setGender(request.gender());
        }
        if (request.status() != null) {
            user.setStatus(request.status());
        }

        if (request.role() != null && request.role() != user.getRole()) {
            if (performedBy.getRole() != Role.ADMIN) {
                throw new AccessDeniedException("Only admins can change roles");
            }
            if (request.role() == Role.ADMIN) {
                throw new AccessDeniedException("Admin role cannot be assigned here");
            }
            RoleDefinition roleDefinition = roleDefinitionRepository.findByCode(request.role())
                    .orElseThrow(() -> new EntityNotFoundException("Role not found"));
            user.setRoleDefinition(roleDefinition);
        }

        if (performedBy.getRole() == Role.ADMIN && request.branchId() != null) {
            BranchLocation branch = branchLocationRepository.findById(request.branchId())
                    .orElseThrow(() -> new EntityNotFoundException("Branch not found"));
            user.setBranch(branch);
        } else if (performedBy.getRole() != Role.ADMIN) {
            user.setBranch(performedBy.getBranch());
        }

        userRepository.save(user);
        auditLogService.logAsync(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                "UPDATE_USER",
                "Updated " + user.getRole() + " user " + user.getUsername()
        );
        return UserResponse.from(user);
    }

    /**
     * Deletes a managed user after validating authority and ensuring no account is still linked.
     */
    @Override
    @Transactional
    public void deleteUser(Long userId, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        assertCanManageUser(performedBy, user);
        if (user.getId().equals(performedBy.getId())) {
            throw new IllegalArgumentException("You cannot delete your own user");
        }
        accountRepository.findByUserId(userId).ifPresent(account -> {
            throw new IllegalStateException("Delete the user's account before deleting the user");
        });

        String deletedUsername = user.getUsername();
        userRepository.delete(user);
        auditLogService.logAsync(
                performedBy.getUsername(),
                performedBy.getRole().name(),
                "DELETE_USER",
                "Deleted user " + deletedUsername
        );
    }

    /**
     * Lists users visible to the caller, with admin seeing all and others seeing their branch scope.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getUsers(String performedByUsername, Role role) {
        User performedBy = getUserByUsername(performedByUsername);
        List<User> users = performedBy.getRole() == Role.ADMIN
                ? (role == null ? userRepository.findAll() : userRepository.findByRole(role))
                : (role == null
                        ? userRepository.findAll().stream()
                                .filter(user -> user.getRole() != Role.ADMIN)
                                .filter(user -> sameBranch(performedBy, user))
                                .toList()
                        : userRepository.findByRoleAndBranchId(role, getRequiredBranchId(performedBy)));
        return users.stream()
                .map(UserResponse::from)
                .toList();
    }

    /**
     * Returns a user profile, optional linked account, and recent transactions for activity drill-down.
     */
    @Override
    @Transactional(readOnly = true)
    public UserActivityResponse getUserActivity(Long userId, String performedByUsername) {
        User performedBy = getUserByUsername(performedByUsername);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        if (performedBy.getRole() != Role.ADMIN && !sameBranch(performedBy, user)) {
            throw new AccessDeniedException("Branch access denied");
        }
        return new UserActivityResponse(
                UserResponse.from(user),
                accountRepository.findByUserId(userId).map(com.bank.dto.AccountResponse::from).orElse(null),
                accountRepository.findByUserId(userId)
                        .map(account -> transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId()).stream()
                                .limit(10)
                                .map(com.bank.dto.TransactionResponse::from)
                                .toList())
                        .orElse(List.of())
        );
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    /**
     * Decides which branch a new user should belong to based on the performer role and request payload.
     */
    private BranchLocation resolveBranch(Long branchId, User performedBy) {
        if (performedBy.getRole() == Role.ADMIN && branchId != null) {
            return branchLocationRepository.findById(branchId)
                    .orElseThrow(() -> new EntityNotFoundException("Branch not found"));
        }
        if (performedBy.getBranch() != null) {
            return performedBy.getBranch();
        }
        return branchLocationRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Branch not found"));
    }

    /**
     * Enforces the role-management hierarchy used by admin and manager flows.
     */
    private void assertCanManageUser(User performedBy, User target) {
        if (performedBy.getRole() == Role.STAFF) {
            throw new AccessDeniedException("Staff cannot manage portal users");
        }
        if (target.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Admin users cannot be modified here");
        }
        if (performedBy.getRole() == Role.MANAGER) {
            if (target.getRole() != Role.STAFF) {
                throw new AccessDeniedException("Managers can only manage staff in their branch");
            }
            if (!sameBranch(performedBy, target)) {
                throw new AccessDeniedException("Branch access denied");
            }
        }
    }

    private boolean sameBranch(User performer, User target) {
        Long performerBranchId = performer.getBranch() != null ? performer.getBranch().getId() : null;
        Long targetBranchId = target.getBranch() != null ? target.getBranch().getId() : null;
        return performerBranchId != null && performerBranchId.equals(targetBranchId);
    }

    private Long getRequiredBranchId(User user) {
        if (user.getBranch() == null) {
            throw new AccessDeniedException("Branch is not assigned");
        }
        return user.getBranch().getId();
    }
}
