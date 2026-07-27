package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcHeccAccountLog;
import cn.fintecher.fplms.entity.domain.QPlcHeccAccountLog;
import cn.fintecher.fplms.service.repository.PlcHeccAccountLogRepository;
import cn.fintecher.fplms.service.repository.PlcHeccAccountRepository;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * PlcHeccAccountService
 */
@Service
public class PlcHeccAccountService {

    @Resource
    private PlcHeccAccountRepository plcHeccAccountRepository;
    @Resource
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;



    /**
     * 单个分配呼叫中心话务账号
     *
     * @param userSimple                     用户
     * @param plcAgentResourcePoolSimpleList 话务账号
     * @param userModel                      当前操作用户
     * @return String 结果
     */
    @Transactional(rollbackFor = Exception.class)
    public String allocateHecc(Map<String, String> userSimple, List<Map<String, String>> plcAgentResourcePoolSimpleList, UserModel userModel) {
        // 工号
        String employeeNumber = userSimple.get("employeeNumber");
        if (CollectionUtils.isEmpty(plcAgentResourcePoolSimpleList)) {
            return "工号" + employeeNumber + "分配话务账号失败：无可用话务账号";
        }
        Date now = new Date();
        // 获取用户数据
        Long userId = Long.parseLong(userSimple.get("id"));
        Long deptId = Long.parseLong(userSimple.get("deptId"));
        // 查询用户是否已分配话务账号
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QPlcHeccAccountLog.plcHeccAccountLog.userId.eq(userId));
        booleanBuilder.and(QPlcHeccAccountLog.plcHeccAccountLog.deleteStatus.eq(CommonFlag.NO.getCodeStringValue()));
        long count = plcHeccAccountLogRepository.count(booleanBuilder);
        if (count > 0) {
            return "工号" + employeeNumber + "已分配话务账号";
        }
        // 获取可分配的话务账号
        Map<String, String> plcAgentResourcePool = plcAgentResourcePoolSimpleList.remove(0);
        if (null == plcAgentResourcePool) {
            return "工号" + employeeNumber + "分配话务账号失败：无可用话务账号";
        }
        // 存储log
        PlcHeccAccountLog plcHeccAccountLog = new PlcHeccAccountLog();
        // 员工id
        plcHeccAccountLog.setUserId(userId);
        // 员工工号
        plcHeccAccountLog.setEmployeeNumber(employeeNumber);
        // 所属机构id
        plcHeccAccountLog.setDeptId(deptId);
        // 坐席号
        plcHeccAccountLog.setAgentId(plcAgentResourcePool.get("agentId"));
        // 分机号
        plcHeccAccountLog.setAgentExt(plcAgentResourcePool.get("agentExt"));
        // 话务商
        plcHeccAccountLog.setTelService(plcAgentResourcePool.get("telService"));
        plcHeccAccountLog.setDeleteStatus(CommonFlag.NO.getCodeStringValue());
        // 创建人id
        plcHeccAccountLog.setCperatorId(userModel.getUserId());
        // 创建人姓名
        plcHeccAccountLog.setCreatedRealName(userModel.getRealName());
        plcHeccAccountLog.setCreatedAt(now);
        // 创建人id
        plcHeccAccountLog.setUpdatedId(userModel.getUserId());
        // 修改人姓名
        plcHeccAccountLog.setUpdatedRealName(userModel.getRealName());
        plcHeccAccountLog.setUpdatedAt(now);
        // 更新话务账号状态
        int row = plcHeccAccountRepository.updateUseById(Long.parseLong(plcAgentResourcePool.get("id")),
                CommonFlag.NO.getCode(), CommonFlag.YES.getCode());
        if (row == 0) {
            // 更新失败
            return "工号" + employeeNumber + "分配话务账号失败：无可用话务账号";
        }
        plcHeccAccountLogRepository.save(plcHeccAccountLog);
        return null;
    }



}
