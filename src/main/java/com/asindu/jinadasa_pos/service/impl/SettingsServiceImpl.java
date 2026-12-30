package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.UpdateSettingsRequest;
import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.SettingsResponse;
import com.asindu.jinadasa_pos.entity.HotelImage;
import com.asindu.jinadasa_pos.entity.Settings;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.SettingsMapper;
import com.asindu.jinadasa_pos.repository.HotelImageRepository;
import com.asindu.jinadasa_pos.repository.SettingsRepository;
import com.asindu.jinadasa_pos.service.SettingsService;
import com.asindu.jinadasa_pos.util.ImageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {
    private final SettingsRepository settings;
    private final HotelImageRepository images;
    private final SettingsMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public SettingsResponse get() {
        return mapper.toResponse(load());
    }

    @Override
    @Transactional
    public SettingsResponse update(UpdateSettingsRequest request) {
        if (request.foundedYear() != null && request.foundedYear() > Year.now(ZoneId.of("Asia/Colombo")).getValue()) {
            throw new BusinessRuleException("The year the hotel started cannot be in the future.");
        }
        Settings s = load();
        s.setHotelName(request.hotelName().trim());
        s.setAddress(request.address().trim());
        s.setPhone(request.phone().trim());
        s.setFooterMessage(request.footerMessage().trim());
        s.setOpeningHours(request.openingHours().trim());
        s.setFoundedYear(request.foundedYear());
        s.setCashierDiscountLimit(request.cashierDiscountLimit());
        s.setFullPortionPrice(request.fullPortionPrice());
        s.setFullPortionRecipePercent(request.fullPortionRecipePercent());
        return mapper.toResponse(s);
    }

    @Override
    @Transactional(readOnly = true)
    public ImageFile getImage() {
        return images.findById(Settings.ONLY_ID).map(i -> new ImageFile(i.getContentType(), i.getData()))
                .orElseThrow(() -> new ResourceNotFoundException("Photo"));
    }

    @Override
    @Transactional
    public SettingsResponse saveImage(byte[] data) {
        Settings s = load();
        images.save(new HotelImage(Settings.ONLY_ID, ImageUtil.check(data), data));
        s.setImageVersion(UUID.randomUUID().toString());
        return mapper.toResponse(s);
    }

    @Override
    @Transactional
    public SettingsResponse deleteImage() {
        Settings s = load();
        images.deleteById(Settings.ONLY_ID);
        s.setImageVersion(null);
        return mapper.toResponse(s);
    }

    private Settings load() {
        return settings.findById(Settings.ONLY_ID).orElseThrow();
    }
}
