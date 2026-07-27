package cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.ExceptionCompensationSuccess;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Update;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/15
 */
public interface ExceptionCompensationSuccessMapper extends BaseMapper<ExceptionCompensationSuccess> {
    @Update("set names utf8mb4")
    public void setCharsetToUtf8mb4();
}
