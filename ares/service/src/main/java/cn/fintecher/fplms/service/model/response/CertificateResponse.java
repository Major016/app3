package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CertificateResponse {
    @ApiModelProperty(value = "base64转码后的附件")
    private String base64;

    @ApiModelProperty(value = "附件类型")
    private String minetype;

    @ApiModelProperty(value = "凭证文件名")
    private String name;
}
