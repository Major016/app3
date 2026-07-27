package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class OutSourceCasInfoRecordServiceTest {

    @Mock
    JdbcTemplate jdbcTemplate;
    @InjectMocks
    OutSourceCasInfoRecordService outSourceCasInfoRecordService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveOutCaseInfoRecord() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        outSourceCasInfoRecordService.saveOutCaseInfoRecord(Arrays.<CaseInfoRecord>asList(new CaseInfoRecord()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme