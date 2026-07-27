package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan
 * @date 2021/7/17 3:48 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectionGwConfigBo {

    /**
     * 报文网关appId
     */
    private String appId;

    /**
     * 报文网关
     */
    private String interfaceId;

}
