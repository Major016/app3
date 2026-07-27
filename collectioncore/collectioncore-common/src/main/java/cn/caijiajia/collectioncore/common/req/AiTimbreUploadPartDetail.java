package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 分片上传文件列表
 * 文件名：AiTimbreUploadPartDetail
 * 创建日期：2025/3/17
 * 作者：wangtianqi
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTimbreUploadPartDetail {

    @ApiModelProperty("序号")
    private Integer partNumber;

    @ApiModelProperty("分片标识")
    private String eTag;
}