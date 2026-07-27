package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.TPcGreetingMsg;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public interface TPcGreetingMsgMapper extends BaseMapper<TPcGreetingMsg> {

    @Select("select msg_id, tenant_id, stranger_id, work_wechat_id, wechat_account_id, content, is_send, type, msg_time, create_time, task_id, cust_uid, cust_phone_sha256, user_name" +
            " from t_pc_greeting_msg where tenant_id=#{tenantId} and create_time>=to_timestamp(#{yesterday}/1000) and create_time<to_timestamp(#{today}/1000) and user_name is not null")
    List<TPcGreetingMsg> loadByCondition(@Param("tenantId") String tenantId, @Param("today") long today, @Param("yesterday") long yesterday);

}
