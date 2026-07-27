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
public class OutSourceCaseInfoServiceTest {
    @Mock
    JdbcTemplate jdbcTemplate;
    @InjectMocks
    OutSourceCaseInfoService outSourceCaseInfoService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testUpdatedCaseInfo() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        outSourceCaseInfoService.updatedCaseInfo(Arrays.<CaseInfo>asList(new CaseInfo()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme