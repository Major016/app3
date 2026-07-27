package cn.caijiajia.collection.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 队列名称、规则码Code
 *
 * @author shijianpeng
 */
@Data
public class QueueNameRuleCodeDto implements Serializable {
    private static final long serialVersionUID = -2363385246731175353L;
    /**
     * 队列名称
     */
    private String queueName;
    /**
     * 规则码code
     */
    private String ruleCode;
}