package cn.caijiajia.collection.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author j_gong
 * @date 2018/4/14 下午3:14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FocusLoanOrderRiskResp {
    private Integer etlId;
    private String uid;
    private String orderNo;
    private String riskLevel;
    private String batchNo;
    private Date day;
    private Date createAt;
    private Date updateAt;
}
