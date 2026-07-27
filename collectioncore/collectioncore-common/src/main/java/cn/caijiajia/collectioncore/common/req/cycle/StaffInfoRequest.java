package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "RecordingCheckRequest", description = "员工对象")
public class StaffInfoRequest {

    @NotNull
    @ApiModelProperty("员工id")
    private String id;

    @NotNull
    @ApiModelProperty("员工姓名")
    private String name;

    @NotNull
    @ApiModelProperty("员工邮箱")
    private String email;

    @ApiModelProperty("员工所属部门id")
    private String dept_id;

    @ApiModelProperty("员工直属上级员工编号，若无，则为''")
    private String manager;

    @ApiModelProperty("员工性别")
    private String gender;

    @ApiModelProperty("入职时间（yyyy-mm-dd）")
    private String hire_date;

    @ApiModelProperty("转正时间（yyyy-mm-dd）")
    private String probation_date;

    @ApiModelProperty("离职时间（yyyy-mm-dd）")
    private String terminate_date;

    @ApiModelProperty("是否离职，默认false")
    private boolean is_dimission;

    @ApiModelProperty("员工标签")
    private List<String> tag;

    @ApiModelProperty("员工角色：管理员，质检，主管，销售（默认）")
    private String role;

    public boolean getIs_dimission() {
        return is_dimission;
    }
}
