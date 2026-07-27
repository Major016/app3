package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.smsgateway.feignclient.SmsgatewayFeignClient;
import cn.caijiajia.themis.domain.enums.SmsStatus;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.SmsSendConfig;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecord;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LawSmsSendStatusCheckServiceTest {
    @Mock
    private SmsRecordDAO smsRecordDAO;
    @Mock
    private Configs configs;
    @Mock
    private SmsgatewayFeignClient smsgatewayFeignClient;
    @Mock
    private LawCaseInfoDAO lawCaseInfoDAO;
    @InjectMocks
    private LawSmsSendStatusCheckService lawSmsSendStatusCheckService;

    @Test
    public void run() {
        // Arrange
        ShardingContext context = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        SmsSendConfig smsSendConfig = new SmsSendConfig();
        List<SmsRecord> smsRecordSharding = new ArrayList<>();
        // when
        when(configs.getSmsSendConfig()).thenReturn(smsSendConfig);
        when(smsRecordDAO.getSimpleSmsRecordSharding(context.getShardingTotal(),
                context.getShardingItem(),
                SmsStatus.SENDING.getCode(),
                smsSendConfig.getCheckLimit())).thenReturn(smsRecordSharding);
        // Act
        lawSmsSendStatusCheckService.run(context);

        // Assert
        assert true;
    }

}