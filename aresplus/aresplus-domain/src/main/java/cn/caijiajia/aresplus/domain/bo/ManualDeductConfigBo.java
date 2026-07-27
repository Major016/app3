package cn.caijiajia.aresplus.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/7/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualDeductConfigBo {

    /**
     * 全量扣款案件分组
     */
    private int customerBatchSize = 500;

    /**
     * 全量扣款订单分组
     */
    private int orderBatchSize = 500;

}
