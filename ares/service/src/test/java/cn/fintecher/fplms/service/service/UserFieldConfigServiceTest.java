package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.UserFieldConfig;
import cn.fintecher.fplms.service.repository.UserFieldConfigRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class UserFieldConfigServiceTest {
    @Mock
    UserFieldConfigRepository userFieldConfigRepository;
    @InjectMocks
    UserFieldConfigService userFieldConfigService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetFieldConfigs() throws Exception {
        when(userFieldConfigRepository.findByPage(anyString())).thenReturn(Arrays.<UserFieldConfig>asList(new UserFieldConfig()));

        List<UserFieldConfig> result = userFieldConfigService.getFieldConfigs("page");
        Assert.assertEquals(Arrays.<UserFieldConfig>asList(new UserFieldConfig()), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme