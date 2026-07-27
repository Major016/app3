package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * SupplierConnectRateDto
 * @author qiumingli3368
 * @date 2024/6/26 16:02
 */
@Data
public class SupplierConnectRateDto {

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;

    /**
     * 链接率
     */
    private BigDecimal connectRate;
}
