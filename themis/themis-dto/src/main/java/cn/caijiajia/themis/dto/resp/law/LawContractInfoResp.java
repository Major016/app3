package cn.caijiajia.themis.dto.resp.law;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The type Law contract info resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/26
 */
@Data
@ApiModel(value = "LawContractInfoResp",description = "协议信息查询响应实体")
public class LawContractInfoResp {
    @ApiModelProperty("协议记录主键id")
    private Long id;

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

    @ApiModelProperty("协议状态")
    private String contractStatus;

    @ApiModelProperty("签章时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date contractTime;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("操作人")
    private String updatedBy;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
