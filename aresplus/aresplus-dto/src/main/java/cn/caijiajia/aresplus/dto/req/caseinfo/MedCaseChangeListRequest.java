package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 调解信息修改列表请求参数
 */
@Data
public class MedCaseChangeListRequest {

    private static final long serialVersionUID = 11000000L;

    @ApiModelProperty(notes = "客户号")
    private List<MedCaseChangeReq> reqList;

    /**
     * 修改列表参数
     */
    @Data
    public class MedCaseChangeReq {
        @ApiModelProperty(notes = "调解编号")
        @NotNull(message = "调解编号不能为空")
        private String medNo;

        @ApiModelProperty("分配状态")
        @NotNull(message = "分配状态不能为空")
        private String allotStatus;

        @ApiModelProperty("规则码")
        @NotNull(message = "分配状态不能为空")
        private String ruleCode;

        @ApiModelProperty("老调解员id")
        private Long oldMedOperatorId;

        @ApiModelProperty("老调解员名称")
        private String oldMedOperatorName;

        @ApiModelProperty("老组织id")
        private Long oldDeptId;

        @ApiModelProperty("新调解员id")
        @NotNull(message = "新调解员id不能为空")
        private Long newMedOperatorId;

        @ApiModelProperty("新调解员名称")
        @NotNull(message = "新调解员名称不能为空")
        private String newMedOperatorName;

        @ApiModelProperty("新组织id")
        @NotNull(message = "新组织id不能为空")
        private Long newDeptId;

        @ApiModelProperty("操作人id")
        @NotNull(message = "操作人id不能为空")
        private Long operatorId;

        @ApiModelProperty("操作人姓名")
        @NotNull(message = "操作人姓名不能为空")
        private String operatorName;

        @ApiModelProperty(value = "经办代号")
        private String handCode;

        @ApiModelProperty("过期时间")
        private Date expiryDate;
    }
}
