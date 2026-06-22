package com.example.OMS_1.Service;

import com.example.OMS_1.DTO.LoginResponseDTO;
import com.example.OMS_1.DTO.LoginSuccessResponseDTO;
import com.example.OMS_1.DTO.UpdateUserRequestDTO;
import com.example.OMS_1.DTO.UserRequestDTO;
import com.example.OMS_1.DTO.UserResponseDTO;
import com.example.OMS_1.Entity.UserEntity;
import com.example.OMS_1.Repository.UserRepository;
import com.example.OMS_1.Security.CustomUserDetails;
import com.example.OMS_1.Security.JwtService;
import com.example.OMS_1.enums.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponseDTO registration(UserRequestDTO userRequestDTO) {

        if (userRepository.findByEmail(userRequestDTO.getEmail()).isPresent()) {
            throw new RuntimeException("User with email " + userRequestDTO.getEmail() + " already exists");
        }

        // Allow manager registration, but block ADMIN registration for security
        Role userRole = Role.CUSTOMER;
        if (userRequestDTO.getRole() == Role.MANAGER) {
            userRole = Role.MANAGER;
        }

        UserEntity user = UserEntity.builder()
                .fullName(userRequestDTO.getFullName())
                .email(userRequestDTO.getEmail())
                .password(passwordEncoder.encode(userRequestDTO.getPassword()))
                .phone(userRequestDTO.getPhone())
                .role(userRole)
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserEntity savedUser = userRepository.save(user);

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String token = jwtService.generateToken(userDetails);

        return LoginResponseDTO.builder()
                .token(token)
                .userId(savedUser.getId())
                .build();
    }

    public LoginSuccessResponseDTO login(String email, String password) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);

        return LoginSuccessResponseDTO.builder()
                .message("Login successful")
                .userId(user.getId())
                .token(token)
                .role(user.getRole().name())
                .email(user.getEmail())
                .build();
    }

    public UserResponseDTO updateProfile(String email, UpdateUserRequestDTO updateUserRequestDTO) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));

        if (updateUserRequestDTO.getFullName() != null) {
            user.setFullName(updateUserRequestDTO.getFullName());
        }
        if (updateUserRequestDTO.getPhone() != null) {
            user.setPhone(updateUserRequestDTO.getPhone());
        }
        if (updateUserRequestDTO.getPassword() != null && !updateUserRequestDTO.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updateUserRequestDTO.getPassword()));
        }

        userRepository.save(user);

        return mapToResponseDTO(user);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public List<UserResponseDTO> getAllManagers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.MANAGER)
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public UserResponseDTO getUserById(UUID id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return mapToResponseDTO(user);
    }

    public UserResponseDTO createUser(UserRequestDTO userRequestDTO) {
        if (userRepository.findByEmail(userRequestDTO.getEmail()).isPresent()) {
            throw new RuntimeException("User with email " + userRequestDTO.getEmail() + " already exists");
        }

        Role userRole = userRequestDTO.getRole() != null ? userRequestDTO.getRole() : Role.CUSTOMER;

        UserEntity user = UserEntity.builder()
                .fullName(userRequestDTO.getFullName())
                .email(userRequestDTO.getEmail())
                .password(passwordEncoder.encode(userRequestDTO.getPassword()))
                .phone(userRequestDTO.getPhone())
                .role(userRole)
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserEntity savedUser = userRepository.save(user);
        return mapToResponseDTO(savedUser);
    }

    public UserResponseDTO updateUser(UUID id, UpdateUserRequestDTO request) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        UserEntity updatedUser = userRepository.save(user);
        return mapToResponseDTO(updatedUser);
    }

    public UserResponseDTO changeUserStatus(UUID id, String status) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setStatus(status.toUpperCase());
        UserEntity updatedUser = userRepository.save(user);
        return mapToResponseDTO(updatedUser);
    }

    public UserResponseDTO deleteUser(UUID id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        userRepository.delete(user);
        return mapToResponseDTO(user);
    }

    private UserResponseDTO mapToResponseDTO(UserEntity user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().toString())
                .status(user.getStatus())
                .build();
    }
}