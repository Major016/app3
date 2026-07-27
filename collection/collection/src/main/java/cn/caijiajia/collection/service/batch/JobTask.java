package cn.caijiajia.collection.service.batch;


import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.JobTypes;

import java.util.Date;
import java.util.List;

/**
 * Created by roderickWang on 12/28/15.
 */

/**
 * 负责日切拿数据实现
 */
public interface JobTask {

    void run(CollectionDailyBO collectionDailyBO);

    //一次从数据库拿多少记录
    int getBatchCountFromDb();

    //任务类型，记 batchStatus 用
    JobTypes getType();

    //正常跑批取数据
    <T> List<T> getCommonData(int pageNo, int pageSize, Date cutDate);

    //错误重试取数据
    <T> List<T> getRetryData(List<String> keys);

    int getBatchSum(Date cutDate);
    // 处理跑批的数据
    <T> List<T> processCommonData(List<T> dataList);


    void deleteRecords(Date cutDate);


}
