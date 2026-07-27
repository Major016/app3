package cn.caijiajia.aresplus.application.repository;

import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcMobileAccountLogMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcMobileAccountMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccount;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccountExample;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMobileAccountLog;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 工作手机账号仓储。
 *
 * <p>这个仓储的职责不是做普通查询，而是把“逻辑删除账号”和“保留审计轨迹”这两件事
 * 放在同一个事务语义里处理，避免用户离职后只删主表、不留变更记录。</p>
 */
@Repository
public class PlcMobileAccountRepository {
    @Autowired
    private PlcMobileAccountMapper plcMobileAccountMapper;

    @Autowired
    private PlcMobileAccountLogMapper plcMobileAccountLogMapper;

    /**
     * 按员工账号删除工作手机配置，并补一笔 DELETE 类型审计日志。
     *
     * <p>删除策略分三层：</p>
     * <ul>
     *   <li>主表不做物理删除，只把 is_deleted 置为 true，便于后续追溯历史配置</li>
     *   <li>旧日志统一标记删除，避免同一账号出现多份“当前有效”的日志快照</li>
     *   <li>为每个被删账号再插入一条 DELETE 日志，记录删除前最后一份完整数据</li>
     * </ul>
     *
     * @param staffUserName 员工账号
     * @param userModel 操作人
     */
    public void deleteMobileAccountsByUserName(String staffUserName, UserModel userModel) {
        // 1. 先取出当前仍然有效的账号快照，后续删主表、补日志都要用这份原始数据。
        List<PlcMobileAccount> mobileAccounts = findByStaffUserName(staffUserName);
        if (mobileAccounts.isEmpty()) {
            return;
        }

        // 2. 主表逻辑删除，同时清空卡 1/卡 2 的号码，避免离职账号再被误用。
        PlcMobileAccountExample example = new PlcMobileAccountExample();
        example.createCriteria().andStaffUserNameEqualTo(staffUserName).andIsDeletedEqualTo(false);

        PlcMobileAccount record = new PlcMobileAccount();
        record.setIsDeleted(true);
        record.setMobileNumber("");
        record.setMobileNumber2("");
        record.setUpdatedAt(new Date());
        record.setUpdatedBy(userModel.getUserName());

        plcMobileAccountMapper.updateByExampleSelective(record, example);

        // 3. 收集主表 ID，后面批量回收这批账号对应的历史日志。
        List<Long> mobileAccountIds = new ArrayList<>();
        for (PlcMobileAccount account : mobileAccounts) {
            mobileAccountIds.add(account.getId());
        }

        // 4. 已存在的日志先统一标记为 deleted，保证“当前有效日志”只有最新一批 DELETE 快照。
        List<PlcMobileAccountLog> allLogs = new ArrayList<>();
        for (Long accountId : mobileAccountIds) {
            allLogs.addAll(plcMobileAccountLogMapper.selectByMobileAccountId(accountId));
        }
        Date now = new Date();
        for (PlcMobileAccountLog log : allLogs) {
            plcMobileAccountLogMapper.updateToDeletedById(log.getId(), now, now);
        }

        // 5. 为每个账号补一条 DELETE 审计日志，保存删除前的完整字段值。
        List<PlcMobileAccountLog> newLogs = new ArrayList<>();
        for (PlcMobileAccount account : mobileAccounts) {
            PlcMobileAccountLog log = new PlcMobileAccountLog();
            // 直接复制主表快照，避免手写字段映射遗漏双卡、设备号、绑定状态等信息。
            BeanUtils.copyProperties(account, log);
            log.setId(null);
            log.setCreatedAt(now);
            log.setUpdatedAt(now);
            log.setMobileAccountId(account.getId());
            log.setChangeType("DELETE");
            log.setIsDeleted(false);
            log.setCreatedBy(userModel.getUserName());
            log.setUpdatedBy(userModel.getUserName());
            newLogs.add(log);
        }

        // 6. 最后逐条插入 DELETE 日志，形成“删前快照 + 删除动作”的完整审计链路。
        for (PlcMobileAccountLog log : newLogs) {
            plcMobileAccountLogMapper.insertSelective(log);
        }
    }

    /**
     * 查询员工当前仍然有效的工作手机配置。
     *
     * <p>这里只返回 is_deleted=false 的账号，供短信、离职清理、云手机配置等链路复用。</p>
     *
     * @param staffUserName 员工账号
     * @return 工作手机配置列表
     */
    public List<PlcMobileAccount> findByStaffUserName(String staffUserName) {
        PlcMobileAccountExample example = new PlcMobileAccountExample();
        example.createCriteria().andStaffUserNameEqualTo(staffUserName).andIsDeletedEqualTo(false);
        return plcMobileAccountMapper.selectByExample(example);
    }
}
