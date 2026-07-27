package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.config.Configs;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class CommonServiceTest {

    @Mock
    private Configs mockConfig;

    @InjectMocks
    private CommonService commonServiceUnderTest;

    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void testGetConfig() {

        commonServiceUnderTest.getConfig("fieldName");
    }

    @Test
    public void testAssembleGetMethodName() {
       commonServiceUnderTest.assembleGetMethodName("fieldName");
    }
}
