package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcAddFriendThread;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public interface PcAddFriendThreadMapper extends BaseMapper<PcAddFriendThread> {

    @Select("select wechat_account_id as wechatAccountId,talker" +
            " from T_PC_ADD_FRIEND_THREAD where thread_id=#{threadId} and tenant_id=#{tenantId}")
    PcAddFriendThread loadByThreadId(@Param("threadId") String threadId,@Param("tenantId") String tenantId);
}
