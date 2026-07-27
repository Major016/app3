package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.producer.CaseStopProducer;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.approval.Approval;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.SpringContextUtils;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.BooleanBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@PrepareForTest({HttpUtil.class})
@RunWith(PowerMockRunner.class)
public class CaseStopServiceStaticTest {
    @Mock
    private PersonalContactRepository personalContactRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private ManualDayJobRepository manualDayJobRepository;

    @Mock
    private CollectionCoreFeignClient collectionCoreFeignClient;

    @Mock
    private CaseInfoService caseInfoService;

    @Mock
    private CasePauseActiveService casePauseActiveService;

    @Mock
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Mock
    private CaseTurnRecordService caseTurnRecordService;

    @Mock
    private CaseTurnRecordRepository caseTurnRecordRepository;

    @Mock
    private StopCollectionRepository stopCollectionRepository;

    @Mock
    private StopCollectionRecordRepository stopCollectionRecordRepository;

    @Mock
    private CaseApplyRecordRepository caseApplyRecordRepository;

    @Mock
    private CollectionFeignClient collectionFeignClient;

    @Mock
    private CaseStopProducer caseStopProducer;


    @InjectMocks
    private  CaseStopService caseStopService;


    @Test
    public void testpredictCallStop(){
        String caseNumber="123";
        Long contId=1l;
        String phoneCode="123";
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setRuleCode("123");
        caseInfo.setCaseNumber("123");
        caseInfo.setUid("123");
        when(caseInfoRepository.findByCaseNumber(caseNumber)).thenReturn(caseInfo);
        when(collectionCoreFeignClient.getStopType(caseInfo.getRuleCode(), phoneCode)).thenReturn("STOP_BY_PHONE");


        Iterable<CaseInfo> all = Arrays.asList(caseInfo);

        when(caseInfoRepository.findAll(any(BooleanBuilder.class))).thenReturn(all);


        PowerMockito.mockStatic(HttpUtil.class);
        Map<String,Object> map = new HashMap<>();
        map.put("success","false");
        map.put("code","123");
        map.put("msg","msg");
        String msg = JSON.toJSONString(map);
        PowerMockito.when(HttpUtil.doPostJson(any(), anyString())).thenReturn(msg);

        System.out.println("testpredictCallStop");
        caseStopService.predictCallStop(caseNumber,contId,phoneCode);
    }

}
