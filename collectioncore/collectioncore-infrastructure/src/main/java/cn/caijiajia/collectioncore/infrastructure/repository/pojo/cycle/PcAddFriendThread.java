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
 * @date 2022/11/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "T_PC_ADD_FRIEND_THREAD")
public class PcAddFriendThread {

    private String threadId;

    private String tenantId;

    private String talker;

    private String encryptTalker;

    private String encryptTalkerMd5;

    private String wechatAccountId;

    private String name;

    private String avatar;

    private Date createTime;

    private Date updateTime;

}
