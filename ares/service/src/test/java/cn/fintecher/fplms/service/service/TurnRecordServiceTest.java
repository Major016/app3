package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.TurnRecord;
import cn.fintecher.fplms.service.model.request.AllTurnRecordRequest;
import cn.fintecher.fplms.service.model.request.TurnRecordRequest;
import cn.fintecher.fplms.service.model.response.AllTurnRecordResponse;
import cn.fintecher.fplms.service.model.response.TurnRecordResponse;
import cn.fintecher.fplms.service.repository.TurnRecordRepository;
import com.querydsl.core.BooleanBuilder;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class TurnRecordServiceTest {
    @Mock
    TurnRecordRepository turnRecordRepository;
    @Mock
    ModelMapper modelMapper;
    @InjectMocks
    TurnRecordService turnRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveTurnRecord() throws Exception {
//        when(turnRecordRepository.save(any(S.class))).thenReturn(new S());

        TurnRecord result = turnRecordService.saveTurnRecord(new TurnRecord());
        Assert.assertEquals(new TurnRecord(), result);
    }

    @Test
    public void testSaveTurnRecordList() throws Exception {
//        when(turnRecordRepository.saveAll(any(Iterable<S>.class))).thenReturn(Arrays.<S>asList(new S()));

        List<TurnRecord> result = turnRecordService.saveTurnRecordList(Arrays.<TurnRecord>asList(new TurnRecord()));
    }

    @Test
    public void testMakeTurnRecord() throws Exception {
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(new CaseInfo());
        TurnRecord result = turnRecordService.makeTurnRecord(caseInfoRecord, CaseType.WAIT_DISTRIBUTE,
                TriggerAction.AUTOMATIC_DISTRIBUTE, "operationInstruction");
    }

    @Test
    public void testMakeTurnRecordList() throws Exception {
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCaseInfo(new CaseInfo());
        List<TurnRecord> result = turnRecordService.makeTurnRecordList(Arrays.<CaseInfoRecord>asList(caseInfoRecord), CaseType.WAIT_DISTRIBUTE, TriggerAction.API, "operationInstruction");
    }

    @Test
    public void testQueryTurnRecordDetailPage() throws Exception {
        Page<TurnRecord> search = new PageImpl<>(Arrays.asList(new TurnRecord()));
        when(turnRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(search);
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new ArrayList<>());

        Pageable pageable = Pageable.unpaged();
        TurnRecordRequest turnRecordRequest = new TurnRecordRequest();
        turnRecordRequest.setCaseNumber("");
        turnRecordRequest.setCaseTurnTimeStart(new Date());
        turnRecordRequest.setCaseTurnTimeEnd(new Date());
        turnRecordRequest.setOverduePeriod("");
        turnRecordRequest.setCaseType(CaseType.WAIT_DISTRIBUTE);
        turnRecordRequest.setTriggerAction(TriggerAction.API);
        turnRecordRequest.setName("");
        turnRecordRequest.setOperatorRealName("");

        Page<TurnRecordResponse> result = turnRecordService.queryTurnRecordDetailPage(pageable, turnRecordRequest);
    }

    @Test
    public void testFindAllTurnRecord() throws Exception {
        Page<TurnRecord> search = new PageImpl<>(Arrays.asList(new TurnRecord()));
        when(turnRecordRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(search);
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new ArrayList<>());

        Pageable pageable = Pageable.unpaged();
        AllTurnRecordRequest allTurnRecordRequest = new AllTurnRecordRequest();
        allTurnRecordRequest.setCaseNumber("");
        allTurnRecordRequest.setBatchNumber("");
        allTurnRecordRequest.setPrincipalId(0L);
        allTurnRecordRequest.setPersonalName("");
        allTurnRecordRequest.setIdCard("");
        allTurnRecordRequest.setMobileNo("");
        allTurnRecordRequest.setPartnerName("");
        allTurnRecordRequest.setBankName("");
        allTurnRecordRequest.setCaseType(CaseType.WAIT_DISTRIBUTE);
        allTurnRecordRequest.setTriggerAction(TriggerAction.API);
        allTurnRecordRequest.setCaseTurnTimeStart(new Date());
        allTurnRecordRequest.setCaseTurnTimeEnd(new Date());
        allTurnRecordRequest.setOverduePeriod("");
        allTurnRecordRequest.setName("");
        allTurnRecordRequest.setOperatorRealName("");
        allTurnRecordRequest.setLoanDateStart(new Date());
        allTurnRecordRequest.setLoanDateEnd(new Date());

        Page<AllTurnRecordResponse> result = turnRecordService.findAllTurnRecord(pageable, allTurnRecordRequest);
    }
}