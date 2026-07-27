package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcAddFriendSend;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public interface PcAddFriendSendMapper extends BaseMapper<PcAddFriendSend> {

    @Select("select send_id as sendId,create_by as accountId,add_time as addTime,keywords,greeting_words as greetingWords,is_send as isSend,thread_id as threadId,create_date as createDate" +
            " from t_pc_add_friend_send where tenant_id=#{tenantId} and create_date>=#{yesterday} and create_date<#{today}")
    List<PcAddFriendSend> loadByCondition(@Param("tenantId") String tenantId, @Param("today") Date today, @Param("yesterday") Date yesterday);
}
