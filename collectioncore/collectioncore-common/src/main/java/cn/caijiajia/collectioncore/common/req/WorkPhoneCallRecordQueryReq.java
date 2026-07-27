package cn.caijiajia.collectioncore.common.req;


import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkPhoneCallRecordQueryReq {

    /**
     * callId
     */
    private String callId;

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

    /**
     * 租户
     */
    private String tenant;

    /**
     * 密钥
     */
    private String appSecret;

    /**
     * 用户名
     */
    private String accountName;


}
