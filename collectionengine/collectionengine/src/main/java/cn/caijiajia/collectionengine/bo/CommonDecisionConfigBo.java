package cn.caijiajia.collectionengine.bo;

import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/5/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonDecisionConfigBo {
    /**
     * executor线程数
     */
    private Integer threadNum=20;


    /**
     * 批处理分页数
     */
    private Integer caseNum=1000;

    /**
     * 重试次数
     */
    private Integer tryNum=5;

    /**
     * 业务流key
     */
    private String bizKey;

    /**
     * 限流的重试间隔
     */
    private Integer rateLimitRetryInterval=2000;

    /**
     * 失败阀值
     */
    private Integer caseDecisionFailThreshold=100;

    /**
     * 通用流程启用开关
     */
    private Integer commonDecisionSwitch=0;

}
