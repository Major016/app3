package cn.caijiajia.textengine.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * AI接入方与文本机器人授权关系表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessorRobotAuthInfo  {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 接入方ID
     */
    private Long accessorId;

    /**
     * 接入方编码(唯一标识)
     */
    private String accessorCode;

    /**
     * 模型编码
     */
    private String robotUuid;
}
