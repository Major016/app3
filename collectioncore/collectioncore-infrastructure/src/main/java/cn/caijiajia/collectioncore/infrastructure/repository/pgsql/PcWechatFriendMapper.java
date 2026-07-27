package cn.caijiajia.collectioncore.infrastructure.repository.pgsql;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcWechatFriend;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/12
 */
public interface PcWechatFriendMapper extends BaseMapper<PcWechatFriend> {

    @Select("select wechat_friend_id as wechatFriendId,phone from t_pc_wechat_friend where wechat_friend_id=#{wechatFriendId} and tenant_id=#{tenantId}")
    List<PcWechatFriend> loadByWechatFriendId(@Param("wechatFriendId") String wechatFriendId,@Param("tenantId") String tenantId);

    @Select("select wechat_friend_id as wechatFriendId,phone from t_pc_wechat_friend where wechat_account_id=#{wechatAccountId} and wechat_id=#{wechatId} and tenant_id=#{tenantId}")
    List<PcWechatFriend> loadByWechatAccountIdAndWechatId(@Param("wechatAccountId") String wechatAccountId, @Param("wechatId") String wechatId,@Param("tenantId") String tenantId);

    @Select("select tenant_id as tenantId,account_id as accountId from t_pc_wechat_friend where wechat_account_id=#{wechatAccountId}")
    List<PcWechatFriend> loadByWechatAccountId(@Param("wechatAccountId") String wechatAccountId);
}
