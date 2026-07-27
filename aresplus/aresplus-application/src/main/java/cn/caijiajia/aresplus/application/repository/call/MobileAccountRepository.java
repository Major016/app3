package cn.caijiajia.aresplus.application.repository.call;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcMobileAccountMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccount;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccountExample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

/**
 * MobileAccountRepository
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/9
 */
@Slf4j
@Repository
public class MobileAccountRepository {
    @Resource
    private PlcMobileAccountMapper plcMobileAccountMapper;

    /**
     * 根据员工用户名查找对应的手机号码。
     *
     * <p>这个方法是历史单卡链路的兼容接口，只返回 mapper 侧维护的单值手机号。
     * 双卡相关新逻辑统一改走 {@link #findByStaffUserNameAndIsDeleted(String, boolean)} 再按当前卡槽取值。</p>
     *
     * @param userName 员工的用户名，类型为String。
     * @return 返回对应用户名的手机号码，如果找不到则返回空字符串。
     */
    public String findmobileNumberByStaffUserName(String userName){
       return plcMobileAccountMapper.findmobileNumberByStaffUserName(userName);
    }

    /**
     * 根据员工用户名和删除状态查询PlcMobileAccount列表。
     *
     * <p>双卡账号场景下，一个员工可能存在多条配置记录；调用方通常只关心“当前有效且最近更新”的那条，
     * 所以这里返回列表并在 SQL 层按更新时间倒序，便于上层直接取第一条。</p>
     *
     * @param staffUserName 员工用户名，用于查询条件。
     * @param status 删除状态，true代表已删除，false代表未删除，用于查询条件。
     * @return 返回符合条件的PlcMobileAccount列表。
     */
    public List<PlcMobileAccount> findByStaffUserNameAndIsDeleted(String staffUserName, boolean status){
        PlcMobileAccountExample plcMobileAccountExample = new PlcMobileAccountExample();
        plcMobileAccountExample.createCriteria()
                .andStaffUserNameEqualTo(staffUserName)
                .andIsDeletedEqualTo(status);
        // 双卡账号允许一人多条历史记录，按更新时间倒序确保调用方优先拿到最新一条配置。
        plcMobileAccountExample.setOrderByClause("updated_at desc");
        return plcMobileAccountMapper.selectByExample(plcMobileAccountExample);
    }


}
