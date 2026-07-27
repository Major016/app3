package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiRobotConfigTimbreList
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotConfigTimbreListResp", description = "机器人音色配置查询结果")
public class AiRobotConfigTimbreResp {


    @ApiModelProperty("音色key")
    private String timbreKey;


    @ApiModelProperty("音色试听文件地址")
    private String timbrePreviewFile;


}