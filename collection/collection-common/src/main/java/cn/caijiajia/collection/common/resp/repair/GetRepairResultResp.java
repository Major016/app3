package cn.caijiajia.collection.common.resp.repair;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author xun.wang
 * @description VerifyPhoneRepairReq
 * @date 2021/3/10 下午4:37
 */
@Data
@NoArgsConstructor
public class GetRepairResultResp {

    private String repairBatchStatus;

    private String repairTime;

    private List<RepairDetailData> repairDatas;

    @Data
    @NoArgsConstructor
    public static class RepairDetailData{
        private String repairStatus;
        private String idCard;
        private String userName;
        private String caseNo;
        private Integer resultListNumber;
    }
}
