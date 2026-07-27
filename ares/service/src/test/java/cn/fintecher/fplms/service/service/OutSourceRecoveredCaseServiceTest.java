package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.CaseInfo;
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
public class OutSourceRecoveredCaseServiceTest {
    @Mock
    JdbcTemplate jdbcTemplate;
    @InjectMocks
    OutSourceRecoveredCaseService outSourceRecoveredCaseService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testRecoveredCase() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        outSourceRecoveredCaseService.recoveredCase(Arrays.<CaseInfo>asList(new CaseInfo()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme