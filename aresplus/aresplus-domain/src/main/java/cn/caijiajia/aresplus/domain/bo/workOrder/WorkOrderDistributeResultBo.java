package cn.caijiajia.aresplus.domain.bo.workOrder;

import lombok.Data;

/**
 * WorkOrderDistributeResultBo
 *
 * @author shijianpeng
 */
@Data
public class WorkOrderDistributeResultBo {
    /**
     * 是否需要创建【投诉材料上传】
     */
    private boolean isNeedCreateComplaintFileUpload;
}