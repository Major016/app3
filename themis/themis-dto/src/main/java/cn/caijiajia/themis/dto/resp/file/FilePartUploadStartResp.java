package cn.caijiajia.themis.dto.resp.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分片上传第一步resp
 */
@ApiModel(value = "FilePartUploadStartResp", description = "分片上传第一步resp")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilePartUploadStartResp {
    @ApiModelProperty("文件Id，保证全局唯一")
    private String uploadId;
    @ApiModelProperty("上传地址")
    private String key;

}
