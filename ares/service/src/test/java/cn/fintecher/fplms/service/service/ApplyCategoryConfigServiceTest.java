package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.domain.ApplyCategoryConfig;
import cn.fintecher.fplms.entity.domain.QApplyCategoryConfig;
import cn.fintecher.fplms.service.repository.ApplyCategoryConfigRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ApplyCategoryConfigServiceTest {

    @Mock
    private ApplyCategoryConfigRepository mockApplyCategoryConfigRepository;

    @InjectMocks
    private ApplyCategoryConfigService applyCategoryConfigServiceUnderTest;

    @Test
    public void testCreateApplyCategoryConfig() {

        // Setup
        when(mockApplyCategoryConfigRepository.exists(QApplyCategoryConfig.applyCategoryConfig.companyCode.eq("companyCode"))).thenReturn(false);

        // Run the test
        applyCategoryConfigServiceUnderTest.createApplyCategoryConfig("companyCode");


    }

    @Test
    public void testCreateApplyCategoryConfigTrue() {

        // Setup
        when(mockApplyCategoryConfigRepository.exists(QApplyCategoryConfig.applyCategoryConfig.companyCode.eq("companyCode"))).thenReturn(true);

        // Run the test
        applyCategoryConfigServiceUnderTest.createApplyCategoryConfig("companyCode");


    }
}
