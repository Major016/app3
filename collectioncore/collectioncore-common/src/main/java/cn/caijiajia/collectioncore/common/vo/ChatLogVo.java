package cn.caijiajia.collectioncore.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 20:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChatLogVo {
    private String bizSerial;
    private String callSerial;
    private String conversationId;
    private String role;
    private String beginTime;
    private String endTime;
    private String content;
    private String node;
    private String intention;
}
