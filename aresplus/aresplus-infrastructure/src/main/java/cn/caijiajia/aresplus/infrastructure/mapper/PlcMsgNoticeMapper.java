package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcMsgNotice;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcMsgNoticeMapper extends BaseMapper<PlcMsgNotice> {

    /**
     * 根据参数查询消息ID列表
     *
     * @param userId     用户ID
     * @param noticeType 通知类型
     * @param msgStatus  消息状态
     * @param isDelete   是否删除
     * @return 消息ID列表
     */
    List<Long> selectIdByParam(@Param("userId") Long userId, @Param("noticeType") String noticeType,
                               @Param("msgStatus") String msgStatus, @Param("isDelete") Integer isDelete);
}