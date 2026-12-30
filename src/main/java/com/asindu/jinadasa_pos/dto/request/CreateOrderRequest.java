package com.asindu.jinadasa_pos.dto.request;

import com.asindu.jinadasa_pos.enums.DiscountType;
import com.asindu.jinadasa_pos.enums.OrderType;
import com.asindu.jinadasa_pos.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull(message = "The request key is missing") UUID requestKey,
        @NotNull(message = "Choose dine-in or takeaway") OrderType orderType,
        Long customerId,
        @NotEmpty(message = "Add at least one dish") @Size(max = 100, message = "Use 100 lines or fewer")
        List<@Valid @NotNull OrderLineRequest> lines,
        @Valid Discount discount,
        @Valid OwnerApproval ownerApproval,
        @NotNull(message = "Choose how the customer pays") PaymentMethod paymentMethod,
        @PositiveOrZero(message = "Cannot be less than 0")
        @Digits(integer = 8, fraction = 2, message = "Use up to 2 decimal places") BigDecimal cashReceived,
        /* The total the cashier saw. The order is refused if it no longer matches. */
        @NotNull(message = "The total is missing") BigDecimal expectedTotal) {

    public record Discount(
            @NotNull(message = "Choose Rs. or %") DiscountType type,
            @NotNull(message = "Enter the discount") @PositiveOrZero(message = "Cannot be less than 0")
            @Digits(integer = 8, fraction = 2, message = "Use up to 2 decimal places") BigDecimal value) {
    }

    public record OwnerApproval(@NotBlank(message = "Enter the owner's username") String username,
                                @NotBlank(message = "Enter the owner's password") String password) {
        @Override
        public String toString() {
            return "OwnerApproval[username=" + username + ", password=hidden]";
        }
    }
}
