package cn.caijiajia.aresplus.dto.vo.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 凭证
 *
 * @author shijianpeng
 */
@ApiModel(description = "凭证")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CertificateVO implements Serializable {
    private static final long serialVersionUID = 2361849279147662059L;
    @ApiModelProperty(value = "base64转码后的附件")
    private String base64;
    @ApiModelProperty(value = "附件类型")
    private String minetype;
    @ApiModelProperty(value = "凭证文件名")
    private String name;
    @ApiModelProperty(value = "上传文件表的id加密")
    private String fileIdEn;
}
