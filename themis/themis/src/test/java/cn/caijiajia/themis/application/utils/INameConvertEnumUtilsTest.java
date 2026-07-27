package cn.caijiajia.themis.application.utils;

import cn.caijiajia.themis.domain.enums.ApplyStatus;
import org.junit.jupiter.api.Test;

class INameConvertEnumUtilsTest {

    @Test
    void convertToEnum() {
        ApplyStatus applyStatus = INameConvertEnumUtils.convertToEnum(ApplyStatus.class, ApplyStatus.PROCESSING.name());
        assert ApplyStatus.PROCESSING.equals(applyStatus);
    }
}