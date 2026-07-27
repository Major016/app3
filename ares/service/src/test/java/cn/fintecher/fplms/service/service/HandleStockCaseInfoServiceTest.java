package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.domain.HandleStockCaseInfo;
import cn.fintecher.fplms.service.repository.HandleStockCaseInfoRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class HandleStockCaseInfoServiceTest {

    @Mock
    JPAQueryFactory jpaQueryFactory;
    @Mock
    HandleStockCaseInfoRepository handleStockCaseInfoRepository;
    @Mock
    JdbcTemplate jdbcTemplate;
    @InjectMocks
    HandleStockCaseInfoService handleStockCaseInfoService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testTruncateHandleStockInfo() throws Exception {
        handleStockCaseInfoService.truncateHandleStockInfo();
        verify(handleStockCaseInfoRepository).trunCateHandleStockInfo();
    }

    @Test(expected = Exception.class)
    public void testBackUpStockInfo() throws Exception {
        List<HandleStockCaseInfo> result = handleStockCaseInfoService.backUpStockInfo();
        Assert.assertEquals(Arrays.<HandleStockCaseInfo>asList(new HandleStockCaseInfo()), result);
    }

    @Test(expected = Exception.class)
    public void testInsertHandleStockInfo() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        handleStockCaseInfoService.insertHandleStockInfo();
    }

    @Test
    public void testSaveStockInfoBackUp() throws Exception {
        when(jdbcTemplate.batchUpdate(anyString(), any(BatchPreparedStatementSetter.class))).thenReturn(new int[]{0});

        handleStockCaseInfoService.saveStockInfoBackUp(Arrays.<HandleStockCaseInfo>asList(new HandleStockCaseInfo()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme