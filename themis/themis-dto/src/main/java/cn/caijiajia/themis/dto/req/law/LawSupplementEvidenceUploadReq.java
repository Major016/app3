package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * LawSupplementEvidenceUploadReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "LawSupplementEvidenceUploadReq", description = "上传补充证据请求")
@Data
public class LawSupplementEvidenceUploadReq implements Serializable {
    private static final long serialVersionUID = 4006882665079239536L;
    @ApiModelProperty("批次号")
    @NotBlank
    private String batchNo;
    @ApiModelProperty("证据类型")
    @NotBlank
    private String type;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("证据附件IdEn")
    @NotBlank
    private String fileIdEn;
}