package cn.caijiajia.collection.job.outsource;

import cn.caijiajia.collection.datahub.domain.CollectionFCollectionComplainContent;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionComplainContentMapper;
import cn.caijiajia.collection.domain.ComplainContent;
import cn.caijiajia.collection.mapper.ComplainContentMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 同步客户投诉内容job（催收欧蕾系统使用）
 *
 * @author fanisty
 */
@JobInfo
@Slf4j
public class SyncComplainContentJob extends JobExecutor {

    @Autowired
    private CollectionFCollectionComplainContentMapper collectionFCollectionComplainContentMapper;

    @Autowired
    private ComplainContentMapper complainContentMapper;

    @Override
    public JobResult execute(String externalData) {
        log.info("【SyncComplainContentJob】同步客户投诉内容数据-开始");
        try {
            long count = collectionFCollectionComplainContentMapper.count();
            log.info("【SyncComplainContentJob】待同步数量：{}", count);
            if (count <= 0) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // 删除原有数据
            Condition<ComplainContent> condition = new Condition<>(ComplainContent.class);
            complainContentMapper.delete(condition);

            int etlId = 0;
            List<CollectionFCollectionComplainContent> contentList;
            while (CollectionUtils.isNotEmpty(contentList = this.getComplainContentFromDataHub(etlId))) {

                List<ComplainContent> list = Lists.newArrayList();
                for (CollectionFCollectionComplainContent content : contentList) {
                    etlId = content.getEtlId() > etlId ? content.getEtlId() : etlId;
                    ComplainContent build = ComplainContent.builder()
                            .etlId(content.getEtlId())
                            .cusNo(content.getCusNo())
                            .uid(content.getUid())
                            .oprId(content.getOprId())
                            .oprTim(content.getOprTim())
                            .cldNum(content.getCldNum())
                            .cttNam(content.getCttNam())
                            .cttRtl(content.getCttRtl())
                            .rmkTyp(content.getRmkTyp())
                            .rmk(content.getRmk())
                            .rcdTim(content.getRcdTim())
                            .day(content.getDay())
                            .etlCrtTim(content.getEtlCrtTim())
                            .etlUpdTim(content.getEtlUpdTim())
                            .build();
                    list.add(build);
                }

                complainContentMapper.saveAll(list);
            }
        } catch (Exception e) {
            log.info("【SyncComplainContentJob】同步客户投诉内容数据-异常结束", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        log.info("【SyncComplainContentJob】同步客户投诉内容数据-结束");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 批量查询datahub数据
     *
     * @param etlId
     * @return
     */
    private List<CollectionFCollectionComplainContent> getComplainContentFromDataHub(Integer etlId) {
        PageHelper.startPage(1, 5000, false);
        Condition<CollectionFCollectionComplainContent> condition = new Condition<>(CollectionFCollectionComplainContent.class);
        condition.and().andGreaterThan(CollectionFCollectionComplainContent::getEtlId, etlId);

        Hints hints = new Hints();
        hints.addSort("etl_id", Direction.ASC);
        hints.ignoreNullValue(true);

        return collectionFCollectionComplainContentMapper.findAllByConditionHints(condition, hints);
    }

}
