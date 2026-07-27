package cn.caijiajia.textengine.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI文本机器人信息表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RobotInfo {


    /**
     * 主键ID
     */
    private Long id;

    /**
     * 文本机器人名称
     */
    private String robotName;

    /**
     * 文本机器人编码
     */
    private String robotUuid;

    /**
     * 机器人类型
     */
    private String robotType;


}
