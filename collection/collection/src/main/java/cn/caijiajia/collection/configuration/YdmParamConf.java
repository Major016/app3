package cn.caijiajia.collection.configuration;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/10 09:24
 * @Description: 云电猫配置 ，在摩卡做配置信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class YdmParamConf {

    //处理上传数据并发量，即分页查询t_collection_task的size大小
    private  Integer uploadBatchLimit = 100;

    private Integer  queryBatchLimit = 1000;

    //同步过期分页大小
    private  Integer syncOverdueBatchLimit;

    //处理上传数据并发线程数
    private  Integer uploadThreadNum;

    private List<YdmQueueConf> ydmConfList = Lists.newArrayList();

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class YdmQueueConf {

        // 开关，是否开启，默认开启
        private boolean opening = true;

        //查询t_collection_task的条件queue_id的值
        private Long queueId;

        //模版 编号 云电猫给予
        private Long templateId;

        //测试组id 编号 云电猫给予
        private Long groupId;

        //计划催收天数 参数配置 给云电猫参数
        private Integer planDays = 3;

        //过期时间 采用小时计算
        private Integer overdueHour;

        //过期时间
        private Integer overdueDays;

        //查询t_collection_task的条件，now往前推几个小时范围内的
        private Integer minusHour;

        // 开始执行任务时间
        private String startTime;

    }

}
