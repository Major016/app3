package cn.caijiajia.aresplus.domain.bo.notary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 * @date 2023/05/22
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
