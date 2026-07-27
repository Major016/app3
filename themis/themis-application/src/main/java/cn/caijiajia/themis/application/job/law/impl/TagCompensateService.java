package cn.caijiajia.themis.application.job.law.impl;

import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.themis.application.job.AbstractJobHandler;
import cn.caijiajia.themis.application.job.context.JobContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.ExceptionUtil;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.enums.JobType;
import cn.caijiajia.themis.domain.enums.RedisLockKey;
import cn.caijiajia.themis.domain.enums.TagRequestStatus;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.TagRequestLogDAO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 打标异常补偿
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class TagCompensateService extends AbstractJobHandler<JobContext> {
    @Resource
    private TagService tagService;
    @Resource
    private TagRequestLogDAO tagRequestLogDAO;
    @Resource
    private Configs configs;


    /**
     * 构建context
     * @param context context
     */
    @Override
    protected void prepareContext(JobContext context) {
        // jobType
        context.setJobType(JobType.CASE_TAG_COMPENSATE_JOB);
        // redis
        context.setRedisLockKey(RedisLockKey.CASE_TAG_COMPENSATE_JOB);
        // batchNo
        super.prepareBatchNo(context);
    }

    /**
     * 判断是否执行
     * @param context context
     * @return boolean
     */
    @Override
    protected boolean isExecute(JobContext context) {
        return true;
    }

    /**
     * 处理数据
     * @param context context
     */
    @Override
    protected void dealData(JobContext context) {
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        List<String> requestSerialList = tagRequestLogDAO.selectByStatusSharding(TagRequestStatus.PENDING.getCode(), shardingTotal, shardingItem, configs.getTagCompensateSize());
        if (CollectionUtils.isEmpty(requestSerialList)) {
            log.info("no tag request log need compensate,batchNo:{}", context.getBatchNo());
            return;
        }
        requestSerialList.forEach(requestSerial -> {
            try {
                // 查询实时结果
                TagQueryResultResponse tagQueryResultResponse = tagService.queryTagResult(requestSerial);
                if (tagQueryResultResponse == null) {
                    log.info("themis tag request error,requestSerial:{}", requestSerial);
                    return;
                }
                // 打标结果是否存在
                List<TagQueryResultResponse.TagDetail> tagDetailList = tagQueryResultResponse.getTagDetails();
                if (CollectionUtils.isEmpty(tagDetailList)) {
                    log.info("themis tag request error,requestSerial:{}tagQueryResultResponse:{}", requestSerial, tagQueryResultResponse);
                    return;
                }
                // 是否当前请求下，所有的案件打标请求均处理完毕
                boolean isTagDetailsNotDone = tagDetailList.stream().anyMatch(tagDetail -> TagBatchDetailStatusEnum.INIT.equals(tagDetail.getStatusEnum()));
                if (isTagDetailsNotDone) {
                    log.info("current request tag not finish,requestSerial:{}tagQueryResultResponse:{}", requestSerial, tagQueryResultResponse);
                    return;
                }
                String resp = JsonUtil.writeValueAsString(tagQueryResultResponse);
                // 处理业务
                tagService.tagResultMsg(requestSerial, resp, tagDetailList);
            } catch (Exception e) {
                ExceptionUtil.dealFeignClientException(e, "deal tag result error,requestSerial:{}", requestSerial);
            }
        });
    }

    /**
     * 后置处理
     * @param context context
     */
    @Override
    protected void postExecute(JobContext context) {
    }
}
