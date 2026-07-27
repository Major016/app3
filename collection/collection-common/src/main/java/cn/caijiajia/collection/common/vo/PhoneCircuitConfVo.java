package cn.caijiajia.collection.common.vo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PhoneCircuitConfVo")
public class PhoneCircuitConfVo {

    /**
     * 数据库id
     */
    @ApiModelProperty(value = "数据库id")
    private Long id;

    /**
     * 线路前缀
     */
    @ApiModelProperty(value = "线路前缀")
    private String phoneCircuitPrefix;

    /**
     * 线路ip
     */
    @ApiModelProperty(value = "线路ip")
    private String phoneCircuitIp;

    /**
     * 供应商
     */
    @ApiModelProperty(value = "供应商")
    private String supplier;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private String status;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /**
     * 操作人
     */
    @ApiModelProperty(value = "操作人")
    private String operator;

    /**
     * 线路参数信息
     */
    private String phoneCircuitParams;

    /**
     * 业务线code
     */
    private String bizCode;
}
