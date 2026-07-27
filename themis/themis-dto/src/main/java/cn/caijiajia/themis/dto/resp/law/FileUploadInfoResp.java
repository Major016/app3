package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * The type File upload info resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "FileUploadInfoResp",description = "上传文件响应实体")
public class FileUploadInfoResp {
    @ApiModelProperty("加密文件id")
    private String fileIdEn;

    @ApiModelProperty("文件名")
    private String fileName;

    @ApiModelProperty("文件名OSS地址")
    private String filePath;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建人")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
