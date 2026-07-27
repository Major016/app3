package cn.fintecher.fplms.service.service;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class ManagentMentStartupRunnerTest {
    @Mock
    RoleService roleService;
    @Mock
    ResourceService resourceService;
    @InjectMocks
    ManagentMentStartupRunner managentMentStartupRunner;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testRun() throws Exception {
        managentMentStartupRunner.run("strings");
        verify(roleService).refreshRoleResourceCache();
        verify(resourceService).refreshIsAuthenticationAllByResourceCache();
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme