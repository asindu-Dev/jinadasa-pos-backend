package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;

public record SettingsResponse(String hotelName, String address, String phone, String footerMessage,
                               BigDecimal cashierDiscountLimit, BigDecimal fullPortionPrice,
                               BigDecimal fullPortionRecipePercent) {
}
