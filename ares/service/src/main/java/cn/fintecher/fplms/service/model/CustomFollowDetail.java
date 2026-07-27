package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.CustomFollowMode;
import cn.fintecher.fplms.common.enums.CustomFollowState;
import cn.fintecher.fplms.common.enums.CustomFollowType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/22
 * @Version: 1.0
 */
@Data
public class CustomFollowDetail {

    @ApiModelProperty(value = "编号")
    private Long id;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "账户号")
    private String accountNumber;

    @ApiModelProperty(value = "更新时间")
    private Date modifiedTime;

    @ApiModelProperty(value = "创建时间")
    private Date createdTime;

    @ApiModelProperty(value = "删除标识，字段值为”Y“或”N“")
    private String isDelete;

    @ApiModelProperty(value = "请求类型-出催/入催")
    private String caseType;

    @ApiModelProperty(value = "请求状态-待请求/已入催/请求失败")
    private String caseState;

    @ApiModelProperty(value = "请求方式-账户号/客户号")
    private String caseMode;

    @ApiModelProperty(value = "账户号/客户号")
    private String caseNumber;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    private String operatorName;

}
