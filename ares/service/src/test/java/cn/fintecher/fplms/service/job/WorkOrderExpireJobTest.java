package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.DispatchForm;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.JobResultReporter;
import cn.caijiajia.schedulerplus.client.JobZkClient;
import cn.fintecher.fplms.common.enums.WorkOrderAuditStatus;
import cn.fintecher.fplms.common.enums.WorkOrderStopType;
import cn.fintecher.fplms.common.enums.WorkOrderType;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.PlcWorkOrder;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.repository.PlcWorkOrderRepository;
import cn.fintecher.fplms.service.service.WorkOrderService;
import cn.fintecher.fplms.service.service.approval.impl.WorkOrderApprovalStrategy;
import com.google.common.collect.Lists;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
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
public class WorkOrderExpireJobTest {

    @Mock
    PlcWorkOrderRepository plcWorkOrderRepository;
    @Mock
    Configs configs;
    @Mock
    WorkOrderService workOrderService;
    @Mock
    CaseApplyRecordRepository caseApplyRecordRepository;
    @Mock
    JobZkClient jobZkClient;
    @Mock
    JobResultReporter jobResultReporter;
    @Mock
    WorkOrderApprovalStrategy workOrderApprovalStrategy;
    @InjectMocks
    WorkOrderExpireJob workOrderExpireJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute() throws Exception {
        when(plcWorkOrderRepository.findExpireOrders(anyInt())).thenReturn(Arrays.<PlcWorkOrder>asList(new PlcWorkOrder(Long.valueOf(1), "bpmNo", "uid", "name", "custNo", "mobile", "taskType", WorkOrderType.COLLECTION_TRANSFER, new GregorianCalendar(2024, Calendar.DECEMBER, 27, 16, 49).getTime(), "contactMobile", "contactRelation", Integer.valueOf(0), "stopMobile", "stopReason", Integer.valueOf(0), "stopDays", WorkOrderStopType.PHONE, Integer.valueOf(0), WorkOrderAuditStatus.PENDING, Long.valueOf(1), "groupType", Long.valueOf(1), "problemDescription", "label", new GregorianCalendar(2024, Calendar.DECEMBER, 27, 16, 49).getTime(), new GregorianCalendar(2024, Calendar.DECEMBER, 27, 16, 49).getTime(), "createdBy", Long.valueOf(1), "stopMobile2", "stopMobile3", "stopMobile4", "stopMobile5", "source", new GregorianCalendar(2024, Calendar.DECEMBER, 27, 16, 49).getTime(), "staffId", "sessionType", "callId")));
        when(plcWorkOrderRepository.findAll(any(Predicate.class))).thenReturn(null);
        when(configs.getAresWorkOrderExpireDay()).thenReturn(Integer.valueOf(0));
        Iterable<CaseApplyRecord> caseApplyRecordIterable = Lists.newArrayList(new CaseApplyRecord());
        when(caseApplyRecordRepository.findAll(any(BooleanExpression.class))).thenReturn(caseApplyRecordIterable);

        workOrderExpireJob.execute("externalData");
    }

    @Test
    public void testExecute2() throws Exception {
        JobResult result = workOrderExpireJob.execute("jobScheduleId", "externalData");
    }

    @Test
    public void testExecuteJob() throws Exception {
        workOrderExpireJob.executeJob(new DispatchForm());
    }

}