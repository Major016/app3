package cn.caijiajia.aresplus.dto.model;

import lombok.Data;

import java.util.List;

/**
 * @author admin
 */
@Data
public class NotaryServiceStatusCallbackReq {
    /**
     * 借款人单笔借款对应的借据号/订单号/业务编号
     */
    private String ioUid;

    /**
     * 公证业务ID
     */
    private String busId;

    /**
     * 签署状态事件类型
     */
    private String eventType;

    /**
     * 业务状态Id
     */
    private String busStatus;

    /**
     * 业务回调版本，用于通讯异常时，如某笔业务回调延迟时，判断最新的业务状态回调。
     */
    private String busVersion;

    /**
     * 公证处对借款人提出异议的审核描述，仅申请执行证书时有数据
     */
    private String description;

    /**
     * 出证日期，仅公证业务状态为已出证时有数据。
     */
    private String notarizationTime;

    /**
     * 公证书的url地址，仅公证业务状态为已出证时有数据。
     */
    private String notarizationUrl;

    /**
     * 借款人提出异议时间，仅申请执行证书场景下有数据
     */
    private String dissentTime;

    /**
     * 借款人提出异议证明材料，仅申请执行证书场景下有数据
     */
    private List<String> dissentFileList;

    /**
     * 借款人提出异议原因，仅申请执行证书场景下有数据
     */
    private String dissent;

}
