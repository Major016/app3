package cn.caijiajia.collectioncore.domain.enums.aidecision;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ScheduleApiType 枚举单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
class ScheduleApiTypeTest {

    @Test
    void shouldHaveTwoValues() {
        assertEquals(2, ScheduleApiType.values().length);
    }

    @Test
    void shouldContainReady() {
        ScheduleApiType type = ScheduleApiType.READY;
        assertEquals("READY", type.getCode());
        assertEquals("大脑就绪探测", type.getDesc());
    }

    @Test
    void shouldContainSchedule() {
        ScheduleApiType type = ScheduleApiType.SCHEDULE;
        assertEquals("SCHEDULE", type.getCode());
        assertEquals("Schedule拉取", type.getDesc());
    }

    @Test
    void shouldValueOfWork() {
        assertEquals(ScheduleApiType.READY, ScheduleApiType.valueOf("READY"));
        assertEquals(ScheduleApiType.SCHEDULE, ScheduleApiType.valueOf("SCHEDULE"));
    }

    @Test
    void shouldCodeMatchEnumName() {
        for (ScheduleApiType type : ScheduleApiType.values()) {
            assertEquals(type.name(), type.getCode());
        }
    }
}
