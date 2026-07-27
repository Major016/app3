package cn.caijiajia.collection.form;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@ApiModel(value = "催收查账系统分期计划详情")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanVo {
    private String stagePlanNo;

    private String repaymentDate;

    private String exceedStatus;

    private String amount;
}
