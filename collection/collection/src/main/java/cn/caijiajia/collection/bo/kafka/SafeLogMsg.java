package cn.caijiajia.collection.bo.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 *
 * 审计日志消息体
 *
 * @author changyong
 * @date 2020/9/17 | 7:21 下午
 *
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SafeLogMsg {

    private Date timestamp;
    private String uid;
    private String clientIp;
    private String eventType;
    private String eventResult;
    private String username;
    private Integer overdueDays;

}
