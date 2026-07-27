package cn.caijiajia.collection.job.outsource;

import cn.caijiajia.collection.datahub.domain.CollectionFCollectionComplainPoint;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionComplainPointMapper;
import cn.caijiajia.collection.domain.ComplainPoint;
import cn.caijiajia.collection.mapper.ComplainPointMapper;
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
 * 同步客户投诉点job（委外自动化使用）
 *
 * @author fanisty
 */
@JobInfo
@Slf4j
public class SyncComplainPointJob extends JobExecutor {

    @Autowired
    private CollectionFCollectionComplainPointMapper collectionFCollectionComplainPointMapper;

    @Autowired
    private ComplainPointMapper complainPointMapper;

    @Override
    public JobResult execute(String externalData) {
        log.info("【SyncComplainPointJob】同步客户投诉内容数据-开始");
        try {
            long count = collectionFCollectionComplainPointMapper.count();
            log.info("【SyncComplainPointJob】待同步数量：{}", count);
            if (count <= 0) {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            // 删除原有数据
            Condition<ComplainPoint> condition = new Condition<>(ComplainPoint.class);
            complainPointMapper.delete(condition);

            int etlId = 0;
            List<CollectionFCollectionComplainPoint> pointList;
            while (CollectionUtils.isNotEmpty(pointList = this.getComplainPointFromDataHub(etlId))) {

                List<ComplainPoint> list = Lists.newArrayList();
                for (CollectionFCollectionComplainPoint point : pointList) {
                    etlId = point.getEtlId() > etlId ? point.getEtlId() : etlId;
                    ComplainPoint build = ComplainPoint.builder()
                            .etlId(point.getEtlId())
                            .cusNo(point.getCusNo())
                            .uid(point.getUid())
                            .cmpPot(point.getCmpPot())
                            .rcdTim(point.getRcdTim())
                            .day(point.getDay())
                            .etlCrtTim(point.getEtlCrtTim())
                            .etlUpdTim(point.getEtlUpdTim())
                            .build();
                    list.add(build);
                }

                complainPointMapper.saveAll(list);
            }
        } catch (Exception e) {
            log.info("【SyncComplainPointJob】同步客户投诉内容数据-异常结束", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        log.info("【SyncComplainPointJob】同步客户投诉内容数据-结束");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 批量查询datahub数据
     *
     * @param etlId
     * @return
     */
    private List<CollectionFCollectionComplainPoint> getComplainPointFromDataHub(Integer etlId) {
        PageHelper.startPage(1, 5000, false);
        Condition<CollectionFCollectionComplainPoint> condition = new Condition<>(CollectionFCollectionComplainPoint.class);
        condition.and().andGreaterThan(CollectionFCollectionComplainPoint::getEtlId, etlId);

        Hints hints = new Hints();
        hints.addSort("etl_id", Direction.ASC);
        hints.ignoreNullValue(true);

        return collectionFCollectionComplainPointMapper.findAllByConditionHints(condition, hints);
    }
}
