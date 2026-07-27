package cn.caijiajia.collection.common.resp.bairong;

import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 百融查询通话记录/短信催记详情接口响应参数
 *
 * @author admin
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BaiRongDetailQueryResp {

    /**
     * 响应码
     */
    private String code;

    /**
     * 响应码说明
     */
    private String message;

    /**
     * 流水号
     */
    private String swiftNumber;

    private Result data;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class Result {

        private List<CallBackResp> callBackList;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class CallBackResp {

        /**
         * 催记唯一标识
         */
        private String operationId;

        /**
         * 数禾uid
         */
        private String uid;

        /**
         * 数禾客户号
         */
        private String cusNo;

        /**
         * 批次号
         */
        private String batchNo;

        /**
         * 服务类型:区分服务是还款提醒、逾期催收。N-还款提醒，A-逾期催收
         */
        private String serviceType;

        /**
         * 外部机构名称
         */
        private String sourceName;

        /**
         * 外部机构代码
         */
        private String sourceCode;

        /**
         * 催收类别区分是AI催收、人工催收保存码值：1-AI催收、2-人工催收
         */
        private Integer collectionCategory;

        /**
         * 该次催收动作的发生时间
         */
        private Date collectionAt;

        /**
         * 交互方式保存码值：VOICE-语音，MSG-短信，OTHER-其他
         */
        private String collectionType;

        /**
         * 交互方向：保存码值：1—呼出/发送,2—呼入/回复
         */
        private Integer collectionDirection;

        /**
         * 联系人姓名
         */
        private String contactName;

        /**
         * 联系人电活
         */
        private String contactMobile;

        /**
         * 联系人关系保存码值：1-本人、2-一般、3-紧急联系人、4-其他
         */
        private Integer contactRelationShip;

        /**
         * 结果代码
         */
        private String collectionResultCode;

        /**
         * 结果代码描述
         */
        private String collectionResultDesc;

        /**
         * 作业人员
         */
        private String operator;

        /**
         * 内容：语音对话内容，或短信发送内容等
         */
        private String collectionContent;

        /**
         * 号码状态码
         */
        private String phoneResultCode;

        /**
         * 号码结果描述
         */
        private String phoneResultDesc;

        /**
         * 通话时长，通话时长互传内容为具体秒数对于接通并有交互的语音通话，需要回传通话时长
         */
        private Integer duration;

        /**
         * 标签实时标签
         */
        private String label;

        /**
         * 承诺还款时间
         */
        private Date promisePayTime;

        /**
         * 名单接收时间
         */
        private Date customerReceiveTime;

        /**
         * 机器人的固话号码
         */
        private String callerMobile;

        /**
         * 录音文件地址
         */
        private String recordingUrl;
    }
}

