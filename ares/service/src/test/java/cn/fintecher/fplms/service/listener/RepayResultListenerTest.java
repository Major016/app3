package cn.fintecher.fplms.service.listener;


import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.dto.RepayEnhanceDetailDTO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.repository.RepayResultRecordRepository;
import cn.fintecher.fplms.service.service.CaseRecommendService;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.NotaryInfoService;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.amqp.core.Message;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class RepayResultListenerTest {
    @Mock
    private RepayResultRecordRepository repayResultRecordRepository;
    @Mock
    private MsgNoticeRepository msgNoticeRepository;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    private MsgNoticeService msgNoticeService;
    @Mock
    private CaseRecommendService caseRecommendService;
    @Mock
    private NotaryInfoService notaryInfoService;
    @Mock
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Mock
    private ValueOperations<String, Object> mockValueOps;
    @Mock
    private DistributedLock distributedLock;

    @InjectMocks
    private RepayResultListener repayResultListener;


    @Test
    public void testonMessage(){

        Map<String,Object> body = new HashMap<>();
        List<Map<String,Object>> list = new ArrayList<>();
        Map<String,Object> detail = new HashMap<>();
        list.add(detail);

        detail = new HashMap<>();
        detail.put("customerNo","2222");
        list.add(detail);

        detail = new HashMap<>();
        detail.put("customerNo","2222");
        detail.put("repayAmount","2");
        detail.put("recordEndedAt", DateUtil.current());

        list.add(detail);

        RepayEnhanceDetailDTO repayEnhanceDetailDTO = new RepayEnhanceDetailDTO();
        repayEnhanceDetailDTO.setOrderNo("111");
        repayEnhanceDetailDTO.setOrderStatus("PAY_OFF");

        body.put("repayDetailList",list);


        body.put("repayEnhanceDetailList", Collections.singleton(repayEnhanceDetailDTO));

        String bizSerial = "123";
        body.put("bizSerial", bizSerial);
        String str = JSON.toJSONString(body);

        Message message = new Message(str.getBytes(StandardCharsets.UTF_8),null);

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("1111");
        when(caseInfoRepository.findByCaseNumber("2222")).thenReturn(caseInfo);

        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(0L);
        caseInfoRecord.setAssistCollectorId(0L);
        when(caseInfoRecordRepository.queryByCaseNumber("1111")).thenReturn(caseInfoRecord);

        when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);
        // mock lock
        when(distributedLock.tryLock(DistributedLockConstant.REPAY_RESULT_LOCK + bizSerial)).thenReturn(true);

        repayResultListener.onMessage(message);
    }
}
