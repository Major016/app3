package cn.caijiajia.themis.dto.req.law;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * The type Law contract info query req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/5
 */
@Data
@ApiModel(value = "LawContractInfoQueryReq",description = "协议信息查询请求")
public class LawContractInfoQueryReq extends PageReq {

    private static final long serialVersionUID = -5573087378392524436L;

    @ApiModelProperty("协议编号")
    private String contractNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("协议类型")
    private String contractType;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("签章开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date signStartTime;

    @ApiModelProperty("签章结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date signEndTime;

}
