package cn.caijiajia.aresplus.domain.bo.approval;

import cn.caijiajia.cloud.service.oss.api.common.OssStore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 审批扩展信息
 *
 * @author shijianpeng
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@OssStore(keys = "applyNo")
public class ApprovalExtraBo implements Serializable {
    private static final long serialVersionUID = -8412102445773507023L;
    /**
     * 审批号
     */
    private String applyNo;
    /**
     * 审批类型
     */
    private String applyCategory;
    /**
     * 数据
     */
    private String data;
    /**
     * 敏感数据
     */
    private String sensitiveData;
}
