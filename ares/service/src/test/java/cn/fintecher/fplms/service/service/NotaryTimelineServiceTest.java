package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.NotaryStatusEnum;
import cn.fintecher.fplms.entity.domain.PlcNotaryInfo;
import cn.fintecher.fplms.service.repository.PlcNotaryTimelineRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Date;


/**
 * @author
 */
public class NotaryTimelineServiceTest {
    @Mock
    PlcNotaryTimelineRepository plcNotaryTimelineRepository;
    @InjectMocks
    NotaryTimelineService notaryTimelineService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInsert() throws Exception {
        PlcNotaryInfo plcNotaryInfo = new PlcNotaryInfo();
        plcNotaryInfo.setId(0L);
        plcNotaryInfo.setBusinessNo("");
        plcNotaryInfo.setCaseNumber("");
        plcNotaryInfo.setOrderNo("");
        plcNotaryInfo.setBusinessScene("");
        plcNotaryInfo.setBusinessMode("");
        plcNotaryInfo.setApplyAt(new Date());
        plcNotaryInfo.setApplyBusId("");
        plcNotaryInfo.setExecuteAt(new Date());
        plcNotaryInfo.setExecuteBusId("");
        plcNotaryInfo.setStatus(NotaryStatusEnum.APPLY_NOT_COMPLETED.getCode());
        plcNotaryInfo.setApplyExpireAt(new Date());
        plcNotaryInfo.setExecuteExpireAt(new Date());
        plcNotaryInfo.setApplyReason("");
        plcNotaryInfo.setRemark("");
        plcNotaryInfo.setOperatorId(0L);
        plcNotaryInfo.setCreatedAt(new Date());
        plcNotaryInfo.setUpdatedAt(new Date());
        notaryTimelineService.insert(Arrays.<PlcNotaryInfo>asList(plcNotaryInfo), "status", "showPage");
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme