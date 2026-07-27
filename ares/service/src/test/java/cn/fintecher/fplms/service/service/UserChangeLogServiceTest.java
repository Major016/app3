package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.managentment.UserField;
import cn.fintecher.fplms.service.repository.UserChangeLogRepository;
import cn.fintecher.fplms.service.repository.UserFieldRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class UserChangeLogServiceTest {
    @Mock
    UserChangeLogRepository userChangeLogRepository;
    @Mock
    UserFieldRepository userFieldRepository;
    @InjectMocks
    UserChangeLogService userChangeLogService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveChangeLog() throws Exception {
        when(userFieldRepository.findByUserId(anyLong())).thenReturn(Arrays.<UserField>asList(new UserField()));

        userChangeLogService.saveChangeLog(new User(), Long.valueOf(1), new GregorianCalendar(2024, Calendar.JUNE, 27, 10, 55).getTime());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme