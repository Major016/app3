package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.Table;
import java.util.Date;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "t_pc_friend_message")
public class PcFriendMessage {

    private String messageId;

    private String tenantId;

    private String wechatFriendId;

    private String wechatAccountId;

    private String accountId;

    private String synergyAccountId;

    private String content;

    private int msgType;

    private int msgSubType;

    private int msgId;

    private String msgSvrId;

    private boolean isSend;

    private boolean isDeleted;

    private Date deleteDate;

    private int sendStatus;

    private long wechatTime;

    private int origin;

    private boolean isRecalled;

    private String resultMsg;

    private String user_name;
    private String cust_uid;
    private String cust_phone_sha256;
}
