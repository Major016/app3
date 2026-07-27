package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcFriendMessage;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public interface PcFriendMessageMapper extends BaseMapper<PcFriendMessage> {

    @Select("select count(*) from t_pc_friend_message where wechat_time>=#{yesterday} and wechat_time<#{today} and tenant_id =#{tenantId} and msg_type !=90000 ")
    long countToday(@Param("today") Long today, @Param("yesterday") Long yesterday,@Param("tenantId") String tenantId);

    @Select("select message_id as messageId,wechat_friend_id as wechatFriendId,account_id as accountId,is_send as isSend,wechat_time as wechatTime," +
            "msg_type as msgType,is_recalled as isRecalled,content,user_name,cust_uid,cust_phone_sha256" +
            " from t_pc_friend_message where tenant_id=#{tenantId} and wechat_time>=#{yesterday} and wechat_time<#{today} and msg_type !=90000 order by message_id desc limit #{pageSize} OFFSET #{startIndex}")
    List<PcFriendMessage> loadByCondition(@Param("tenantId") String tenantId, @Param("today") Long today, @Param("yesterday") Long yesterday, @Param("startIndex") Integer startIndex, @Param("pageSize") Integer pageSize);
}
