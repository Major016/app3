package cn.caijiajia.collectionengine.bo;

import lombok.Data;

/**
 * 数禾入催策略分案依赖的离线特证
 *
 * @author shijianpeng
 */
@Data
public class CaseDecisionOfflineTagConfigBo {
    /**
     * 离线特征key
     */
    private String key;
    /**
     * 离线特征依赖周期
     */
    private Integer dependency;
}
