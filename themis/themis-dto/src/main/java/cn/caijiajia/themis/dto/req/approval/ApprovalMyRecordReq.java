package cn.caijiajia.themis.dto.req.approval;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 我的申请
 *
 * @author shijianpeng
 */
@ApiModel(description = "我的申请请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class ApprovalMyRecordReq extends PageReq {
    private static final long serialVersionUID = -5617819354372687731L;
    @ApiModelProperty("申请号")
    private String applyNo;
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
