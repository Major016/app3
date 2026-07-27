package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * LawSupplementEvidenceDownLoadListResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "LawSupplementEvidenceDownLoadListResp", description = "补充证据下载列表响应")
@Data
public class LawSupplementEvidenceDownLoadListResp implements Serializable {
    private static final long serialVersionUID = 8007702021676649612L;
    @ApiModelProperty("idEn")
    private String idEn;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("法诉公司")
    private String companyShortName;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("证据类型")
    private String type;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("创建人")
    private String createdBy;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
