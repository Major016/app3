package cn.fintecher.fplms.common.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundCoreStageOrderReq {

    private String bank;
    private String orderNo;
    private String uid;
    private String assetId;
}
