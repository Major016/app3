package cn.caijiajia.collection.common.req.bairong;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 百荣案件上传和更新请求参数
 *
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongCaseReq {

    /**
     * 账户标识，由数据方分配
     */
    private String apiCode;

    /**
     * tokenid标识，由登录接口生成
     */
    private String tokenid;

    /**
     * 请求数据
     */
    private String jsonData;

    /**
     * 请求数据
     */
    private JsonData param;

    /**
     * 校验码，MD5(jsonData+MD5(apiCode+tokenid))注：MD5为32位小写
     */
    private String checkCode;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class JsonData {

        private List<Info> info;

        /**
         * 案件上传字段传caseAdd
         */
        private String method;

        /**
         * 专案名称
         */
        private String specialCaseName;

        /**
         * 上传至案件池（2、人工3、委外4、司法5、待处理）
         */
        private Integer uploadTo;

        /**
         * 模板编号
         */
        private String modelNumber;

        /**
         * 案源机构ID
         */
        private Integer sourceCompanyId;

        /**
         * 策略编号
         */
        private String strategyNumber;

        /**
         * 1自动执行，2手动触发，默认1
         */
        private Integer isAutoRunStrategy;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Info {

        /**
         * 案件编号，编号需保证唯一，需要年月日+唯一标识；例如：20210112SH123456
         */
        private String caseNumber;

        /**
         * 客户姓名
         */
        private String customerName;

        /**
         * 身份证号
         */
        private String idCard;

        /**
         * 借据编号
         */
        private String evidenceNumbe;

        /**
         * 手机，以+86或者(86)或者(0086)开头的11位正常手机号码
         */
        private String phone;

        /**
         * 逾期应还总额，最大为9位的六位小数
         */
        private BigDecimal debtAmount;

        /**
         * 逾期开始日期（yyyy-MM-dd），例如2021-05-15
         */
        private String overdueDate;

        /**
         * 预计人工业务截止日期（yyyy-MM-dd），例如2021-05-15
         */
        private String expirationDate;

        /**
         * 其余自定义字段（通用业务模板中的自定义字段）
         */
        private String otherCustomFields;

        /**
         * 性别
         */
        private String gender;

        /**
         * 据还款日天数
         */
        private String repaymentdays;
    }
}
