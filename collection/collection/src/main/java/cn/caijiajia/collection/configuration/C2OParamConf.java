package cn.caijiajia.collection.configuration;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/10 09:24
 * @Description: 外包案件推送配置 ，在摩卡做配置信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class C2OParamConf {

    //处理数据并发线程数
    private Integer threadNum = 10;

    //处理数据分页数，即分页查询t_collection_task的size大小
    private Integer traTaskAmq2ColLimit = 100;

    private Integer timeOut = 100000;

    private Map<String, OutSourceConf> outSourceConfMap = Maps.newHashMap();

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class OutSourceConf {

        // 上传数据大小
        private Integer uploadLimit = 100;

        // 更新数据大小
        private Integer updateLimit = 100;

        // 开始执行任务时间
        private String startTime;

        // 轮询结束时间
        private String endTime;

        private String clazz;

        // 开关，是否开启，默认关闭
        private boolean opening = false;

        //查询t_collection_task的条件queue_id的值
        private Long queueId;

        //过期时间，粒度小时计算
        private Integer overdueHour = 10;

        //查询t_collection_task的条件，now往前推几个小时范围内的
        private Integer minusHour;

        // 对应collection_out_source_param_conf配置的key，统一存放委外接口密钥信息
        private String sourceId;

        // 腾讯云PRODUCT_CD
        private String productCd = "SHHB";

        //是否推送联系人姓名
        private boolean uploadConcatName = false;

        // 策略id
        private String groupId;

        // 马上AI - 机器人名称
        private String robotName;

        // 马上AI - 机器人id
        private String robotId;

        // 马上AI - 线路
        private String route;

        private Integer planDays;

        private Long templateId;

        private String strategyCode;

        // 案件源
        private String caseSource;

        // 规则码
        private List<String> ruleCodes;

        // 业务类型
        private String taskType;

        // 拨打轮次
        private Long callRound;



    }

}
