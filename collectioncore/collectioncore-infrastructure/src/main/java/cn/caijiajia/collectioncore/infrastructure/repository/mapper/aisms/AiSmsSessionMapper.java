package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsSession;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 交互式短信sessionDML操作
 * @author andone1024
 * @description 交互式短信sessionDML操作
 * @version 1.0
 * @date 2024/04/22
 */
public interface AiSmsSessionMapper extends BaseMapper<AiSmsSession> {

    @Update("update ai_sms_session set receive_count=receive_count+1 where id=#{id}")
    void updateReceiveCount(@Param("id")Long id);
}