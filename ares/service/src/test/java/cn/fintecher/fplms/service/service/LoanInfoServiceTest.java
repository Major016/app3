package cn.fintecher.fplms.service.service;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class LoanInfoServiceTest {
    @Mock
    ConstantConfigService constantConfigService;
    @InjectMocks
    LoanInfoService loanInfoService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testIsHighLight() throws Exception {
        when(constantConfigService.childrenParamValue(anyString())).thenReturn(Arrays.<String>asList("childrenParamValueResponse"));

        boolean result = loanInfoService.isHighLight("ordChl");
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme