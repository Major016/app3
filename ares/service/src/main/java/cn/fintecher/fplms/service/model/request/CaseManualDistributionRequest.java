package cn.fintecher.fplms.service.model.request;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.DistributeCategory;
import cn.fintecher.fplms.common.enums.DistributeMode;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 手动分案的请求参数
 * @Date 2018/9/17
 */
@Data
public class CaseManualDistributionRequest {

    @ApiModelProperty(value = "分析ID")
    private String analyseId;

    @ApiModelProperty(value = "任务id")
    private List<Long> caseIds;

    @ApiModelProperty(value = "案件ID")
    private List<Long> caseAssistIds;

    @ApiModelProperty(value = "催收员ID")
    private List<Long> userIds;

    @ApiModelProperty(value = "催收员分配数量")
    private List<Integer> distributeNumber;

    /**
     * 该属性只支持案件分配类型为到部门
     */
    @ApiModelProperty(value = "分配部门")
    private List<Long> deptIds;

    @ApiModelProperty(value = "案件分配类型")
    @NotNull(message = "{manualDistribution.distributeCategory.is.required}")
    private DistributeCategory distributeCategory;

    @ApiModelProperty(value = "是否永久分案")
    @NotNull(message = "{manualDistribution.commonFlag.is.required}")
    private CommonFlag commonFlag;

    @ApiModelProperty(value = "分配策略")
    private DistributeMode distributeMode;

    @ApiModelProperty(value = "是否启用优先共债")
    private CommonFlag debt;

    @ApiModelProperty("催收天数(催收员和团队)")
    private Integer personalCollectionDays;

    /**
     * 案件确认的请求参数验证
     */
    public void confirmValid() {
        if (this.distributeCategory == DistributeCategory.TO_COLLECTOR) {
            if (Objects.isNull(this.userIds) || this.userIds.isEmpty()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "催收员不能为空");
            }

            if (Objects.isNull(this.distributeMode)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "分配策略不能为空");
            }
            if (this.distributeMode == DistributeMode.BY_CUSTOMIZE && (!Objects.equals(this.debt, CommonFlag.YES))) {
                int sum = this.distributeNumber.stream().mapToInt(e -> e).sum();
                if (sum != caseIds.size()) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "分配数量不符合规则");

                }
            }
        }
        if (this.distributeCategory == DistributeCategory.TO_DEPARTMENT) {
            if (Objects.isNull(this.deptIds) || this.deptIds.isEmpty()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "分配的部门不能为空");
            }
        } else {
            if (Objects.isNull(this.distributeNumber)
                    || this.distributeNumber.isEmpty()
                    || this.distributeNumber.size() != this.userIds.size()) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "分配数量不符合规则");
            } else {
                this.distributeNumber.stream().forEach(e -> {
                    if (Objects.isNull(e)){
                        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "分配数量不符合规则");
                    }
                });
            }
        }

    }

}
