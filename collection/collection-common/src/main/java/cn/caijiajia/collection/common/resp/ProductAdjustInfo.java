package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ProductAdjustInfo {

    private Integer etlId;

    private String uid;

    private String accountNo;

    private Integer productId;

    private Integer groupId;

    private String adjustInfo;

    private String batchNo;

    private String groupDesc;

    private String productDesc;

    private String mobile;

}
