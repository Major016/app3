package cn.caijiajia.themis.dto.req.asset;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * AssetBatchInfoQueryReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetBatchInfoQueryReq", description = "批次信息查询请求")
public class AssetBatchInfoQueryReq extends PageReq {
    private static final long serialVersionUID = 6996586987468997601L;
    @ApiModelProperty("资产包批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("状态")
    private String batchStatus;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("创建开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdStartTime;

    @ApiModelProperty("创建结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdEndTime;

    @ApiModelProperty("封包开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date packetStartTime;

    @ApiModelProperty("封包结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date packetEndTime;

    @ApiModelProperty("出让开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date soldStartTime;

    @ApiModelProperty("出让结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date soldEndTime;
}
