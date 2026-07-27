package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.PushQualityOrderRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.structmap.cycle.PushQualityOrderStructMapper;
import cn.caijiajia.collectioncore.domain.enums.cycle.ResponseEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.service.cycle.PushQualityOrderService;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.modelmapper.internal.util.Assert;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
@Ignore
public class PushQualityOrderControllerTest {

    @InjectMocks
    private PushQualityOrderController pushQualityOrderController;

    @Mock
    private PushQualityOrderService pushQualityOrderService;

    @Mock
    private PushQualityOrderStructMapper pushQualityOrderStructMapper;

    @Before
    public void setUp() {

    }

    @Test
    public void pushRecordingCheckTest() {
        System.out.println(System.currentTimeMillis());
        PushQualityOrder pushQualityOrder = PushQualityOrder.builder()
                .actionSerial("test213")
                .bizSerial("test23")
                .priority(4)
                .session("test")
                .taskId("123")
                .qualityDataSource("workphone")
                .build();
        PowerMockito.when(pushQualityOrderStructMapper.mapPushQualityOrder(Mockito.any(PushQualityOrderRequest.class))).thenReturn(pushQualityOrder);
        PowerMockito.when(pushQualityOrderService.addPushQualityOrder(Mockito.any(PushQualityOrder.class))).thenReturn(1);
        PushQualityOrderRequest pushQualityOrderRequest = PushQualityOrderRequest.builder()
                .actionSerial("test213")
                .bizSerial("test23")
                .priority(4)
                .callId("1231")
                .sessionType("test")
                .taskId(123)
                .source("workphone")
                .build();
        ResultDto resultDto = pushQualityOrderController.pushRecordingCheck(pushQualityOrderRequest);
        org.junit.Assert.assertNotNull(resultDto);
        Assert.isTrue(resultDto.getCode() == ResponseEnum.SUCCESS.getCode());

    }
}
