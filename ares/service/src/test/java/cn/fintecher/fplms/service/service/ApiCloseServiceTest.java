package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.when;

public class ApiCloseServiceTest {
    @Mock
    SwitchConfigs switchConfigs;
    @InjectMocks
    ApiCloseService apiCloseService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = CjjClientException.class)
    public void testCheckCloseSwitch() throws Exception {
        when(switchConfigs.getAresApiCloseSwitch()).thenReturn(Integer.valueOf(0));

        apiCloseService.checkCloseSwitch();
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme