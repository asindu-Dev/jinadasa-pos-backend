package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;

public record SettingsResponse(String hotelName, String address, String phone, String footerMessage,
                               String openingHours, Integer foundedYear, String imageVersion,
                               BigDecimal cashierDiscountLimit, BigDecimal fullPortionPrice,
                               BigDecimal fullPortionRecipePercent) {
}
