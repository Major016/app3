package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CommonFlag;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 联系人停催校验响应
 *
 * @author shijianpeng
 */
@ApiModel("联系人停催校验响应")
@Data
public class PersonalContactStopCheckResp implements Serializable {
    private static final long serialVersionUID = -7212877216311409611L;
    /**
     * 是否可以停催联系人：1-是，0-否
     *
     * @see CommonFlag
     */
    @ApiModelProperty("是否可以停催联系人：1-是，0-否")
    private Integer canStopPersonalContact;
}
