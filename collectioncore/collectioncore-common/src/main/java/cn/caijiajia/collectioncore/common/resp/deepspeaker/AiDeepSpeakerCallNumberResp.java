package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiDeepSpeakerCallNumberResp
 * 创建日期：2025/5/15
 * 作者：wangtianqi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiDeepSpeakerCallNumberResp", description = "软电话获取")
public class AiDeepSpeakerCallNumberResp {

    @ApiModelProperty("软电话号码")
    private String callNumber;

    @ApiModelProperty("是否需要提示窗")
    private boolean needTip;

    @ApiModelProperty("分机号域名")
    private String agentDomain;
}