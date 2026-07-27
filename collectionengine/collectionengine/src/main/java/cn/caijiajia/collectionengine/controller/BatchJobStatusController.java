package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.common.constant.JobStatusEnum;
import cn.caijiajia.collectionengine.domain.collectionengine.BatchJobStatus;
import cn.caijiajia.collectionengine.req.BatchJobStatusAddReq;
import cn.caijiajia.collectionengine.resp.BatchJobStatusResp;
import cn.caijiajia.collectionengine.service.BatchJobStatusService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@RestController
public class BatchJobStatusController {

    @Autowired
    private BatchJobStatusService batchJobStatusService;


    /**
     * 获取跑批job状态
     *
     * @param currentDate
     * @param jobType
     * @return
     */
    @GetMapping("/batch/job")
    public BatchJobStatusResp getBatchJobStatus(@RequestParam(value = "currentDate") String currentDate, @RequestParam(value = "jobType") String jobType) {
        BatchJobStatus batchJobStatus = batchJobStatusService.select(currentDate, jobType);
        BatchJobStatusResp resp = BatchJobStatusResp.builder().build();
        if (batchJobStatus != null) {
            resp.setBatchNo(batchJobStatus.getBatchNo());
            resp.setStatus(batchJobStatus.getStatus());
        }
        return resp;
    }


    /**
     * 保存job
     */
    @PostMapping("/batch/job")
    public void saveBatchJobStatus(@RequestBody BatchJobStatusAddReq batchJobStatusAddReq) {
        String batchNo = batchJobStatusAddReq.getBatchNo();
        String jobType = batchJobStatusAddReq.getJobType();
        JobStatusEnum status = JobStatusEnum.valueOf(batchJobStatusAddReq.getTargetStatus());
        batchJobStatusService.insertBatchJobStatus(batchNo, jobType, status);
    }


    /**
     * 更新job状态
     *
     * @param batchJobStatusAddReq
     */
    @PutMapping("/batch/job")
    public void updateBatchJobStatus(@RequestBody BatchJobStatusAddReq batchJobStatusAddReq) {
        String batchNo = batchJobStatusAddReq.getBatchNo();
        String jobType = batchJobStatusAddReq.getJobType();
        JobStatusEnum status = JobStatusEnum.valueOf(batchJobStatusAddReq.getTargetStatus());
        if (StringUtils.isBlank(batchJobStatusAddReq.getSourceStatus())) {
            batchJobStatusService.updateBatchJobStatus(batchNo, jobType, status);
        } else {
            batchJobStatusService.updateBatchJobStatus(batchJobStatusAddReq.getCurrentDate(), jobType, batchJobStatusAddReq.getSourceStatus(), batchJobStatusAddReq.getTargetStatus());
        }
    }
}
