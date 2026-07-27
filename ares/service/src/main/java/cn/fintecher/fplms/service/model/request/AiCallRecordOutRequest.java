
package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * AI催记外部请求
 *
 * @author shijianpeng
 */
@Data
public class AiCallRecordOutRequest implements Serializable {
    private static final long serialVersionUID = -7716999978440949392L;
    /**
     * 客户uid
     */
    private String uid;
    /**
     * 呼叫时间-开始
     */
    @JSONField(format = DateUtils.YMDHMS2)
    private Date callBeginTime;
    /**
     * 呼叫时间-结束
     */
    @JSONField(format = DateUtils.YMDHMS2)
    private Date callEndTime;
    /**
     * 沟通结果
     */
    private List<String> communicationResult;
    /**
     * 呼叫状态
     */
    private List<String> status;
    /**
     * 页码
     */
    private Long pageNo;
    /**
     * 页面大小
     */
    private Long pageSize;
    /**
     * 排序条件
     */
    private String sortCondition;

    /**
     * 排序条件
     */
    public enum SortCondition {
        /**
         * 呼叫时间
         */
        CALL_TIME("call_time");

        SortCondition(String code) {
            this.code = code;
        }

        private final String code;

        public String getCode() {
            return code;
        }
    }

}
