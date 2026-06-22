package com.example.OMS_1.DTO;

import com.example.OMS_1.enums.OrderStatus;
import lombok.*;

@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusDTO {

    private OrderStatus status;
}
