package cn.caijiajia.collectionchannel.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * baseResp
 *
 * @author shijianpeng
 */
@ApiModel("基础响应")
@Data
public class BaseResp implements Serializable {
    private static final long serialVersionUID = 267088633477845411L;
    @ApiModelProperty("响应码")
    private Integer responseCode;
    @ApiModelProperty("响应消息")
    private String responseMsg;

    /**
     * 成功
     *
     * @param t t
     * @return T
     */
    public static <T extends BaseResp> T success(T t) {
        t.setResponseCode(ResponseCode.OK.getCode());
        t.setResponseMsg(BaseResp.ResponseCode.OK.getMsg());
        return t;
    }

    /**
     * 租户不支持
     *
     * @param t   t
     * @param <T> <T>
     * @return T
     */
    public static <T extends BaseResp> T notSupport(T t) {
        t.setResponseCode(ResponseCode.NOT_SUPPORT.getCode());
        t.setResponseMsg(BaseResp.ResponseCode.NOT_SUPPORT.getMsg());
        return t;
    }

    /**
     * 自定义业务错误
     *
     * @param t         t
     * @param customMsg customMsg
     * @param <T>       <T>
     * @return T
     */
    public static <T extends BaseResp> T customMsg(T t, String customMsg) {
        t.setResponseCode(ResponseCode.CUSTOM_BUSINESS.getCode());
        t.setResponseMsg(customMsg);
        return t;
    }

    /**
     * 响应
     *
     * @param t            t
     * @param responseCode responseCode
     * @param <T>          <T>
     * @return T
     */
    public static <T extends BaseResp> T resp(T t, ResponseCode responseCode) {
        t.setResponseCode(responseCode.getCode());
        t.setResponseMsg(responseCode.getMsg());
        return t;
    }

    /**
     * 响应
     *
     * @param t            t
     * @param responseCode responseCode
     * @param responseMsg  responseMsg
     * @param <T>          <T>
     * @return T
     */
    public static <T extends BaseResp> T resp(T t, Integer responseCode, String responseMsg) {
        t.setResponseCode(responseCode);
        t.setResponseMsg(responseMsg);
        return t;
    }

    /**
     * 响应码
     */
    public enum ResponseCode {
        /**
         * 成功
         */
        OK(200, "成功"),
        /**
         * 租户不支持
         */
        NOT_SUPPORT(11000001, "此租户不支持当前操作，请联系系统管理员！"),
        /**
         * 请求已在处理中
         */
        BUSY_OPERATOR(11000002, "当前操作正在处理中，请勿频繁提交！"),
        /**
         * 自定义业务错误码（PS：业务无需区分错误码，可直接使用此错误码，不同文案）
         */
        CUSTOM_BUSINESS(11000003, ""),
        /**
         * 系统异常
         */
        SYSTEM_ERROR(11000004, "系统异常，请联系系统管理员！"),
        /**
         * 外部客户号不存在
         */
        CHANNEL_CUST_NO_ERROR(11000005, "外部客户号不存在，请联系系统管理员！"),
        /**
         * 数禾归因不存在
         */
        SPECIAL_CODE_ERROR(11000006, "数禾归因不存在，请联系系统管理员！"),
        /**
         * 请求超时
         */
        TIME_OUT_ERROR(11000007, "系统请求超时，请稍后重试！"),
        ;

        /**
         * 应用码（2位,channel固定11）+ 功能码（3位）+ 业务错误码（3位)
         */
        private final Integer code;
        private final String msg;

        ResponseCode(Integer code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public Integer getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }
}
