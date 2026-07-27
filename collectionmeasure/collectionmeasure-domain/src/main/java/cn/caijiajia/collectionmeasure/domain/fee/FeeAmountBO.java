package cn.caijiajia.collectionmeasure.domain.fee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 费用金额
 *
 * @author shijianpeng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeAmountBO implements Serializable {
    private static final long serialVersionUID = 1930394824914423708L;
    /**
     * 单价
     */
    private BigDecimal priceUnit;
    /**
     * 金额
     */
    private BigDecimal amount;
}
