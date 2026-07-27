package cn.caijiajia.collectioncore.common.vo;

import lombok.Data;
/**
 *交互式短信策略模板响应类
 * @author liuxiang0426
 * @version 1.0
 * @date 2024/11/5 15:12
 */

@Data
public class QualityOrderInfoItem {

    private Long qualityOrderInfoId;
    private String qualityOrderNo;

    private String bpmProcessKey;
    private String processInstId;




}