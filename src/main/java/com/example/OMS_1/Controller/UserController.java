package com.example.OMS_1.Controller;

import com.example.OMS_1.DTO.LoginRequestDTO;
import com.example.OMS_1.DTO.LoginResponseDTO;
import com.example.OMS_1.DTO.LoginSuccessResponseDTO;
import com.example.OMS_1.DTO.UpdateUserRequestDTO;
import com.example.OMS_1.DTO.UserRequestDTO;
import com.example.OMS_1.DTO.UserResponseDTO;
import com.example.OMS_1.Security.CustomUserDetails;
import com.example.OMS_1.Service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.example.OMS_1.Security.CustomUserDetails;


import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@RequestBody UserRequestDTO userRequestDTO) {
        LoginResponseDTO response = userService.registration(userRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginSuccessResponseDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        LoginSuccessResponseDTO response = userService.login(loginRequest.getEmail(), loginRequest.getPassword());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/email/update/{email}")
    public ResponseEntity<UserResponseDTO> updateStatus(@PathVariable String email,
            @RequestBody UpdateUserRequestDTO updateUserRequestDTO) {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied. Please authenticate.");
        }
        
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        String loggedInEmail = auth.getName();

        if (isAdmin || loggedInEmail.equalsIgnoreCase(email)) {
            UserResponseDTO response = userService.updateProfile(email, updateUserRequestDTO);
            return ResponseEntity.ok(response);
        }

        throw new org.springframework.security.access.AccessDeniedException("Access denied. You do not have permission to modify this profile.");
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/managers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllManagers() {
        return ResponseEntity.ok(userService.getAllManagers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable UUID id) {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied. Please authenticate.");
        }

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Object principal = auth.getPrincipal();
        if (principal instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) principal;
            UUID loggedInUserId = userDetails.getUserEntity().getId();

            if (isAdmin || loggedInUserId.equals(id)) {
                return ResponseEntity.ok(userService.getUserById(id));
            }
        }

        throw new org.springframework.security.access.AccessDeniedException("Access denied. You do not have permission to view this profile.");
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody UserRequestDTO userRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userRequestDTO));
    }

    @PatchMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable UUID id, @RequestBody UpdateUserRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @PatchMapping("/status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> changeUserStatus(@PathVariable UUID id, @RequestParam String status) {
        return ResponseEntity.ok(userService.changeUserStatus(id, status));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> deleteUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }
}