package cn.fintecher.fplms.service.job.sendmessage;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;

@Data
public class MessageMqEntity implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * id
     */
    private Long id;
    /**
     * 客户uid
     */
    private String uid;
    /**
     * 可调整金额（默认值展示逾期总金额，在发送消息时这个变量可以编辑
     */
    private BigDecimal amountStr;
    /**
     * 客户姓名
     */
    private String name;
    /**
     * 客户逾期总金额
     */
    private BigDecimal debtSumFee;
    /**
     * 客户号
     */
    private String customerCode;
    /**
     * 逾期天数
     */
    private BigInteger dpd;
    /**
     * 联系电话
     */
    private String recMobile;
    /**
     *
     */
    private String trigger;
    /**
     * 逾期日期（年-月-日）
     */
    private String delqDate;
    /**
     * 逾期日期（年-月-日）
     */
    private String gracedate;
    /**
     * 客户总欠款金额
     */
    private BigDecimal totalLoanAmountFee;
    /**
     * 请求顺序
     */
    private String reqSerial;
    /**
     * 号码新旧类型
     */
    private String type;
    /**
     * 最近接通时间
     */
    private Date updatedAt;
    /**
     * 模板内容
     */
    private String templateContent;
    /**
     * 模板名称
     */
    private String templateName;
    /**
     * 进线电话
     */
    private String servNum;
    /**
     * 社会关系
     */
    private String socialRelation;
    /**
     * 联系人姓名
     */
    private String contName;
    /**
     * 模板
     */
    private String smsTemplate;
    @Override
    public String toString() {
        return "MessageMqEntity{" +
                "id=" + id +
                ", uid='" + uid + '\'' +
                ", amountStr=" + amountStr +
                ", name='" + name + '\'' +
                ", debtSumFee=" + debtSumFee +
                ", customerCode='" + customerCode + '\'' +
                ", dpd=" + dpd +
                ", recMobile='" + recMobile + '\'' +
                ", trigger='" + trigger + '\'' +
                ", delqDate='" + delqDate + '\'' +
                ", gracedate='" + gracedate + '\'' +
                ", totalLoanAmountFee=" + totalLoanAmountFee +
                ", reqSerial='" + reqSerial + '\'' +
                ", type='" + type + '\'' +
                ", updatedAt=" + updatedAt +
                ", TemplateContent='" + templateContent + '\'' +
                ", servNum='" + servNum + '\'' +
                '}';
    }
}
