package cn.fintecher.fplms.common.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: qijigui
 * @CreateDate: 2019/2/25 17:35
 * @Description:
 */
@Data
public class SystemLogModel {

    @ApiModelProperty(notes = "客户端IP")
    private String clientIp;

    @ApiModelProperty(notes = "操作人")
    private String operator;

    @ApiModelProperty(notes = "创建时间")
    private Date operateTime;

    @ApiModelProperty(notes = "描述")
    private String remark;

    @ApiModelProperty(notes = "请求执行时间")
    private String exeTime;

    @ApiModelProperty(notes = "执行方法")
    private String exeMethod;

    @ApiModelProperty(notes = "操作类型")
    private String exeType;

    @ApiModelProperty(notes = "备用字段")
    private String field;

    @ApiModelProperty(notes = "公司code码")
    private String companyCode;

    @ApiModelProperty(notes = "创建时间")
    private Date createTime;

    @ApiModelProperty(notes = "创建人Id")
    private Long operatorId;

    @ApiModelProperty(notes = "创建人姓名")
    private String operatorRealName;

}
