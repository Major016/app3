package cn.caijiajia.collectioncore.domain.enums.aidecision;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ScheduleSource 枚举单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
class ScheduleSourceTest {

    @Test
    void shouldHaveThreeValues() {
        assertEquals(3, ScheduleSource.values().length);
    }

    @Test
    void shouldContainScheduleApi() {
        ScheduleSource source = ScheduleSource.SCHEDULE_API;
        assertEquals("SCHEDULE_API", source.getCode());
        assertEquals("大脑API拉取", source.getDesc());
    }

    @Test
    void shouldContainFallbackPrevDay() {
        ScheduleSource source = ScheduleSource.FALLBACK_PREV_DAY;
        assertEquals("FALLBACK_PREV_DAY", source.getCode());
        assertEquals("降级-上日Schedule", source.getDesc());
    }

    @Test
    void shouldContainDefaultConservative() {
        ScheduleSource source = ScheduleSource.DEFAULT_CONSERVATIVE;
        assertEquals("DEFAULT_CONSERVATIVE", source.getCode());
        assertEquals("降级-默认保守策略", source.getDesc());
    }

    @Test
    void shouldValueOfWork() {
        assertEquals(ScheduleSource.SCHEDULE_API, ScheduleSource.valueOf("SCHEDULE_API"));
        assertEquals(ScheduleSource.FALLBACK_PREV_DAY, ScheduleSource.valueOf("FALLBACK_PREV_DAY"));
        assertEquals(ScheduleSource.DEFAULT_CONSERVATIVE, ScheduleSource.valueOf("DEFAULT_CONSERVATIVE"));
    }

    @Test
    void shouldCodeMatchEnumName() {
        for (ScheduleSource source : ScheduleSource.values()) {
            assertEquals(source.name(), source.getCode());
        }
    }
}
