package com.example.OMS_1.DTO;

import lombok.*;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginSuccessResponseDTO {
    private String message;
    private UUID userId;
    private String token;
    private String role;
    private String email;
}
