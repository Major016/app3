package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.repository.SystemParamRepository;
import com.querydsl.core.types.Predicate;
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
public class SystemParamServiceTest {
    @Mock
    SystemParamRepository systemParamRepository;
    @InjectMocks
    SystemParamService systemParamService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetSystemParamByCode() throws Exception {
        when(systemParamRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        String result = systemParamService.getSystemParamByCode("paramCode", "companyCode");
        Assert.assertEquals(null, result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme