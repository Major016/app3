package cn.fintecher.fplms.service.job.caseinit;

import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CasePtpCheckRecord;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCasePtpCheckRecordRepository;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.DayJobLogService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class EverDayResourceClearTest {

    @InjectMocks
    private EverDayResourceClear everDayResourceClear;

    @Test
    public void testbpStatusCheck(){

        everDayResourceClear.initTodayMoney();
    }
}
