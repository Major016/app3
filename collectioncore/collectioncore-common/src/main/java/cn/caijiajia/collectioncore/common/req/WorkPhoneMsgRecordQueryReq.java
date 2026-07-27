package cn.caijiajia.collectioncore.common.req;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneMsgRecordQueryReq {
    /**
     * taskId
     */
    private String taskId;

    /**
     * 查询开始时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date from;

    /**
     * 查询结束时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date to;
}
