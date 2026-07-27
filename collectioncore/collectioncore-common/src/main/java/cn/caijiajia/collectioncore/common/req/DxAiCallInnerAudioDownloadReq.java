package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 电销AI外呼录音下载请求实体
 *
 * @author zengfan
 * @date 2024/09/09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("电销AI外呼录音下载请求实体(通知中心通用)")
public class DxAiCallInnerAudioDownloadReq {

    @ApiModelProperty("服务商账号")
    private String account;

    @ApiModelProperty("服务商账号密码")
    private String pwd;

    @ApiModelProperty("当前时间")
    private String currentTimestamp;

    @ApiModelProperty("录音文件code")
    private String fileCode;
}
