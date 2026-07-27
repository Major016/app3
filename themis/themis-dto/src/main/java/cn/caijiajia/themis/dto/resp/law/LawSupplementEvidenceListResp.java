package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * LawSupplementEvidenceListResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "LawSupplementEvidenceListResp", description = "补充证据列表响应")
@Data
public class LawSupplementEvidenceListResp implements Serializable {
    private static final long serialVersionUID = -298225766907333671L;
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
    @ApiModelProperty("Bpm审批申请号")
    private String bpmNo;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("创建人")
    private String createdBy;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}