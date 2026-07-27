package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.service.model.SyncBaseDataModel;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class DecisionEngineServiceTest {
    @Mock
    OutsourceSyncService outsourceSyncService;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    DecisionEnginePushRecordRepository enginePushRecordRepository;
    @Mock
    QueueRepository queueRepository;
    @Mock
    CaseTurnRecordRepository caseTurnRecordRepository;
    @Mock
    CaseApplyRecordService caseApplyRecordService;
    @Mock
    CaseTurnRecordService caseTurnRecordService;

    @InjectMocks
    DecisionEngineService decisionEngineService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testRepeatHandle() throws Exception {
        decisionEngineService.repeatHandle();
    }

    @Test
    public void testHandle() throws Exception {
        when(caseTurnRecordRepository.findAll(any(Predicate.class))).thenReturn(null);

        decisionEngineService.handle(new HashMap<String, Personal>() {{
            put("personalMap", new Personal());
        }});
    }

    @Test
    public void testCreateDataModel() throws Exception {
        SyncBaseDataModel result = decisionEngineService.createDataModel();
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme