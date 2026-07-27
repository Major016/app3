package cn.caijiajia.aresplus.dto.resp.constant;


import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ConstantConfigResponse {
    @ApiModelProperty(notes = "id")
    private Long id;

    @ApiModelProperty(notes = "常量代码")
    private String paramCode;

    @ApiModelProperty(notes = "常量名称")
    private String paramName;


    @ApiModelProperty(notes = "常量状态(0 删除 1 启用)")
    private int paramStatus;

    @ApiModelProperty(notes = "常量值")
    private String paramValue;

    @ApiModelProperty(notes = "常量备注")
    private String description;

    @ApiModelProperty(notes = "父级常量代码")
    private String parentParamCode;


    @ApiModelProperty("创建时间")
//    @JsonFormat(pattern="yyyy-MM-dd hh:mm:ss",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("修改时间")
//    @JsonFormat(pattern="yyyy-MM-dd hh:mm:ss",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

}

