package cn.caijiajia.aresjob.job.context;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 扣款结果Context
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TenantDeductResultContext extends CollectionContext {
    /**
     * deductNo
     */
    private List<String> deductNoList;
}
