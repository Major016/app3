package cn.caijiajia.aresplus.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * CommonDownLoadResp
 */
@ApiModel("通用文件下载")
@Data
public class CommonDownLoadResp implements Serializable {
    private static final long serialVersionUID = -5772005614511251594L;
    @ApiModelProperty("ContentType")
    private String contentType;

    private byte[] bytes;

    private String recordFileUrl;

    private String callType;

    private String telService;
}
