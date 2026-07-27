package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * LawSupplementEvidenceListReq
 *
 * @author shijianpeng
 */
@ApiModel(value = "LawSupplementEvidenceListReq", description = "补充证据列表请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class LawSupplementEvidenceListReq extends PageReq {
    private static final long serialVersionUID = 4006882665079239536L;
    @ApiModelProperty("批次号")
    private String batchNo;
    @ApiModelProperty("法诉公司")
    private String companyShortName;
    @ApiModelProperty("债权主体")
    private String transferSubject;
    @ApiModelProperty("证据类型")
    private String type;
    @ApiModelProperty("Bpm审批申请号")
    private String bpmNo;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("创建时间-开始:yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;
    @ApiModelProperty("创建时间-结束：yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
}