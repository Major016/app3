package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.entity.domain.UserTagApply;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserTagToOut {
    @ApiModelProperty(value = "用户标签")
    private UserTag userTag;
    @ApiModelProperty(value = "用户标签申请")
    private UserTagApply userTagApply;

}
