package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcAccount;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public interface PcAccountMapper extends BaseMapper<PcAccount> {

    @Select("select user_name as userName from t_pc_account where account_id=#{accountId} and tenant_id=#{tenantId}")
    List<PcAccount> loadByAccountId(@Param("accountId") String accountId,@Param("tenantId") String tenantId);

    /**
     * 根据账号查询
     *
     * @param userName 账号
     * @return String
     */
    @Select("select account_id from t_pc_account where user_name = #{userName} limit 1 OFFSET 0")
    String selectAccountIdByUserName(@Param("userName") String userName);
}
