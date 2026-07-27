package cn.caijiajia.collectioncore.domain.enums.aidecision;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * InitStatus 枚举单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
class InitStatusTest {

    @Test
    void shouldHaveTwoValues() {
        assertEquals(2, InitStatus.values().length);
    }

    @Test
    void shouldContainPendingInit() {
        InitStatus status = InitStatus.PENDING_INIT;
        assertEquals("PENDING_INIT", status.getCode());
        assertEquals("待初始化", status.getDesc());
    }

    @Test
    void shouldContainInitialized() {
        InitStatus status = InitStatus.INITIALIZED;
        assertEquals("INITIALIZED", status.getCode());
        assertEquals("已完成初始化", status.getDesc());
    }

    @Test
    void shouldValueOfWork() {
        assertEquals(InitStatus.PENDING_INIT, InitStatus.valueOf("PENDING_INIT"));
        assertEquals(InitStatus.INITIALIZED, InitStatus.valueOf("INITIALIZED"));
    }

    @Test
    void shouldCodeMatchEnumName() {
        for (InitStatus status : InitStatus.values()) {
            assertEquals(status.name(), status.getCode());
        }
    }
}
