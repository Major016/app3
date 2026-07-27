package cn.fintecher.fplms.service.job;

import cn.caijiajia.aresplus.dto.req.workOrder.WorkOrderResultSendReq;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.PlcWorkOrder;
import cn.fintecher.fplms.entity.domain.PlcWorkOrderHandleRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.repository.PlcWorkOrderHandleRecordRepository;
import cn.fintecher.fplms.service.repository.PlcWorkOrderRepository;
import cn.fintecher.fplms.service.service.WorkOrderService;
import cn.fintecher.fplms.service.service.approval.Approval;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 同步用户北森信息job
 */
@Slf4j
@JobInfo
public class WorkOrderExpireJob extends JobExecutor {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PlcWorkOrderRepository plcWorkOrderRepository;
    @Autowired
    private Configs configs;

    @Autowired
    WorkOrderService workOrderService;
    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Autowired
    private PlcWorkOrderHandleRecordRepository plcWorkOrderHandleRecordRepository;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;


    @Override
    public JobResult execute(String externalData) {
        log.info("####处理过期客服工单job开始####");
        long start = System.currentTimeMillis();
        // 查询到期客服工单
        Map<String, Integer> workOrderExpireDay = configs.getNewAresWorkOrderExpireDay();
        Map<Integer, List<String>> workOrderExpireDayMap = new HashMap<>();
        //根据时间来分组
        workOrderExpireDay.forEach((workOrder, expireDay) -> {
            List<String> typeList = workOrderExpireDayMap.get(expireDay);
            if(CollectionUtils.isEmpty(typeList)){
                ArrayList<String> list = Lists.newArrayList(workOrder);
                workOrderExpireDayMap.put(expireDay,list);
            } else {
                typeList.add(workOrder);
            }
        });
        List<PlcWorkOrder> plcWorkOrderList = new ArrayList<>();
        List<PlcWorkOrderHandleRecord> workOrderHandleRecords = new ArrayList<>();
        //分好组之后，还是分组查询对应的过期工单
        workOrderExpireDayMap.forEach((expireDay, workOrderList) -> {
            plcWorkOrderList.addAll(plcWorkOrderRepository.findExpireOrdersByOrderType(expireDay, workOrderList));
        });
        plcWorkOrderList.forEach(plcWorkOrder -> {
            plcWorkOrder.setOrderStatus(WorkOrderStatus.EXPIRE.getCode());
            //需要审批的工单类型
            List<String> workOrderTaskType = configs.getAresWorkOrderApprovalType();
            String bpmNo = plcWorkOrder.getBpmNo();
            plcWorkOrderRepository.save(plcWorkOrder);
            //过期后，发送mq
            Date now = new Date();
            //新增操作记录
            PlcWorkOrderHandleRecord plcWorkOrderHandleRecord = PlcWorkOrderHandleRecord.builder()
                    .bpmNo(bpmNo)
                    .applyNo(null)
                    .operatorId(0L)
                    .createdBy(0L)
                    .updatedBy(0L)
                    .handleType(WorkOrderHandleType.AUTO_EXPIRE)
                    .handleResult("自动过期")
                    .contactResult("超时过期")
                    .contactMobile("")
                    .remark("工单在规定时间内未处理完成，自动过期！")
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            workOrderHandleRecords.add(plcWorkOrderHandleRecord);
            try {
                WorkOrderResultSendReq workOrderResultSendReq = new WorkOrderResultSendReq();
                workOrderResultSendReq.setBpmNo(bpmNo);
                aresPlusFeignClient.sendWorkOrderResultMq(workOrderResultSendReq);
            } catch (Exception e) {
                log.warn("发送工单过期结果mq失败，bpmNo:{}", bpmNo, e);
            }
            if(workOrderTaskType.contains(plcWorkOrder.getOrderType().getCode())){
                //过期后，创建质检单
                try {
                    workOrderService.qualityCreate(bpmNo);
                } catch (Exception e) {
                    log.warn("创建质检单失败，bpmNo:{}", bpmNo, e);
                }
            }
        });
        if(!CollectionUtils.isEmpty(workOrderHandleRecords)){
            plcWorkOrderHandleRecordRepository.saveAll(workOrderHandleRecords);
        }
        log.info("####处理过期客服工单job结束,耗时{}秒####", (System.currentTimeMillis() - start) / 1000);
        return this.success();
    }

    private JobResult success() {
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private JobResult error() {
        return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
    }

    /**
     * 审批过期处理
     *
     * @param caseApplyRecord 审批
     */
    private void executeOverdue(CaseApplyRecord caseApplyRecord) {
        String applyNo = caseApplyRecord.getApplyNo();
        ApplyCategory applyCategory = caseApplyRecord.getApplyCategory();
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        if (approval == null) {
            logger.info("approval is null,applyNo:{}", applyNo);
            return;
        }
        approval.overdue(applyNo);
    }

}
