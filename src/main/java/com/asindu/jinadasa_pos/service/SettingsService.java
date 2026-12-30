package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.UpdateSettingsRequest;
import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.SettingsResponse;

public interface SettingsService {
    SettingsResponse get();

    SettingsResponse update(UpdateSettingsRequest request);

    ImageFile getImage();

    SettingsResponse saveImage(byte[] data);

    SettingsResponse deleteImage();
}
