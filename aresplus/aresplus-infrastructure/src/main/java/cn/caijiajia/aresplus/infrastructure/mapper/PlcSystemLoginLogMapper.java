package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemLoginLog;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemLoginLogExample;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * PlcSystemLoginLogMapper
 */
public interface PlcSystemLoginLogMapper  {

    /**
     * 根据给定的示例对象统计PlcSystemLoginLog表中的记录数。
     *
     * @param example 一个PlcSystemLoginLogExample对象，用于定义查询条件。
     * @return 返回符合查询条件的记录数。
     */
    int countByExample(PlcSystemLoginLogExample example);
    /**
     * 根据给定的示例删除PLC系统登录日志记录。
     *
     * @param example 一个PlcSystemLoginLogExample对象，用于指定删除条件。
     * @return 返回删除的记录数。
     */
    int deleteByExample(PlcSystemLoginLogExample example);

    /**
     * 根据主键删除记录
     *
     * @param id 要删除的记录的主键ID
     * @return 返回删除操作影响的行数，若影响行数大于0，则表示删除成功
     */
    int deleteByPrimaryKey(Long id);

    /**
     * 插入一条系统登录日志记录。
     *
     * @param record 登录日志记录对象，包含登录的相关信息。
     * @return 返回插入记录的行数，通常为1表示插入成功。
     */
    int insert(PlcSystemLoginLog record);

    /**
     * 选择性插入系统登录日志记录。
     *
     * @param record PLC系统登录日志记录对象，包含了需要被插入的日志信息。
     * @return 返回插入操作影响的行数，通常为1表示插入成功，若为0则表示插入失败或没有发生变化。
     */
    int insertSelective(PlcSystemLoginLog record);

    /**
     * 根据给定的示例查询PlcSystemLoginLog记录。
     *
     * @param example 一个PlcSystemLoginLogExample对象，用于指定查询条件
     * @return 返回一个PlcSystemLoginLog对象的列表，符合查询条件的所有记录都将被返回
     */
    List<PlcSystemLoginLog> selectByExample(PlcSystemLoginLogExample example);

    /**
     * 通过主键ID选择性地获取PLC系统登录日志的详细信息。
     *
     * @param id 主键ID，用于唯一标识一条登录日志记录。
     * @return 返回对应ID的PlcSystemLoginLog对象，如果不存在，则返回null。
     */
    PlcSystemLoginLog selectByPrimaryKey(Long id);
    /**
     * 根据主键ID选择性地更新PlcSystemLoginLog记录。
     * @param record 要更新的PlcSystemLoginLog对象
     * @param example 用于选择更新记录的条件对象
     * @return 更新成功的记录数
     */

    int updateByExampleSelective(@Param("record") PlcSystemLoginLog record, @Param("example") PlcSystemLoginLogExample example);

    /**
     * 根据主键ID更新PlcSystemLoginLog记录。
     * @param record 要更新的PlcSystemLoginLog对象
     * @param example 用于选择更新记录的条件对象
     * @return 更新成功的记录数
     */
    int updateByExample(@Param("record") PlcSystemLoginLog record, @Param("example") PlcSystemLoginLogExample example);

    /**
     * 根据主键ID选择性地更新PlcSystemLoginLog记录。
     * @param record 要更新的PlcSystemLoginLog对象
     * @return 更新成功的记录数
     */
    int updateByPrimaryKeySelective(PlcSystemLoginLog record);

    /**
     * 根据主键ID更新PlcSystemLoginLog记录。
     * @param record 要更新的PlcSystemLoginLog对象
     * @return 更新成功的记录数
     */
    int updateByPrimaryKey(PlcSystemLoginLog record);
}