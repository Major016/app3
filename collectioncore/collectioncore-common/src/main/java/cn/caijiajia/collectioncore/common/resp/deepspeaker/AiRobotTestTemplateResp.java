package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 测试结果模板（包含已保存）
 * 创建日期：2026/03/30
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotTestTemplateResp", description = "测试结果模板（包含已保存）")
public class AiRobotTestTemplateResp {

    /**
     * 测试内容
     */
    @ApiModelProperty("测试内容")
    private String key;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private  String desc;
    /**
     * 测试结果
     */
    @ApiModelProperty("测试结果")
    private  boolean pass;

}
