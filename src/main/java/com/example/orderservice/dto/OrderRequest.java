package com.example.orderservice.dto;

import lombok.*;
import org.antlr.v4.runtime.misc.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.Valid;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    @NotNull
    private String customerType;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
}
