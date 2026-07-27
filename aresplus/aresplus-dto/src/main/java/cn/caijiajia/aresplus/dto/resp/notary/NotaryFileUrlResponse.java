package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author admin
 */
@Data
public class NotaryFileUrlResponse extends NotaryModel{

    @ApiModelProperty(value = "文件标识ID")
    private String fileId;

    @ApiModelProperty(value = "文件上传路径")
    private String uploadUrl;

    @ApiModelProperty(value = "zip路径")
    private String zipPath;
}
