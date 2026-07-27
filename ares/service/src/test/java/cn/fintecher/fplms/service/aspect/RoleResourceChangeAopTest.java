package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.service.service.RoleService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author
 */
public class RoleResourceChangeAopTest {
    @Mock
    RoleService roleService;
    @InjectMocks
    RoleResourceChangeAop roleResourceChangeAop;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveRoleResource() throws Exception {
        roleResourceChangeAop.saveRoleResource();
    }

    @Test
    public void testDoAfter() throws Exception {
        roleResourceChangeAop.doAfter("ret");
    }
}