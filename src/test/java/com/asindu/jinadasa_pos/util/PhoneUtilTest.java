package com.asindu.jinadasa_pos.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PhoneUtilTest {
    @Test
    void ignoresSpacesDashesAndCountryCode() {
        assertThat(PhoneUtil.normalize("077-123 4567")).isEqualTo("0771234567");
        assertThat(PhoneUtil.normalize("+94 77 123 4567")).isEqualTo("0771234567");
    }
}
