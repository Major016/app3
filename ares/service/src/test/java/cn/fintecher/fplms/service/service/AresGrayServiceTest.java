package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.service.config.Configs;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AresGrayServiceTest {

    @Mock
    private Configs mockConfigs;

    @InjectMocks
    private AresGrayService aresGrayServiceUnderTest;

    @Test
    public void testIsInoundSearchGrayUser() {
        // Setup
        when(mockConfigs.getInboundSearchConfig()).thenReturn("YES");

        // Run the test
        final boolean result = aresGrayServiceUnderTest.isInoundSearchGrayUser(0L);

        // Verify the results
        assertTrue(result);
    }

    @Test
    public void testIsPersonalGrayUser() {
        // Setup
        when(mockConfigs.getTelGrayConfig()).thenReturn("YES");

        // Run the test
        final boolean result = aresGrayServiceUnderTest.isPersonalGrayUser(1L);

        // Verify the results
        assertTrue(result);
    }

}
