package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class MessageSendRecordServiceTest {
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @InjectMocks
    MessageSendRecordService messageSendRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = CjjClientException.class)
    public void testGetCaseInfo() throws Exception {
        when(caseInfoRepository.findById(any())).thenReturn(Optional.empty());
        when(caseInfoRecordRepository.findById(any())).thenReturn(Optional.empty());

        CaseInfo result = messageSendRecordService.getCaseInfo(Long.valueOf(1));
        Assert.assertEquals(new CaseInfo(), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme