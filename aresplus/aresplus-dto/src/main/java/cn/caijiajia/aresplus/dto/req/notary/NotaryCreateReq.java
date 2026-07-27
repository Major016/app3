package cn.caijiajia.aresplus.dto.req.notary;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author admin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NotaryCreateReq {

    /**
     * 公证书回调地址
     */
    private String notifyUrl;

    /**
     * 借款人单笔借款对应的借据号/订单号/业务编号，方便异常业务排查
     */
    private String iouid;

    /**
     * 产品标签，API开通时提供，按照约定固定传值。110100
     */
    private String prodcut;

    /**
     * 赋强公证事项，还款协议场景固定传值：3
     */
    private String fqgzsx;

    /**
     * 初始债权人名称，签署委托担保合同的融担公司
     */
    private String cszqrmc;
    /**
     * 赋强债权人id
     * 1、赋强时无债转，则赋强债权人=初始债权人；
     * 2、赋强时有债转，则赋强债权人=受让人
     */
    private String fqzqrid;

    private Borrower borrower;

    private MeterialId meterialIds;

    private BorrowerContract borrowerContract;

    /**
     * 固定传值：1
     */
    private String applyFormAutoFlag;

    /**
     * 固定传值：1
     */
    private String sendAcceptSM;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Borrower{
        private String name;

        private String cardNo;

        private String mobile;

        private String nation;

        private String addr;

        private String otherMobile;

        /**
         * 借款人身份证正面图片文件标识
         */
        private String frontFid;

        /**
         * 借款人身份证反面图片文件标识
         */
        private String reverseFid;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MeterialId{
        private List<String> borrowFid;
        private List<String> ensureFid;
        private List<String> qtclFid;
        private List<String> repaymentFid;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class BorrowerContract{

        /**
         * 债权文书名称，固定传值：还款协议
         */
        private String zqwsmc;

        /**
         * 委托担保合同编号
         */
        private String zqwsbh;

        /**
         * 借款合同本金总额
         */
        private String ydbjze;

        /**
         * 贷款综合年化利率（不支持大于24%），不传%。 比如：22.1%，传22.10
         */
        private String dkll;

        /**
         * 还款协议的签订日期，可以用提交业务的当天日期。格式：2022-6-19
         */
        private String zqwsqsrq;

        /**
         * 还款协议签署方式
         * 1：公证处发送短信，在公证处签署还款协议
         * 2：借款人在平台签署还款协议后推送给公证处
         */
        private String hkxyFlag;

        /**
         * 原合同名称
         * 该模式下，请传值：委托担保合同的完整名称，不需要《》
         */
        private String hkxyyhtmc;

        /**
         * 还款协议累计欠款总额，传值校验是否符合如下规则：还款协议累计欠款总额=还款协议本金+还款协议利息+还款协议违约金+还款协议其他费用。
         */
        private String hkxyljqkze;

        /**
         * 清贷本金
         */
        private String hkxybj;

        /**
         * 清贷利息（据实传值，但年化综合息费率必须不得超过24%，否则会导致公证无效）
         */
        private String hkxylx;

        /**
         * 清贷违约金，固定传值：0.00
         */
        private String hkxywyj;

        /**
         * 该场景无其他费用，固定传值：0.00
         */
        private String hkxyqtfy;

        /**
         * 还款协议还款总额（即催员与客户协商后需要偿还的债务总额），传值校验是否符合如下规则：还款协议还款总额=每期应还款金额的合计。
         */
        private String hkxyhkze;

        /**
         * 还款计划
         */
        private List<Hkjh> hkjh;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Hkjh{
        private String qs;
        private String hkrq;
        private String mqhkje;
    }
}
