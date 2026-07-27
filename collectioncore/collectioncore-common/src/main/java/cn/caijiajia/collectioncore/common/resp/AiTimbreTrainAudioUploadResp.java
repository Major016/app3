package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI音色上传返回结果
 * 文件名：AiTimbreTrainAudioUploadResp
 * 创建日期：2025/2/17
 * 作者：wangtianqi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiCallTemplateResp", description = "模板查询返回实体")
public class AiTimbreTrainAudioUploadResp {

    @ApiModelProperty("上传序号")
    private String uploadId;

    @ApiModelProperty("实际存储的文件名")
    private String key;

    @ApiModelProperty("文件上中后返回的文件内容戳")
    private String eTag;

    @ApiModelProperty("文件上传后返回的属性")
    private String value;

}