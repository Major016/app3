package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.fintecher.fplms.entity.domain.PlcRedAlert;
import cn.fintecher.fplms.service.model.PlcRedModel;
import cn.fintecher.fplms.service.repository.PlcRedAlertRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
public class RedExcelVerifyHandlerTest {
    @Mock
    PlcRedAlertRepository redAlertRepository;

    @InjectMocks
    RedExcelVerifyHandler redExcelVerifyHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testVerifyHandler() throws Exception {
        when(redAlertRepository.findByContValueAndUnitNameAndDeleteStatus(anyString(), anyString(), anyString())).thenReturn(new PlcRedAlert());

        ExcelVerifyHandlerResult result = redExcelVerifyHandler.verifyHandler(new PlcRedModel());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme