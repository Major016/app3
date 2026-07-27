package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Update;

/**
 * 交互式短信流水DML操作
 * @author pengfeng
 * @description 交互式短信流水DML操作
 * @version 1.0
 * @date 2024/04/22
 */
public interface AiSmsRecordMapper extends BaseMapper<AiSmsRecord> {

    /**
     * 支持emoji表情服务号
     */
    @Update("set names utf8mb4")
    void setCharsetToUtf8mb4();


}