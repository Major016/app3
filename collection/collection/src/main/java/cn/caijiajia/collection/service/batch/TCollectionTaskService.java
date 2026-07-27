package cn.caijiajia.collection.service.batch;

import static org.assertj.core.util.DateUtil.now;

import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectAiAssistCustomerDetailRestworkersDfMapper;
import cn.caijiajia.collection.datahub.mapper.CollectionFCollectionAiTaskMapper;
import cn.caijiajia.collection.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.joda.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 16:57
 * @Description: 推送外包数据处理类
 */
@Service
@Slf4j
public class TCollectionTaskService {

    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;

    @Autowired
    private CollectionFCollectionAiTaskMapper datahubTaskMapper;
    @Autowired
    private AdsAppCollectAiAssistCustomerDetailRestworkersDfMapper adsAppCollectAiAssistCustomerDetailRestworkersDfMapper;

    /**
     * @author changyong
     * @date 2019/3/6 | 上午11:51
     * @Description: 获取推送外包数量
     * @param:
     * @return:
     */
    public int countC2OTask(Long queueId) {
        return tCollectionTaskMapper.countCustId(DateUtils.getTimeAtStartOfDay(now()),
                DateUtils.getTimeAtEndOfDay(now()),
                queueId);
    }

    /**
     * @author changyong
     * @date 2019/3/6 | 上午11:51
     * @Description: 获取推送外包数量
     */
    public int countC2OTaskByDate(Long queueId) {
        return tCollectionTaskMapper.countCustId(DateUtils.getTimeAtStartOfDay(now()),
                DateUtils.getTimeAtEndOfDay(now()),
                queueId);
    }

    public int countC2OManualTaskByDate(String sourceCode) {
        return datahubTaskMapper.countCusNo(DateUtils.getTimeAtStartOfDay(now()),
                DateUtils.getTimeAtEndOfDay(now()),
                sourceCode);
    }

    public int countNewC2OManualTaskByDate(String sourceCode) {
        Date date = new Date();
        String dateStr = new DateTime(date).toString(DateUtils.YMD);
        return adsAppCollectAiAssistCustomerDetailRestworkersDfMapper.countCusNo(dateStr, sourceCode);
    }

    /**
     * @author changyong
     * @date 2019/3/6 | 上午11:51
     * @Description: 获取推送外包数量（订单纬度）
     */
    public int countC2OTaskOnOrder(Long queueId) {
        TCollectionTaskExample example = new TCollectionTaskExample();
        example.createCriteria()
                .andQueueIdEqualTo(queueId)
                .andTaskOptStatusIn(Lists.newArrayList(73L, 74L, 75L))
                .andEnterDateBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()));
        return tCollectionTaskMapper.countByExample(example);
    }

    /**
     * @author changyong
     * @date 2019/3/6 | 上午11:51
     * @Description: 获取推送提醒还款数量数量
     */
    public int countReminderTask(Long queueId) {
        TCollectionTaskExample example = new TCollectionTaskExample();
        example.createCriteria()
                .andQueueIdEqualTo(queueId)
                .andTaskOptStatusIn(Lists.newArrayList(73L, 74L, 75L))
                .andEnterDateBetween(DateUtils.getTimeAtStartOfDay(now()), DateUtils.getTimeAtEndOfDay(now()));
        return tCollectionTaskMapper.countByExample(example);
    }

}
