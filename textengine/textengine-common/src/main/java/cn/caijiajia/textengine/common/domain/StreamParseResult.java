package cn.caijiajia.textengine.common.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流式解析
 * 完整解析结果实体类（包含所有四个字段）
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreamParseResult {

    /**
     * 意图：确认身份
     */
    private String intent;

    /**
     * 情绪
     */
    private String emotion;

    /**
     * 话术
     */
    private String talkContent;

    /**
     * 挂机标识
     */
    private String hangupFlag;


}
