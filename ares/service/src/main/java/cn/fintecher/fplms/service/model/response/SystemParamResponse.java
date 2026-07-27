package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.util.Date;


/**
 * @Author: SunHao
 * @Description: 系统参数返回信息
 * @Date: 2018/9/5.
 */
@Data
public class SystemParamResponse {

    @ApiModelProperty(notes = "id")
    private long id;

    @ApiModelProperty(notes = "参数名称")
    private String paramName;

    @ApiModelProperty(notes = "参数值")
    private String paramValue;

    @ApiModelProperty(notes = "参数Code")
    private String paramCode;

    @ApiModelProperty(notes = "参数状态")
    private CommonState paramStatus;

    @ApiModelProperty(notes = "参数是否可修改")
    private CommonState paramSign;

    @ApiModelProperty(notes = "参数说明")
    private String description;

    @ApiModelProperty("更新人")
    private String updateRealName;

    @ApiModelProperty("更新时间")
    private Date updateTime;

}
