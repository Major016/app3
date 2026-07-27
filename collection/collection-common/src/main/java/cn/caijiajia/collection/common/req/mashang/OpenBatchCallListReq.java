package cn.caijiajia.collection.common.req.mashang;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 马上AI添加名单启动外呼任务请求体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OpenBatchCallListReq {
    private String taskCode;

    private List<OpenCallListDTO> list;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class OpenCallListDTO {
        private String name;

        private String audioRecordCode;

        private String phoneNumber;

        private Object extendInfos;

        private String callbackUrl;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class TaskInfoBO {

        @JSONField(serialize = false)
        private Long id;

        @JSONField(serialize = false)
        private String audioRecordCode;

        private String name;

        @JSONField(serialize = false)
        private String phoneNumber;

        private String gender;

        private String loanDate;

        private String bankCode;

        private String repDate;

        private String ovdDay;

        private String amount;
    }

}
