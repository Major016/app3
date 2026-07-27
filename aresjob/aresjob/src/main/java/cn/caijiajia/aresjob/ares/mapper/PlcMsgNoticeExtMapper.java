package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcMsgNotice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * PlcMsgNoticeExtMapper
 *
 * @author shijianpeng
 */
public interface PlcMsgNoticeExtMapper extends PlcMsgNoticeMapper {

    /**
     * 批量插入必须字段
     *
     * @param plcMsgNoticeList plcMsgNoticeList
     * @return int
     */
    int batchInsertSimple(@Param("plcMsgNoticeList") List<PlcMsgNotice> plcMsgNoticeList);
}
