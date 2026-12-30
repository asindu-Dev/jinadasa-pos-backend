package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.UpdateSettingsRequest;
import com.asindu.jinadasa_pos.dto.response.SettingsResponse;
import com.asindu.jinadasa_pos.entity.Settings;
import com.asindu.jinadasa_pos.mapper.SettingsMapper;
import com.asindu.jinadasa_pos.repository.SettingsRepository;
import com.asindu.jinadasa_pos.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {
    private final SettingsRepository settings;
    private final SettingsMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public SettingsResponse get() {
        return mapper.toResponse(load());
    }

    @Override
    @Transactional
    public SettingsResponse update(UpdateSettingsRequest request) {
        Settings s = load();
        s.setHotelName(request.hotelName().trim());
        s.setAddress(request.address().trim());
        s.setPhone(request.phone().trim());
        s.setFooterMessage(request.footerMessage().trim());
        s.setCashierDiscountLimit(request.cashierDiscountLimit());
        s.setFullPortionPrice(request.fullPortionPrice());
        s.setFullPortionRecipePercent(request.fullPortionRecipePercent());
        return mapper.toResponse(s);
    }

    private Settings load() {
        return settings.findById(Settings.ONLY_ID).orElseThrow();
    }
}
