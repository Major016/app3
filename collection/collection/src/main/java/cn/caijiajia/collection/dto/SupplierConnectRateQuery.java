package cn.caijiajia.collection.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * SupplierConnectRateQuery
 * @author qiumingli3368
 * @date 2024/6/26 16:02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplierConnectRateQuery {

    private String supplier;

    private String phoneCircuitPrefix;

    private Date startDate;

    private Date endDate;
}
