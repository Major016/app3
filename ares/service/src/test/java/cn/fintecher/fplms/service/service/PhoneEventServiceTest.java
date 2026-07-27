package cn.fintecher.fplms.service.service;

import cn.caijiajia.riskfeaturecube.feignclient.RiskFeaturecubeFeignClient;
import cn.fintecher.fplms.common.model.response.QuerySocialRelationResp;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.request.PhoneEventReq;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class PhoneEventServiceTest {
    @Mock
    RiskFeaturecubeFeignClient riskFeaturecubeFeignClient;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    InfoconverterFeignClient infoconverterFeignClient;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    StringRedisTemplate stringRedisTemplate;
    @Mock
    CollectionFeignClient collectionFeignClient;
    @InjectMocks
    PhoneEventService phoneEventService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSave() throws Exception {
        when(caseInfoRepository.findUidByCaseNumber(anyString())).thenReturn("findUidByCaseNumberResponse");
        when(infoconverterFeignClient.getRealMobile(anyString())).thenReturn("getRealMobileResponse");
        when(personalContactRepository.findByCaseNumberAndContValue(anyString(), anyString())).thenReturn(Arrays.<PersonalContact>asList(new PersonalContact()));
        ValueOperations<String, String> valueOperations = Mockito.mock(ValueOperations.class);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(stringRedisTemplate.opsForValue().setIfAbsent(ArgumentMatchers.anyString(), ArgumentMatchers.anyString(), ArgumentMatchers.anyLong(), ArgumentMatchers.any())).thenReturn(true);
        when(collectionFeignClient.querySocialRelation(anyString(), anyString())).thenReturn(new QuerySocialRelationResp(Long.valueOf(1), true, "relationship", "name", "phoneType"));

        phoneEventService.save(new PhoneEventReq("caseNumber", "uid", "socialRelation", "phone", "eventType", "bizSerial"));
    }

    @Test
    public void testSaveUsesLostContactRedisMappingBeforeVirtualCodeConversion() {
        ValueOperations<String, String> valueOperations = Mockito.mock(ValueOperations.class);
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(ArgumentMatchers.anyString(), ArgumentMatchers.anyString(), ArgumentMatchers.anyLong(), ArgumentMatchers.any())).thenReturn(true);
        when(valueOperations.get("ares:slfz:virtual:code:mapping:8100-99549871545")).thenReturn("test_id");
        when(collectionFeignClient.querySocialRelation("caseNumber", "test_id"))
                .thenReturn(new QuerySocialRelationResp(1L, true, "relationship", "name", "phoneType"));

        phoneEventService.save(new PhoneEventReq("caseNumber", "uid", "socialRelation", "8100-99549871545", "EVENT_DIALING", "bizSerial"));

        verify(collectionFeignClient).querySocialRelation("caseNumber", "test_id");
        verify(infoconverterFeignClient, never()).getRealMobile(anyString());
        verify(riskFeaturecubeFeignClient).batchSaveDcpTradeInfo(any());
    }
}
