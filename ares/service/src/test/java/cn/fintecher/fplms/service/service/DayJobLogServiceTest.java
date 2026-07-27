package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.repository.DayJobLogRepository;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * @author
 */
public class DayJobLogServiceTest {
    @Mock
    DayJobLogRepository dayJobLogRepository;
    @InjectMocks
    DayJobLogService dayJobLogService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testSaveAllotCaseJobLog() throws Exception {

        dayJobLogService.saveAllotCaseJobLog("batchNo", new GregorianCalendar(2024, Calendar.JUNE, 26, 20, 24).getTime(), "formatLog");
    }

    @Test
    public void testSaveJobLog() throws Exception {

        DayJobLog result = dayJobLogService.saveJobLog(new DayJobLog());
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme