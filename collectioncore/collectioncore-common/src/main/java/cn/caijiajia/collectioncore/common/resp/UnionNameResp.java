package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-03-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UnionNameResp {

    private String unionName;

    private String unionIdentity;

    private String unionPageCode;
}
