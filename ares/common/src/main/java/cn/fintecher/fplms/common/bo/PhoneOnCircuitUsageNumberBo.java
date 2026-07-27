package cn.fintecher.fplms.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PhoneOnCircuitUsageNumberBo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PhoneOnCircuitUsageNumberBo {

    private String phone;

    private String phoneCircuitPrefix;

    private Integer count;
}
