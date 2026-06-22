package com.example.OMS_1.DTO;

import com.example.OMS_1.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserRequestDTO {
    private String fullName;
    private String email;
    private String password;
    private String phone;
    private Role role;
}
