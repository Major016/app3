package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OutSourceType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @Author: lei.huang
 * @Date: 2018/9/21 15:53
 * @Description:委外方修改入参
 */
@Data
public class ModifyOutsourceRequest {

    @ApiModelProperty("用户Id")
    @NotNull(message = "{id.is.required}")
    private Long id;

    @ApiModelProperty(notes = "委外方")
    private String outsName;

    @ApiModelProperty(notes = "机构类型")
    private OutSourceType outSourceType;

    @ApiModelProperty(notes = "详细地址")
    private String outsAddress;

    @ApiModelProperty(notes = "联系人")
    private String outsContacts;

    @ApiModelProperty(notes = "联系电话")
    private String outsPhone;

    @ApiModelProperty(notes = "邮箱")
    private String email;

    @Size(max = 1000, message = "备注不能超过1000个字符")
    @ApiModelProperty(notes = "备注")
    private String outsRemark;

    @ApiModelProperty("地区列表 以“，”隔开")
    private String areaCodeIds;

    @ApiModelProperty("委外方状态")
    private CommonState outsourceStatus;

    @ApiModelProperty(notes = "区域ID")
    private Long areaId;
}
