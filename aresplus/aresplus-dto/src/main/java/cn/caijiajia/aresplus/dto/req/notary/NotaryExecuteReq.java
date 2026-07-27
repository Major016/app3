package cn.caijiajia.aresplus.dto.req.notary;

import lombok.Data;

import java.util.List;

/**
 * @author admin
 */
@Data
public class NotaryExecuteReq {

    /**
     * 赋强业务标识(创建赋强业务时返回的busId)
     */
    private String fqBusId;

    /**
     * 是否申请执行时债转
     * 1、申请法院执行未债转，传值0
     * 2、申请法院执行已债转，传值1
     */
    private String fysqzxrFlag;

    /**
     * 执行证书债权人ID，若申请执行证书时没有债转，传值保持与赋强债权人id一致
     */
    private String zxzszqrId;

    /**
     * 法院申请执行人ID
     * 1、申请法院执行未债转，该字段不传
     * 2、申请法院执行已债转，传值：法院申请执行立案的机构ID
     */
    private String fysqzxrId;

    /**
     * 逾期日期
     */
    private String yqrq;

    /**
     * 欠款总额
     */
    private String sqzxzsqk;

    /**
     * 利息余额清贷利息固定传值0.00
     */
    private String sqzxzslx;

    /**
     * 本金余额（清贷本金）
     */
    private String sqzxzsbj;

    /**
     * 违约金余额（清贷违约金），固定传值0.00
     */
    private String sqzxzswyj;

    /**
     * 其他费用余额（清贷其他费用），固定传值0.00
     */
    private String sqzxzsqtfy;

    /**
     * 申请执行证书欠款暂计日期
     */
    private String sqzxzsqkzjrq;

    /**
     * 贷款银行的放款凭证文件标识
     */
    private List<String> fkpzFid;

    /**
     * 代偿证明及代偿债权清单、代偿通知及短信电子送达记录和电子账单文件标识
     */
    private List<String> dzzdFid;

    /**
     * 其他证明材料（债转协议+债转通知+受让人基础资料）文件标识
     */
    private List<String> qtclFid;

    /**
     * 固定传值：1
     */
    private String applyFormAutoFlag;
}
