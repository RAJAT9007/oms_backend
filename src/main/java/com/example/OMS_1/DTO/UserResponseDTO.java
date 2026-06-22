package com.example.OMS_1.DTO;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {

    private UUID id;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String status;
}
