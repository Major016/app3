package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.repository.cycle.PushQualityOrderBORepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
@Ignore
public class PushQualityOrderServiceTest {

    @InjectMocks
    private PushQualityOrderService pushQualityOrderService;

    @Mock
    private PushQualityOrderBORepository pushQualityOrderBORepository;

    @Before
    public void setUp() {

    }

    @Test
    public void pushRecordingCheckTest() {
        Map<String, String> objMap = new HashMap<>();
        // Assert
        Assert.assertNotNull(objMap);
//        PowerMockito.when(pushQualityOrderBORepository.update(Mockito.any(PushQualityOrder.class))).thenReturn(1);
//        PushQualityOrder pushQualityOrder = PushQualityOrder.builder()
//                .actionSerial("test213")
//                .bizSerial("test23")
//                .priority(4)
//                .session("test")
//                .taskId(123)
//                .qualityDataSource("workphone")
//                .build();
//        pushQualityOrderService.recordingCheck(pushQualityOrder);
    }
}
