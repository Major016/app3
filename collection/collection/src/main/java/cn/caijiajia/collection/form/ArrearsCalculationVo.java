package cn.caijiajia.collection.form;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@ApiModel(value = "催收查账系统欠款试算详情")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArrearsCalculationVo {
    private String orderNo;

    private String exceedStatus;

    private String amount;

    private List<StagePlanVo> stagePlanList;
}
