package cn.caijiajia.collection.common.resp.yundianmao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 上午10:21
 * @Description: 账号密码获取token返回结构体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class GetCaseResp {

    private boolean success;

    /**
     * 返回说明
     */
    private String msg;

    private List<DataResp> data;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class DataResp {
        private String batchNo;
        private String caseStatus;
        private String aCaseId;
        private String name;
        private String age;
        private String gender;
        private String idNo;
        private String mobile;
        private String loanInstitutions;
        private String totalPenalty;
        private String overdueDates;
        private String delegateAmount;
        private String loanProductName;
        private String endTime;
    }

}




