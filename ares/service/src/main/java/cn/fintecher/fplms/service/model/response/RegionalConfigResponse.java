package cn.fintecher.fplms.service.model.response;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class RegionalConfigResponse {

    /**
     * id
     */
    @ApiModelProperty("ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private  long  id;
    /**
     * 大区名称
     */
    @ApiModelProperty("大区名称")
    private String areaName;
    /**
     * 大区编码
     */
    @ApiModelProperty("大区编码")
    private String areaCode;
    /**
     * 选择的城市
     */
    @ApiModelProperty("选择的城市")
    private String cityName;
    /**
     * 选择的城市
     */
    @ApiModelProperty("更新人姓名")
    private String  updateName;

    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    private Date updateTime;

    /**
     * 创建人名称
     */
    @ApiModelProperty("创建人名称")
    private Date operatorRealName;

    /**
     * 创建人id
     */
    @ApiModelProperty("创建人id")
    private Date operatorId;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createTime;

}
