package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.model.response.TryRunAllotDataSource;
import cn.fintecher.fplms.service.repository.AllotDataSourceRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Arrays;
import java.util.List;

/**
 * @author
 */
public class AllotDataSourceServiceTest {
    @Mock
    AllotDataSourceRepository allotDataSourceRepository;
    @Mock
    JPAQueryFactory jpaQueryFactory;
    @Mock
    JdbcTemplate jdbcTemplate;
    @InjectMocks
    AllotDataSourceService allotDataSourceService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = NullPointerException.class)
    public void testTryRunAllotDataSources() throws Exception {
        List<TryRunAllotDataSource> result = allotDataSourceService.tryRunAllotDataSources("batchNo", Arrays.<String>asList("ruleCodes"));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme