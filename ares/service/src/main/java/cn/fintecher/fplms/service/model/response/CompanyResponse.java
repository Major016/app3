package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonState;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author SunHao
 * @Date 2018/09/04
 * @Description 公司
 */
@Data
public class CompanyResponse {

    @ApiModelProperty("公司ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("公司名字")
    private String companyName;

    @ApiModelProperty("公司Code码")
    private String companyCode;

    @ApiModelProperty("公司地址")
    private String companyAddress;

    @ApiModelProperty("公司电话")
    private String companyPhone;

    @ApiModelProperty("公司状态")
    private CommonState companyStatus;

    @ApiModelProperty("备用字段")
    private String companyField;

    @ApiModelProperty("操作时间")
    private Date createTime;

    @ApiModelProperty("操作人")
    private String operator;

}
