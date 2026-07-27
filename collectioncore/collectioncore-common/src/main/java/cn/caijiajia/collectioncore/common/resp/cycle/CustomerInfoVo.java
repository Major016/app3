package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerInfoVo {

    //客户姓名
    private String customerName;

    //客户号
    private String caseNumber;

    //规则码
    private String ruleCode;

}
