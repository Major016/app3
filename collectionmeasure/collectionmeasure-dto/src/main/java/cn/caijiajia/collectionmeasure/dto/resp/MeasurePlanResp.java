package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 14:34
 */
@Data
public class MeasurePlanResp {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("方案名称")
    private String planName;

    @ApiModelProperty("方案code")
    private String planCode;

    @ApiModelProperty("场景")
    private String scene;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("生效日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date effectDate;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("频次")
    private String frequency;

    @ApiModelProperty("日期号")
    private Integer dateNo;

    @ApiModelProperty("公式")
    private String expression;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("操作时间")
    @JSONField( format= "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    @ApiModelProperty("创建时间")
    @JSONField( format= "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("计算日类型")
    private String calculationDayType;

    @ApiModelProperty("计算日")
    private Integer calculationDay;

    @ApiModelProperty("计算类型")
    private String calculateType;

    @ApiModelProperty("业务线")
    private String tenantCode;

    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;

}