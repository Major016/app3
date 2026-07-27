package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;


/**
 * @Author: qijigui
 * @Date: 2018-09-05 18:04
 * @Description:
 */
@Data
public class ModifyUserRequestBase extends CreateUserRequestBase {

    @ApiModelProperty("用户Id")
    @NotNull(message = "{id.is.required}")
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
