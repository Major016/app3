package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.service.enums.StopTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 联系人停催校验请求
 *
 * @author shijianpeng
 */
@ApiModel("联系人停催校验请求")
@Data
@ToString
public class PersonalContactStopCheckReq implements Serializable {
    private static final long serialVersionUID = 5847772366123574466L;
    /**
     * 停催联系人Id
     */
    @ApiModelProperty("停催联系人Id")
    @NotEmpty(message = "停催联系人Id不能为空")
    private List<Long> stopContIds;
    /**
     * 所有可见联系人Id
     */
    @ApiModelProperty("所有可见联系人Id")
    @NotEmpty(message = "所有可见联系人Id不能为空")
    private List<Long> allContIds;
    /**
     * 停催类型
     *
     * @see StopTypeEnum
     */
    @ApiModelProperty("停催类型")
    @NotBlank(message = "停催类型不能为空")
    private String stopType;
}
