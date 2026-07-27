package cn.caijiajia.collectionengine.bo;

import cn.caijiajia.collectionengine.enums.CommonState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendJobConfigBo {

    /**
     * 实时推荐离线初始化批次数据量
     */
    private Integer recommendCaseBatchNum=100;

    /**
     * 手动规则码开启标识
     */
    private String manualRuleCodeFlag = CommonState.DISABLED.name();
    /**
     * 手动规则码列表
     */
    private List<String> manualRuleCode = new ArrayList<>();
    /**
     * 手动配置默认推荐剩余次数
     */
    private Long recommendCountLeft = 0L;

    /**
     *案件池状态重置检测间隔时间：min
     */
    private Integer caseStatusResetInterval = 60;

    /**
     * 自动分案推送job分页数
     */
    private Integer autoDistributeBatchNum=500;

    /**
     *自动分案推送job处理窗口开始时间
     */
    private String autoDistributeStartTime = "09:00:00";
    /**
     *自动分案推送job处理窗口结束时间
     */
    private String autoDistributeEndTime = "16:00:00";

    /**
     *自动分案推送job处理强制分案时间
     */
    private String autoDistributeLastTime = "16:30:00";

    /**
     *实时模型kafka topic
     */
    private String topic = "collectionengine_recommend";

    /**
     *实时模型kafka groupId
     */
    private String groupId = "collectionengine" ;
    /**
     *实时模型kafka clusterName
     */
    private String clusterName = "bigdata" ;

    private String bootstrapServer = "172.20.143.170:9092,172.20.143.169:9092,172.20.143.171:9092";
}
