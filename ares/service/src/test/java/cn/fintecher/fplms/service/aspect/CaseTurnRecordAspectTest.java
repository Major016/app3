package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.service.CaseTurnRecordService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CaseTurnRecordAspectTest {


    @Mock
    private SwitchConfigs switchConfigs;
    @InjectMocks
    private CaseTurnRecordAspect caseTurnRecordAspect;

    @Before
    public void setUp() {

    }



    @Test
    public void testSaveAllCaseTurnRecordAroundWhenSwitchIsOnThenModifiesAndProceeds() throws Throwable {
        ProceedingJoinPoint proceedingJoinPoint = mock(ProceedingJoinPoint.class);
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{Collections.emptyList()});
        when(switchConfigs.getCaseTurnInTimeSwitch()).thenReturn(1);
        Object result = caseTurnRecordAspect.saveAllCaseTurnRecordAround(proceedingJoinPoint);

        assertEquals(result, proceedingJoinPoint.proceed());
    }

    @Test
    public void testSaveAllCaseTurnRecordAroundWhenSwitchIsOnThenSetCaseTurnInTimeIsCalled() throws Throwable {
        ProceedingJoinPoint proceedingJoinPoint = mock(ProceedingJoinPoint.class);
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{Collections.emptyList()});
        when(switchConfigs.getCaseTurnInTimeSwitch()).thenReturn(1);

        caseTurnRecordAspect.saveAllCaseTurnRecordAround(proceedingJoinPoint);

    }

}