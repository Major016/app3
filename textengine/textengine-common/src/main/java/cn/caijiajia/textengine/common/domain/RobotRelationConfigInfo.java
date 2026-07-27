package cn.caijiajia.textengine.common.domain;

import cn.caijiajia.textengine.common.enums.RobotRelationModelType;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 机器人与模型关系配置信息
 *
 * @author yaosongbing
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RobotRelationConfigInfo {


    /**
     * 机器人关系id
     */
    private String relationUuid;


    /**
     * 是否为系统默认
     */
    private Boolean isSystem;


    /**
     * 模型名称
     */
    private String modelName;


    /**
     * 模型说明
     */
    private String modelDesc;


    /**
     * 模型请求全路径
     */
    private String modelUrl;


    /**
     * 支持的模型列表
     */
    private List<String> supportModelList;


    /**
     * 模型类型：GREETING(开场白)、INTENT(意图)、DIALOGUE(对话)
     *
     * @see cn.caijiajia.textengine.common.enums.RobotRelationModelType
     */
    private String modelType;


    /**
     * 意图对话模型配置信息(DH、DX)
     */
    private IntentChatModelInfo intentChatModelInfo;
}
