package cn.caijiajia.collectionengine.service.jobtask;

import cn.caijiajia.collectionengine.common.constant.JobTypeEnum;
import com.google.common.collect.FluentIterable;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * T为整个请求参数
 * E为处理的数据
 * @author xiongzixuan.
 * @date 2021/4/26.
 */
public interface JobTask<T> {

    /**
     * job任务启动
     */
    void run(T t);

    /**
     * 获取job类型
     *
     * @return
     */
    JobTypeEnum getJobType();


    /**
     * 是否可执行job
     * @param t
     * @return
     */
    boolean isExecute(T t);

    /**
     * 执行的后置操作
     * @param t
     */
    void postExecute(T t);

}
