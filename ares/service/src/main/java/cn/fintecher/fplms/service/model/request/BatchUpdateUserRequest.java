package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BatchUpdateUserRequest {

    /**
     * 用户id数组
     */
    @NotEmpty(message = "用户id不能为空")
    private List<Long> userIdList;

    /**
     * 机构id
     */
    private Long deptId;

    /**
     * 人员类型code,从常量表中取得
     */
    private String userTypeCode;

    /**
     * 模块code,从常量表中取得
     */
    private String moduleCode;

    /**
     * 分案开关,枚举值OPEN、CLOSE
     */
    private SwitchState caseSwitch;

    /**
     * 分案系数
     */
    private BigDecimal proportion;
   //是否为管理员
    private Integer isAdmin;
    //用户状态
    private ProfessionalStatus userStatus;

    /**
     * 辅助类型
     */
    private CallAssistType callAssistType;

}
