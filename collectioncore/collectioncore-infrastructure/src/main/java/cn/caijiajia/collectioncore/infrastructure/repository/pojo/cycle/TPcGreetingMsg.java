package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.persistence.Table;
import java.sql.Timestamp;

/**
 *log_id
varchar(32)
否
主键
tenant_id
varchar(50)
否
租户ID
stranger_id
varchar(50)
否
陌生人ID
work_wechat_id
varchar(50)
否
工作微信的微信ID（微信的ID)
wechat_account_id
varchar(50)
否
工作微信ID（奥创数据库ID)
content
varchar(512)
否
打招呼的消息内容
is_send
bool
否
是否发送
type

smallint
否
打招呼类型
1. 好友请求
2. 对回复的回复
3. 对请求的回复

greeting_time
long
否
打招呼时间（或回复时间）
create_time
timestamp
否
这个消息记录到我们系统的时间
remark
varchar(200)
是
备注字段，这个字段不影响微信上好友真实的备注，只是在客服端做展示
备注格式：客户姓名+客户号+联系人社会关系+联系人手机号后四位
task_id
varchar(128)
否
打招呼任务ID
cust_uid
varcahr(500)
是
客户 uid（主动打招呼才有）
cust_phone_sha256
varcahr(500)
是
联系人手机号 sha256（主动打招呼才有）
user_name
varcahr(500)
是
工作微信保管者
 * @author sukailiang
 * @version 1.0
 * @date 2022/11/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "T_PC_GREETING_MSG")
public class TPcGreetingMsg {

    private String msg_id;
    private String tenant_id;
    private String stranger_id;
    private String work_wechat_id;
    private String wechat_account_id;
    private String content;
    private Boolean is_send;
    private Integer type;
    private Long msg_time;
    private Timestamp create_time;
    private String task_id;
    private String cust_uid;
    private String cust_phone_sha256;
    private String user_name;
}
