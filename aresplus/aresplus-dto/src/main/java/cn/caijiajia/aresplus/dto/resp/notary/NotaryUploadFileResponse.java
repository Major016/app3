package cn.caijiajia.aresplus.dto.resp.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author admin
 */
@Data
public class NotaryUploadFileResponse extends NotaryModel{

    @ApiModelProperty(value = "文件标识ID")
    private String fileId;
}
