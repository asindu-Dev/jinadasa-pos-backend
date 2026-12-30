package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.SettingsResponse;
import com.asindu.jinadasa_pos.entity.Settings;
import org.springframework.stereotype.Component;

@Component
public class SettingsMapper {
    public SettingsResponse toResponse(Settings s) {
        return new SettingsResponse(s.getHotelName(), s.getAddress(), s.getPhone(), s.getFooterMessage(),
                s.getOpeningHours(), s.getFoundedYear(), s.getImageVersion(),
                s.getCashierDiscountLimit(), s.getFullPortionPrice(), s.getFullPortionRecipePercent());
    }
}
