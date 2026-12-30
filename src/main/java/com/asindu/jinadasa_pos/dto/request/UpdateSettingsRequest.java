package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateSettingsRequest(
        @NotBlank(message = "Enter the hotel name") @Size(max = 100, message = "Use 100 characters or fewer") String hotelName,
        @NotNull(message = "Enter the address") @Size(max = 255, message = "Use 255 characters or fewer") String address,
        @NotNull(message = "Enter the phone number") @Size(max = 50, message = "Use 50 characters or fewer") String phone,
        @NotNull(message = "Enter the message") @Size(max = 255, message = "Use 255 characters or fewer") String footerMessage,
        @NotNull(message = "Enter the opening hours") @Size(max = 100, message = "Use 100 characters or fewer") String openingHours,
        @Min(value = 1800, message = "Enter a year after 1800") Integer foundedYear,
        @NotNull(message = "Enter the limit") @DecimalMin(value = "0", message = "Use 0 to 100") @DecimalMax(value = "100", message = "Use 0 to 100")
        @Digits(integer = 3, fraction = 2, message = "Use up to 2 decimal places") BigDecimal cashierDiscountLimit,
        @NotNull(message = "Enter the price") @PositiveOrZero(message = "Cannot be less than 0")
        @Digits(integer = 8, fraction = 2, message = "Use up to 2 decimal places") BigDecimal fullPortionPrice,
        @NotNull(message = "Enter a percentage") @DecimalMin(value = "100", message = "Use 100 to 500") @DecimalMax(value = "500", message = "Use 100 to 500")
        @Digits(integer = 3, fraction = 2, message = "Use up to 2 decimal places") BigDecimal fullPortionRecipePercent) {
}
