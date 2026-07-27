package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcMsgNoticePush;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PlcMsgNoticePushExtMapper
 *
 * @author shijianpeng
 */
public interface PlcMsgNoticePushExtMapper extends PlcMsgNoticePushMapper {

    /**
     * 批量插入必须字段
     *
     * @param plcMsgNoticePushList plcMsgNoticePushList
     * @return int
     */
    int batchInsertSimple(@Param("plcMsgNoticePushList") List<PlcMsgNoticePush> plcMsgNoticePushList);

}
