package cn.caijiajia.aresplus.dto.req.approval;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 我的申请
 *
 * @author shijianpeng
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ApprovalMyRecordReq extends PageRequest {
    private static final long serialVersionUID = 1601193097350674458L;
    @ApiModelProperty("用户Id")
    private Long userId;
    @ApiModelProperty("申请号")
    private String applyNo;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("批次号")
    private String batchNumber;
    @ApiModelProperty("申请类型")
    private List<String> applyCategory;
    @ApiModelProperty("申请人")
    private String applyRealName;
    @ApiModelProperty("申请时间开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyTimeStart;
    @ApiModelProperty("申请时间开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyTimeEnd;
    @ApiModelProperty("审核状态")
    private String applyStatus;
}
