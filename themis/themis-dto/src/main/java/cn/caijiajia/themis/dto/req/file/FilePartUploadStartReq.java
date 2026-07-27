package cn.caijiajia.themis.dto.req.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 分片上传第一步req
 */
@ApiModel(value = "FilePartUploadStartReq", description = "分片上传第一步req")
@Data
public class FilePartUploadStartReq {
    @ApiModelProperty("文件名称，包含文件后缀")
    @NotEmpty
    private String fileName;
}
