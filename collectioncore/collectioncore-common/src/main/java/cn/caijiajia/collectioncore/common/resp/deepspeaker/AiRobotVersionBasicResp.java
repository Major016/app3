package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import cn.caijiajia.collectioncore.common.vo.airobot.text.BottomTagVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.CommonQuestionVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 文件名：AiRobotVersionBasicResp
 * 创建日期：2026/05/19
 * 描述：机器人版本基本信息响应
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotVersionBasicResp", description = "机器人版本基本信息")
public class AiRobotVersionBasicResp {

    @ApiModelProperty("版本号")
    private Integer version;

    @ApiModelProperty("版本描述")
    private String description;

    @ApiModelProperty("版本状态（1:初始化 2:测试中 3:审批中 4:审批失败 5:生效中 6:已下线 7:灰度中）")
    private Integer status;

    @ApiModelProperty("音色Key")
    private String aiRobotTimbreKey;

    @ApiModelProperty("音色服务商")
    private String aiRobotTimbreServiceProvider;

    @ApiModelProperty("上线描述")
    private String onlineDescription;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("更新人名称")
    private String updaterName;

    @ApiModelProperty("对话限制")
    private String aiRobotDialogueLimit;

    @ApiModelProperty("特殊场景")
    private String aiRobotSpecialScene;

    @ApiModelProperty("灰度比例（灰度前）")
    private BigDecimal grayRatioBefore;

    @ApiModelProperty("灰度比例（灰度后）")
    private BigDecimal grayRatioAfter;

    @ApiModelProperty("对话智能体")
    private String agentId;

    @ApiModelProperty("评价智能体")
    private String summaryId;

    @ApiModelProperty("模型Id")
    private String llmId;

    @ApiModelProperty("智能体归属平台")
    private String platform;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    @ApiModelProperty("用户信息自定义字段")
    private List<String> userData;

    @ApiModelProperty("底部标签")
    private List<BottomTagVo> bottomTags;

    @ApiModelProperty("知识分类配置")
    private List<KnowledgeCategoryItemVo> knowledgeCategories;

    @ApiModelProperty("常见问题配置")
    private CommonQuestionVo commonQuestions;

}
