package cn.caijiajia.collectioncore.domain.bo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author liuxiang2640
 * @date 2023/4/17
 * description: AI质检结果接入贷后工单MQ消息
 */
@NoArgsConstructor
@Data
@Accessors(chain = true)
public class QualityResultWorkOrderMq {

    /**
     * callId
     */
    private String callId;

    /**
     * 渠道，表示该通电话是通过什么渠道触达客户,GENESYS、WORKPHONE
     */
    private String channel;

    /**
     * 推送质检数据到循环的推送流水号，push_quality_order主键
     */
    private String sourceId;

    /**
     * NC:内催
     * WW_60_JIAN:委外60-
     * WW_60_JIA:委外60+
     * UNKNOW999:未知
     */
    private String sessionType;

    /**
     * 流程质检项
     */
    private List<String> processList;

    /**
     * 语义点
     */
    private List<String> labelList;

    /**
     * 员工用户名(处理人)
     */
    private String staffUserName;

}
