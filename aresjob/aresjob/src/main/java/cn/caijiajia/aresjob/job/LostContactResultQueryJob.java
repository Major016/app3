package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.domain.PlcLostContactBatch;
import cn.caijiajia.aresjob.ares.domain.PlcLostContactDetail;
import cn.caijiajia.aresjob.ares.domain.PlcLostContactVirtualId;
import cn.caijiajia.aresjob.ares.mapper.PlcLostContactBatchMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcLostContactDetailMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcLostContactVirtualIdMapper;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.collectionchannel.dto.req.repair.RepairResultQueryReq;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultDataItem;
import cn.caijiajia.collectionchannel.dto.resp.repair.RepairResultQueryResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 失联修复结果查询Job
 * <p>
 * 功能:
 * 1. 分片查询PROCESSING状态的批次
 * 2. 调用第三方接口查询补全数据结果
 * 3. 根据返回结果更新批次和明细状态
 * 4. 处理虚拟号码数据
 */
@JobInfo
@Slf4j
public class LostContactResultQueryJob extends JobExecutor {

    @Resource
    private PlcLostContactBatchMapper batchMapper;

    @Resource
    private PlcLostContactDetailMapper detailMapper;

    @Resource
    private PlcLostContactVirtualIdMapper virtualIdMapper;

    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;

    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final String EMPTY_RESULT_REASON = "补全结果为空";
    private static final int PAGE_SIZE = 10000;
    private static final int QUERY_DAYS = 3;

    @Override
    public JobResult execute(String externalData) {
        // 默认单分片执行
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        log.info("失联修复结果查询Job开始执行");

        int shardingTotal = shardingContext.getShardingTotal();
        int shardingItem = shardingContext.getShardingItem();

        log.info("分片信息 - total:{}, item:{}", shardingTotal, shardingItem);

        // 统计数据
        int totalCount = 0;
        int successCount = 0;
        int failCount = 0;

        // 计算查询时间范围(3天前)
        Date submitTimeAfter = DateUtil.addDays(new Date(), -QUERY_DAYS);

        long lastId = 0L;
        while (true) {
            // 基于lastId游标查询PROCESSING状态的批次
            List<PlcLostContactBatch> batchList = batchMapper.selectProcessingBatches(
                    STATUS_PROCESSING,
                    submitTimeAfter,
                    shardingTotal,
                    shardingItem,
                    lastId,
                    PAGE_SIZE
            );

            // 没有更多数据,退出循环
            if (CollectionUtils.isEmpty(batchList)) {
                log.info("查询结束,无更多批次数据, lastId:{}", lastId);
                break;
            }

            log.info("查询到{}条批次记录, lastId:{}", batchList.size(), lastId);

            // 处理每个批次
            for (PlcLostContactBatch batch : batchList) {
                totalCount++;
                try {
                    boolean processResult = processBatch(batch);
                    if (processResult) {
                        successCount++;
                    } else {
                        failCount++;
                    }
                } catch (Exception e) {
                    log.error("处理批次{}异常", batch.getBatchNo(), e);
                    failCount++;
                    // 更新批次失败原因
                    markBatchAndDetailsFailedByBatchNo(batch.getId(), batch.getBatchNo(), "第三方接口调用失败:" + e.getMessage());
                }
            }

            lastId = batchList.get(batchList.size() - 1).getId();
        }

        log.info("失联修复结果查询Job执行完成 - 共处理{}条批次,成功{},失败{}", totalCount, successCount, failCount);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 处理单个批次
     */
    private boolean processBatch(PlcLostContactBatch batch) {
        String batchNo = batch.getBatchNo();
        log.info("开始处理批次:{}", batchNo);

        // 构建请求
        RepairResultQueryReq request = RepairResultQueryReq.builder()
                .batchNo(batchNo)
                .build();

        // 调用第三方接口
        RepairResultQueryResp response;
        try {
            response = collectionChannelFeignClient.queryRepairResult(request);
        } catch (Exception e) {
            log.error("调用第三方接口查询批次{}失败", batchNo, e);
            log.info(e.getMessage());
            throw e;
        }

        // 处理响应
        if (response == null) {
            log.warn("查询批次{}返回null", batchNo);
            markBatchAndDetailsFailedByBatchNo(batch.getId(), batchNo, "第三方接口返回null");
            return false;
        }

        // 处理中状态(需要继续等待)
        if (response.isInProgress()) {
            log.debug("批次{}仍在处理中,等待下次查询 - code:{}, msg:{}", batchNo, response.getCode(), response.getMsg());
            return true;
        }

        // 成功状态
        if (response.isQuerySuccess()) {
            log.info("批次{}查询补全结果成功, 开始处理返回数据", batchNo);
            return handleQuerySuccessResponse(batch, response);
        }

        // 失败状态
        log.warn("批次{}查询补全结果失败 - code:{}, msg:{}", batchNo, response.getCode(), response.getMsg());
        handleFailedResponse(batch, response);
        return false;
    }

    /**
     * 处理成功响应
     * 注意：顶层查询成功(code=000)不代表修复成功，
     * 还需要继续判断 data 中具体记录的修复结果。
     */
    private boolean handleQuerySuccessResponse(PlcLostContactBatch batch, RepairResultQueryResp response) {
        String batchNo = batch.getBatchNo();

        // 查询该批次的明细记录
        List<PlcLostContactDetail> detailList = detailMapper.selectByBatchNo(batchNo);
        if (CollectionUtils.isEmpty(detailList)) {
            log.warn("批次{}没有找到明细记录", batchNo);
            return false;
        }

        // 一个批次只送一个人，取第一条结果
        RepairResultDataItem repairData = response.getFirstItem();
        if (repairData == null) {
            log.warn("批次{}补全数据为空", batchNo);
            markBatchAndDetailsFailed(batch, detailList, EMPTY_RESULT_REASON);
            return false;
        }

        // 修复成功
        if (repairData.isSuccess()) {
            log.info("批次{}修复成功", batchNo);
            handleRepairSuccess(batch, detailList, repairData);
            return true;
        }

        // 修复失败
        if (repairData.isFail()) {
            log.warn("批次{}修复失败, msg:{}", batchNo, response.getMsg());
            handleRepairFail(batch, detailList, repairData, response.getMsg());
            return false;
        }

        // 返回字段缺失或状态未知：不更新数据，仅记录日志
        log.warn("批次{}修复结果状态未知或字段缺失, response:{}", batchNo, response);
        return false;
    }

    /**
     * 处理修复成功
     */
    private void handleRepairSuccess(PlcLostContactBatch batch,
                                     List<PlcLostContactDetail> detailList,
                                     RepairResultDataItem repairData) {
        String batchNo = batch.getBatchNo();

        // 更新批次状态为成功
        PlcLostContactBatch updateBatch = new PlcLostContactBatch();
        updateBatch.setId(batch.getId());
        updateBatch.setStatus(STATUS_SUCCESS);
        updateBatch.setFailReason(null);
        updateBatch.setUpdatedBy("SYSTEM");
        batchMapper.updateByPrimaryKeySelective(updateBatch);

        List<PlcLostContactDetail> updateDetailList = new ArrayList<>();
        List<PlcLostContactVirtualId> virtualIdList = new ArrayList<>();

        for (PlcLostContactDetail detail : detailList) {
            PlcLostContactDetail updateDetail = new PlcLostContactDetail();
            updateDetail.setId(detail.getId());
            updateDetail.setStatus(STATUS_SUCCESS);
            updateDetail.setRepairType(repairData.getRepairType());
            updateDetail.setRepairSuccessTime(parseDate(repairData.getStartDate()));
            updateDetail.setRepairExpireTime(parseDate(repairData.getEndDate()));
            updateDetail.setUpdatedBy("SYSTEM");
            updateDetailList.add(updateDetail);

            if (CollectionUtils.isNotEmpty(repairData.getVirtualId())) {
                for (String virtualId : repairData.getVirtualId()) {
                    PlcLostContactVirtualId virtualIdRecord = new PlcLostContactVirtualId();
                    virtualIdRecord.setDetailId(detail.getId());
                    virtualIdRecord.setVirtualId(virtualId);
                    virtualIdRecord.setCreatedBy("SYSTEM");
                    virtualIdRecord.setUpdatedBy("SYSTEM");
                    virtualIdList.add(virtualIdRecord);
                }
            }
        }

        if (CollectionUtils.isNotEmpty(updateDetailList)) {
            detailMapper.batchUpdateRepairInfo(updateDetailList);
            log.info("批次{}更新了{}条明细记录为成功", batchNo, updateDetailList.size());
        }

        if (CollectionUtils.isNotEmpty(virtualIdList)) {
            virtualIdMapper.batchInsert(virtualIdList);
            log.info("批次{}插入了{}条虚拟号码记录", batchNo, virtualIdList.size());
        }
    }

    /**
     * 处理修复失败
     */
    private void handleRepairFail(PlcLostContactBatch batch,
                                  List<PlcLostContactDetail> detailList,
                                  RepairResultDataItem repairData,
                                  String responseMsg) {
        String batchNo = batch.getBatchNo();

        String failReason = buildFailReason(responseMsg);

        // 更新批次为失败
        PlcLostContactBatch updateBatch = new PlcLostContactBatch();
        updateBatch.setId(batch.getId());
        updateBatch.setStatus(STATUS_FAILED);
        updateBatch.setFailReason(failReason);
        updateBatch.setUpdatedBy("SYSTEM");
        batchMapper.updateByPrimaryKeySelective(updateBatch);

        // 更新明细为失败，并同步修复标识
        List<PlcLostContactDetail> updateDetailList = new ArrayList<>();
        for (PlcLostContactDetail detail : detailList) {
            PlcLostContactDetail updateDetail = new PlcLostContactDetail();
            updateDetail.setId(detail.getId());
            updateDetail.setStatus(STATUS_FAILED);
            updateDetail.setRepairType(repairData.getRepairType());
            updateDetail.setUpdatedBy("SYSTEM");
            updateDetailList.add(updateDetail);
        }

        if (CollectionUtils.isNotEmpty(updateDetailList)) {
            detailMapper.batchUpdateRepairInfo(updateDetailList);
            log.info("批次{}更新了{}条明细记录为失败", batchNo, updateDetailList.size());
        }

        // 修复失败时不插入虚拟号
        log.info("批次{}修复失败，不插入虚拟号码记录", batchNo);
    }

    /**
     * 构建失败原因
     */
    private String buildFailReason(String responseMsg) {
        if (responseMsg != null && !responseMsg.trim().isEmpty()) {
            return responseMsg;
        }
        return "修复失败";
    }

    /**
     * 处理失败响应
     */
    private void handleFailedResponse(PlcLostContactBatch batch, RepairResultQueryResp response) {
        String batchNo = batch.getBatchNo();
        String failReason = buildFailReason(response.getMsg());

        // 查询该批次的明细记录
        List<PlcLostContactDetail> detailList = detailMapper.selectByBatchNo(batchNo);
        if (CollectionUtils.isEmpty(detailList)) {
            log.warn("批次{}没有找到明细记录", batchNo);
            markBatchFailed(batch.getId(), failReason);
            return;
        }

        markBatchAndDetailsFailed(batch, detailList, failReason);
        log.info("批次{}更新了{}条明细记录为失败状态", batchNo, detailList.size());
    }

    private void markBatchAndDetailsFailed(PlcLostContactBatch batch, List<PlcLostContactDetail> detailList, String failReason) {
        markBatchFailed(batch.getId(), failReason);
        for (PlcLostContactDetail detail : detailList) {
            PlcLostContactDetail updateDetail = new PlcLostContactDetail();
            updateDetail.setId(detail.getId());
            updateDetail.setStatus(STATUS_FAILED);
            updateDetail.setUpdatedBy("SYSTEM");
            detailMapper.updateByPrimaryKeySelective(updateDetail);
        }
    }

    private void markBatchFailed(Long batchId, String failReason) {
        PlcLostContactBatch updateBatch = new PlcLostContactBatch();
        updateBatch.setId(batchId);
        updateBatch.setStatus(STATUS_FAILED);
        updateBatch.setFailReason(failReason);
        updateBatch.setUpdatedBy("SYSTEM");
        batchMapper.updateByPrimaryKeySelective(updateBatch);
    }

    /**
     * 根据批次号将批次和明细更新为失败
     */
    private void markBatchAndDetailsFailedByBatchNo(Long batchId, String batchNo, String failReason) {
        try {
            PlcLostContactBatch updateBatch = new PlcLostContactBatch();
            updateBatch.setId(batchId);
            updateBatch.setStatus(STATUS_FAILED);
            updateBatch.setFailReason(failReason);
            updateBatch.setUpdatedBy("SYSTEM");
            batchMapper.updateByPrimaryKeySelective(updateBatch);

            List<PlcLostContactDetail> detailList = detailMapper.selectByBatchNo(batchNo);
            if (CollectionUtils.isEmpty(detailList)) {
                log.warn("批次{}没有找到明细记录，无需更新明细失败状态", batchNo);
                return;
            }

            for (PlcLostContactDetail detail : detailList) {
                PlcLostContactDetail updateDetail = new PlcLostContactDetail();
                updateDetail.setId(detail.getId());
                updateDetail.setStatus(STATUS_FAILED);
                updateDetail.setUpdatedBy("SYSTEM");
                detailMapper.updateByPrimaryKeySelective(updateDetail);
            }
        } catch (Exception e) {
            log.error("更新批次{}失败状态异常", batchId, e);
        }
    }

    /**
     * 解析日期字符串 yyyy-MM-dd
     */
    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            log.error("日期解析失败: {}", dateStr, e);
            return null;
        }
    }
}