package cn.caijiajia.aresjob.job;

import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.QueryWorkOrderDetailReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.feignclient.CustomerAccountAdjustFeignClient;
import cn.caijiajia.aresjob.ares.domain.PlcReductionApply;
import cn.caijiajia.aresjob.ares.domain.PlcReductionApplyExample;
import cn.caijiajia.aresjob.ares.mapper.PlcReductionApplyMapper;
import cn.caijiajia.aresjob.model.ReductionResultDTO;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.enums.ReductionStatusEnum;
import cn.caijiajia.aresplus.dto.req.reduction.OverdueReq;
import cn.caijiajia.aresplus.feignclient.ReductionFeignClient;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 减免结果补偿
 */
@JobInfo
@Slf4j
public class ReductionResultJob extends JobExecutor {
    @Resource
    private CustomerAccountAdjustFeignClient customerAccountAdjustFeignClient;
    @Resource
    private PlcReductionApplyMapper plcReductionApplyMapper;
    @Resource
    private ReductionFeignClient reductionFeignClient;

    @Override
    public JobResult execute(String externalData) {
        ReductionResultDTO reductionResultDTO = JSONObject.parseObject(externalData, ReductionResultDTO.class);
        switch (reductionResultDTO.getType()) {
            // 补偿
            case "1":
            case "2":
                return this.compensate(reductionResultDTO);
            // 过期
            case "3":
                return this.overdue(reductionResultDTO);
            default:
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "不支持的Type");
        }
    }

    /**
     * 过期
     *
     * @param reductionResultDTO reductionResultDTO
     * @return JobResult
     */
    private JobResult overdue(ReductionResultDTO reductionResultDTO) {
        List<Long> idList = plcReductionApplyMapper.selectIdByStatus(reductionResultDTO.getStatusList());
        if (CollectionUtils.isEmpty(idList)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        PlcReductionApplyExample reductionApplyExample = new PlcReductionApplyExample();
        reductionApplyExample.createCriteria()
                .andIdIn(idList)
                .andStatusIn(reductionResultDTO.getStatusList());
        PlcReductionApply plcReductionApply = new PlcReductionApply();
        plcReductionApply.setStatus(ReductionStatusEnum.FAIL.getCode());
        plcReductionApply.setFailReason(Constants.OVERDUE);
        int row = plcReductionApplyMapper.updateByExampleSelective(plcReductionApply, reductionApplyExample);
        if (row != idList.size()) {
            log.error("status change,update suc row:{},all size:{}", row, idList.size());
        }
        OverdueReq req = new OverdueReq();
        req.setIdList(idList);
        reductionFeignClient.afterOverdueReduction(req);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 补偿
     *
     * @param reductionResultDTO reductionResultDTO
     * @return JobResult
     */
    private JobResult compensate(ReductionResultDTO reductionResultDTO) {
        PlcReductionApplyExample reductionApplyExample = new PlcReductionApplyExample();
        //减免结果补偿补偿T-1
        if (StringUtils.equals(reductionResultDTO.getType(), "1")) {
            reductionApplyExample.createCriteria().andStatusIn(reductionResultDTO.getStatusList())
                    .andCreatedAtGreaterThan(DateUtil.addDays(new Date(), reductionResultDTO.getTime()));
        } else {
            //减免发起异常 2小时内
            reductionApplyExample.createCriteria().andStatusIn(reductionResultDTO.getStatusList())
                    .andCreatedAtGreaterThan(DateUtil.addHours(new Date(), reductionResultDTO.getTime()));
        }
        reductionApplyExample.setOrderByClause("id");
        List<PlcReductionApply> plcReductionApplies = plcReductionApplyMapper.selectByExample(reductionApplyExample);
        if (CollectionUtils.isEmpty(plcReductionApplies)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        for (PlcReductionApply plcReductionApply : plcReductionApplies) {
            try {
                String applyNo = plcReductionApply.getApplyNo();
                QueryWorkOrderDetailReq queryWorkOrderDetailReq = new QueryWorkOrderDetailReq();
                queryWorkOrderDetailReq.setBizSerial(applyNo);
                QueryWorkOrderDetailResp queryWorkOrderDetailResp = customerAccountAdjustFeignClient.queryWorkOrderDetail(queryWorkOrderDetailReq);
                if (Objects.nonNull(queryWorkOrderDetailResp)) {
                    String bpmNo = queryWorkOrderDetailResp.getBpmNo();
                    String workOrderNo = queryWorkOrderDetailResp.getWorkOrderNo();
                    PlcReductionApply update = new PlcReductionApply();
                    update.setId(plcReductionApply.getId());
                    update.setAccountBpmNo(bpmNo);
                    update.setWorkOrderNo(workOrderNo);
                    plcReductionApplyMapper.updateByPrimaryKeySelective(update);
                    String status = queryWorkOrderDetailResp.getStatus();
                    reductionFeignClient.syncReductionStatus(applyNo, status);
                } else {
                    log.error("减免申请结果补偿为空，appluNo:{}", plcReductionApply.getApplyNo());
                }
            } catch (Exception e) {
                log.warn("减免申请结果补偿异常，appluNo:{}", plcReductionApply.getApplyNo(), e);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
