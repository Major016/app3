package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcAgentService;
import cn.fintecher.fplms.entity.domain.PlcUserAgentInfo;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.entity.domain.QPlcUserAgentRecord;
import cn.fintecher.fplms.service.repository.PlcAgentResourcePoolRepository;
import cn.fintecher.fplms.service.repository.PlcAgentServiceRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentInfoRepository;
import cn.fintecher.fplms.service.repository.PlcUserAgentRecordRepository;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class PlcUserAgentInfoService {

    @Autowired
    private PlcUserAgentInfoRepository plcUserAgentInfoRepository;
    @Autowired
    private PlcAgentServiceRepository plcAgentServiceRepository;
    @Resource
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Resource
    private PlcAgentResourcePoolRepository plcAgentResourcePoolRepository;


    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, UserModel userModel){
        PlcUserAgentInfo userAgentInfo = plcUserAgentInfoRepository.findByDeleteStatusAndUserId(0, userId);
        if (Objects.nonNull(userAgentInfo)) {
            Date date = new Date();
            String accountId = userAgentInfo.getAccountId();
            PlcAgentService agentService = plcAgentServiceRepository.findByAccountId(accountId);
            agentService.setIsUse(0);
            agentService.setUpdatedAt(date);
            userAgentInfo.setDeleteStatus(1);
            userAgentInfo.setUpdatedAt(date);
            userAgentInfo.setUpdatedId(userModel.getUserId());
            userAgentInfo.setUpdatedRealName(userModel.getRealName());
            plcUserAgentInfoRepository.save(userAgentInfo);
            plcAgentServiceRepository.save(agentService);
        }
    }

    /**
     * 单个分配话务账号
     *
     * @param userSimple                     用户
     * @param plcAgentResourcePoolSimpleList 话务账号
     * @param userModel                      当前操作用户
     * @return String 结果
     */
    @Transactional(rollbackFor = Exception.class)
    public String allocate(Map<String, String> userSimple, List<Map<String, String>> plcAgentResourcePoolSimpleList, UserModel userModel) {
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
        booleanBuilder.and(QPlcUserAgentRecord.plcUserAgentRecord.userId.eq(userId));
        booleanBuilder.and(QPlcUserAgentRecord.plcUserAgentRecord.deleteStatus.eq(CommonFlag.NO.getCodeStringValue()));
        long count = plcUserAgentRecordRepository.count(booleanBuilder);
        if (count > 0) {
            return "工号" + employeeNumber + "已分配话务账号";
        }
        // 获取可分配的话务账号
        Map<String, String> plcAgentResourcePool = plcAgentResourcePoolSimpleList.remove(0);
        if (null == plcAgentResourcePool) {
            return "工号" + employeeNumber + "分配话务账号失败：无可用话务账号";
        }
        PlcUserAgentRecord plcUserAgentRecord = new PlcUserAgentRecord();
        // 员工id
        plcUserAgentRecord.setUserId(userId);
        // 员工工号
        plcUserAgentRecord.setEmployeeNumber(employeeNumber);
        // 所属机构id
        plcUserAgentRecord.setDeptId(deptId);
        // 坐席号
        plcUserAgentRecord.setAgentId(plcAgentResourcePool.get("agentId"));
        // 分机号
        plcUserAgentRecord.setAgentExt(plcAgentResourcePool.get("agentExt"));
        // 话务商
        plcUserAgentRecord.setTelService(plcAgentResourcePool.get("telService"));
        plcUserAgentRecord.setDeleteStatus(CommonFlag.NO.getCodeStringValue());
        // 创建人id
        plcUserAgentRecord.setCperatorId(userModel.getUserId());
        // 创建人姓名
        plcUserAgentRecord.setCreatedRealName(userModel.getUserName());
        plcUserAgentRecord.setCreatedAt(now);
        // 创建人id
        plcUserAgentRecord.setUpdatedId(userModel.getUserId());
        // 修改人姓名
        plcUserAgentRecord.setUpdatedRealName(userModel.getUserName());
        plcUserAgentRecord.setUpdatedAt(now);
        // 更新话务账号状态
        int row = plcAgentResourcePoolRepository.updateUseById(Long.parseLong(plcAgentResourcePool.get("id")),
                CommonFlag.NO.getCode(), CommonFlag.YES.getCode());
        if (row == 0) {
            // 更新失败
            return "工号" + employeeNumber + "分配话务账号失败：无可用话务账号";
        }
        // 保存
        plcUserAgentRecordRepository.save(plcUserAgentRecord);
        return null;
    }

}
