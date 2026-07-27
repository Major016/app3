package cn.caijiajia.aresjob.job.sync;

import cn.caijiajia.aresjob.ares.domain.PlcSyncData;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordHistoryMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseTurnRecordMapper;
import cn.caijiajia.aresjob.job.CollectionAbstractService;
import cn.caijiajia.aresjob.util.SplitIndexUtil;
import cn.hutool.core.collection.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class PlcCaseTurnRecordSyncDataService extends SyncDataAbstractService{

    private final Logger logger = LoggerFactory.getLogger(CollectionAbstractService.class);

    @Autowired
    private PlcCaseTurnRecordMapper plcCaseTurnRecordMapper;

    @Autowired
    private PlcCaseTurnRecordHistoryMapper plcCaseTurnRecordHistoryMapper;

    @Override
    public int execute(PlcSyncData plcSyncData) {
        //先查询到数据同步当天最大消息id值，然后进行分片处理；
        List<Long> ids=plcCaseTurnRecordMapper.selectIdsByDays(plcSyncData.getBeginTime(),plcSyncData.getEndTime());
        if (CollectionUtil.isEmpty(ids)) {
            return 0;
        }
        // 计数
        AtomicInteger execCount = new AtomicInteger(0);
        // 分组
        List<List<Long>> lists = SplitIndexUtil.groupListByQuantity(ids, this.dataSplitQuantity());
        // 创建一个ForkJoinPool
        ForkJoinPool syncDataForkJoinPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors() * 2);
        try {
            syncDataForkJoinPool.submit(() -> {
                lists.parallelStream().forEach(list -> {
                    try {
                        logger.info("数据同步当前线程:{}", Thread.currentThread().getName());
                        // 插入数据
                        int count = plcCaseTurnRecordHistoryMapper.insertIntoReplace(list);
                        // 计数
                        execCount.addAndGet(count);
                    } catch (Exception e) {
                        logger.error("数据同步异常{},具体id为：{}", e, list);
                    }
                });
            }).join();
        } finally {
            syncDataForkJoinPool.shutdown();
        }
        return execCount.get();
    }

}
