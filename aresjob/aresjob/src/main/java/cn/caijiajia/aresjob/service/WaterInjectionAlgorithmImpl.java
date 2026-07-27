package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcRuleCode;
import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseResultInfoExtMapper;
import cn.caijiajia.aresjob.model.AllotRunningModel;
import cn.caijiajia.aresjob.model.WaterInjectionAlgorithmCaseInfo;
import cn.caijiajia.aresjob.model.WaterInjectionAlgorithmContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * @author liuyafei
 */
@Slf4j
@Service
public class WaterInjectionAlgorithmImpl implements CaseAllotAlgorithm {


    @Autowired
    private PlcCaseResultInfoExtMapper plcCaseResultInfoExtMapper;


    @Override
    public LinkedList<AllotRunningModel> execute(PlcRuleCode ruleCode, List<PlcCaseInfo> caseInfoList, List<PlcUser> needAllotUsers) {
        //案件转换并按照待分配金额降序
        LinkedList<WaterInjectionAlgorithmCaseInfo> waitAllotCaseInfos = caseInfoList.stream()
                .map(e -> {
                            WaterInjectionAlgorithmCaseInfo caseInfo = new WaterInjectionAlgorithmCaseInfo();
                            BeanUtils.copyProperties(e, caseInfo);
                            caseInfo.setOverdueDays(e.getOverdueDays().intValue());
                            caseInfo.setWaitAllotAmount(getWaitAllotAmount(ruleCode, e));
                            return caseInfo;
                        }
                )
                .sorted(Comparator.comparing(WaterInjectionAlgorithmCaseInfo::getWaitAllotAmount).reversed())
                .collect(Collectors.toCollection(LinkedList::new));
        // 初始化算法开始前的数据
        LinkedList<AllotRunningModel> allotRunningModels = initAlgorithmData(ruleCode, waitAllotCaseInfos, needAllotUsers);
        // 将所有经办按照需注水金额进行降序排序
        allotRunningModels = allotRunningModels.stream().sorted(Comparator.comparing(AllotRunningModel::getNeedInjectionAmount)).collect(Collectors.toCollection(LinkedList::new));
        // 分案
        return allot(allotRunningModels, waitAllotCaseInfos);
    }


    /**
     * 获取案件的待分配金额
     *
     * @param ruleCode
     * @param caseInfo
     * @return
     */
    private BigDecimal getWaitAllotAmount(PlcRuleCode ruleCode, PlcCaseInfo caseInfo) {
        BigDecimal waitAllotAmount = null;
        switch (ruleCode.getInjectionType()) {
            // 总欠款金额
            case "TOTAL_UNPAID_AMOUNT":
                waitAllotAmount = caseInfo.getTotalUnpaidAmount();
                break;
            // 总逾期金额
            case "TOTAL_OVERDUE_AMOUNT":
                waitAllotAmount = caseInfo.getTotalOverdueAmount();
                break;
            //总欠款本金
            case "TOTAL_UNPAID_PRINCIPAL":
                waitAllotAmount = caseInfo.getTotalUnpaidPrincipal();
                break;
            default:
                break;
        }
        return waitAllotAmount;
    }


    /**
     * 初始化算法相关数据
     *
     * @param ruleCode
     * @param waitAllotCaseInfos
     * @param needAllotUsers
     * @return
     */
    private LinkedList<AllotRunningModel> initAlgorithmData(PlcRuleCode ruleCode, LinkedList<WaterInjectionAlgorithmCaseInfo> waitAllotCaseInfos, List<PlcUser> needAllotUsers) {
        List<String> caseNumbers = waitAllotCaseInfos.stream().map(WaterInjectionAlgorithmCaseInfo::getCaseNumber).collect(Collectors.toList());
        // 初始化经办及存量金额信息
        LinkedList<AllotRunningModel> allotRunningModels = needAllotUsers.stream()
                .filter(user -> user.getProportion() != null && user.getProportion().compareTo(BigDecimal.ZERO) > 0)
                .map(user -> buildAllotRunningModel(ruleCode, user, caseNumbers)).collect(Collectors.toCollection(LinkedList::new));
        // 获取注水线算法上下文
        WaterInjectionAlgorithmContext context = buildInjectionAlgorithmContext(waitAllotCaseInfos, allotRunningModels, ruleCode);
        // 设置经办的注视线金额及需注水金额
        allotRunningModels.forEach(e -> setAlgorithmAboutAmount(e, context));
        return allotRunningModels;
    }

    /**
     * 获取经办的存量案件金额
     *
     * @param user
     * @param ruleCode
     */

    private BigDecimal getStockMount(PlcRuleCode ruleCode, PlcUser user, List<String> caseNumbers) {
        // 查询经办的存量案件
        List<Map<String, Object>> stockCaseList = plcCaseResultInfoExtMapper.stockCase(user.getId(), ruleCode.getRuleCode());
        if (CollectionUtils.isEmpty(stockCaseList)) {
            return BigDecimal.ZERO;
        }
        // 存量金额
        return stockCaseList.stream()
                .filter(stockCase -> !caseNumbers.contains(stockCase.get("case_number")))
                .map(stockCase -> (BigDecimal) stockCase.get(ruleCode.getInjectionType().toLowerCase()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    /**
     * 构建分配数据模型
     *
     * @param user
     * @param ruleCode
     * @return
     */
    private AllotRunningModel buildAllotRunningModel(PlcRuleCode ruleCode, PlcUser user, List<String> caseNumbers) {
        AllotRunningModel allotRunningModel = new AllotRunningModel();
        allotRunningModel.setRuleCode(ruleCode.getRuleCode());
        allotRunningModel.setHandleId(user.getId());
        allotRunningModel.setCollectorCode(user.getEmployeeNumber());
        allotRunningModel.setProportion(user.getProportion());
        BigDecimal stockMount = getStockMount(ruleCode, user, caseNumbers);
        allotRunningModel.setStockAmount(stockMount);
        return allotRunningModel;
    }


    /**
     * 获取注水线算法上下文
     *
     * @param waitDistributeCases
     * @param allotRunningModels
     * @param ruleCode
     * @return
     */
    private WaterInjectionAlgorithmContext buildInjectionAlgorithmContext(LinkedList<WaterInjectionAlgorithmCaseInfo> waitDistributeCases, LinkedList<AllotRunningModel> allotRunningModels, PlcRuleCode ruleCode) {
        // 计算待分配总金额和存量总金额
        BigDecimal totalWaitAllotAmount = waitDistributeCases.stream().map(WaterInjectionAlgorithmCaseInfo::getWaitAllotAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalStockAmount = allotRunningModels.stream().map(AllotRunningModel::getStockAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 计算总系数
        BigDecimal totalProportion = allotRunningModels.stream().filter(e -> e.getProportion() != null).map(AllotRunningModel::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add);
        return WaterInjectionAlgorithmContext.builder()
                .totalWaitAllotAmount(totalWaitAllotAmount)
                .totalStockAmount(totalStockAmount)
                .totalProportion(totalProportion)
                .build();
    }


    /**
     * 为分配数据模型设置算法相关金额
     *
     * @param allotRunningModel
     * @param context
     */
    private void setAlgorithmAboutAmount(AllotRunningModel allotRunningModel, WaterInjectionAlgorithmContext context) {
        // 计算系数百分比
        BigDecimal proportionPercent = allotRunningModel.getProportion().divide(context.getTotalProportion(), 4, RoundingMode.HALF_UP);
        // 存量总金额+待分配总金额
        BigDecimal totalAmount = context.getTotalStockAmount().add(context.getTotalWaitAllotAmount());
        // 计算注水线金额
        BigDecimal waterInjectionAmount = totalAmount.multiply(proportionPercent);
        // 计算需注水金额
        BigDecimal needInjectionAmount = waterInjectionAmount.subtract(allotRunningModel.getStockAmount());
        allotRunningModel.setProportionPercent(proportionPercent);
        allotRunningModel.setWaterInjectionAmount(waterInjectionAmount);
        allotRunningModel.setNeedInjectionAmount(needInjectionAmount);
    }


    /**
     * 案件分配
     *
     * @param allUser
     * @param waitAllotCaseInfos
     * @return
     */
    private LinkedList<AllotRunningModel> allot(LinkedList<AllotRunningModel> allUser, LinkedList<WaterInjectionAlgorithmCaseInfo> waitAllotCaseInfos) {
        log.info("分案前经办数据:{},案件数量:{}", JSON.toJSONString(allUser), waitAllotCaseInfos.size());
        boolean allotFlag = true;
        while (allotFlag) {
            // 将首个案件分配给首个经办，若经办的需注水金额<=0,则停止该经办分案
            AllotRunningModel currentUser = allUser.pollFirst();
            if (currentUser.getNeedInjectionAmount().compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            // 单个用户分配案件
            allUser = allot(currentUser, allUser, waitAllotCaseInfos);
            // 设置可分案标识
            allotFlag = !(allUser.stream().allMatch(e -> e.getNeedInjectionAmount().compareTo(BigDecimal.ZERO) <= 0) || CollectionUtils.isEmpty(waitAllotCaseInfos));
        }
        // 判断案件是否已分配完成
        if (!CollectionUtils.isEmpty(waitAllotCaseInfos)) {
            // 案件按照待分配金额降序排序
            waitAllotCaseInfos = waitAllotCaseInfos.stream().sorted(Comparator.comparing(WaterInjectionAlgorithmCaseInfo::getWaitAllotAmount).reversed()).collect(Collectors.toCollection(LinkedList::new));
            // 经办按照需注水金额降序排序
            allUser = allUser.stream().sorted(Comparator.comparing(AllotRunningModel::getNeedInjectionAmount).reversed()).collect(Collectors.toCollection(LinkedList::new));
            boolean againAllotFlag = true;
            while (againAllotFlag) {
                AllotRunningModel allotedUser = allUser.pollFirst();
                // 单个用户分配案件
                allUser = allot(allotedUser, allUser, waitAllotCaseInfos);
                // 设置可分案标识
                againAllotFlag = !CollectionUtils.isEmpty(waitAllotCaseInfos);
            }
        }
        // 过滤未分到案子的经办
        allUser = allUser.stream().filter(e -> !CollectionUtils.isEmpty(e.getCaseInfo())).collect(Collectors.toCollection(LinkedList::new));
        long count = allUser.stream().flatMap(e -> e.getCaseInfo().stream()).count();
        Map<Long, List<String>> allUserMap = allUser.stream()
                .collect(Collectors.toMap(AllotRunningModel::getHandleId, e -> e.getCaseInfo().stream().map(PlcCaseInfo::getCaseNumber).collect(Collectors.toList()), (oldValue, newValue) -> oldValue));
        log.info("分案后经办数据:{},案件数:{}", JSON.toJSONString(allUserMap), count);
        return allUser;
    }


    /**
     * 给当前经办分配案件
     *
     * @param currentUser
     * @param allUser
     * @param waitAllotCaseInfos
     * @return
     */
    private LinkedList<AllotRunningModel> allot(AllotRunningModel currentUser, LinkedList<AllotRunningModel> allUser, LinkedList<WaterInjectionAlgorithmCaseInfo> waitAllotCaseInfos) {
        WaterInjectionAlgorithmCaseInfo caseInfo = waitAllotCaseInfos.pollFirst();
        PlcCaseInfo allotedCase = new PlcCaseInfo();
        BeanUtils.copyProperties(caseInfo, allotedCase);
        allotedCase.setOverdueDays(Long.valueOf(caseInfo.getOverdueDays().toString()));
        log.info("allot:{}",allotedCase);
        currentUser.getCaseInfo().add(allotedCase);
        // 重新刷新该经办需注水金额
        BigDecimal currentNeedInjectionAmount = currentUser.getNeedInjectionAmount();
        BigDecimal newNeedInjectionAmount = currentNeedInjectionAmount.subtract(caseInfo.getWaitAllotAmount());
        currentUser.setNeedInjectionAmount(newNeedInjectionAmount);
        allUser.add(currentUser);
        log.info("当前经办:{},注水金额:{},当前需注水金额:{},待分配金额:{},新需注水金额:{}", currentUser.getHandleId(), currentUser.getWaterInjectionAmount(), currentNeedInjectionAmount, caseInfo.getWaitAllotAmount(), newNeedInjectionAmount);
        // 重新对经办的需注水金额进行降序
        return allUser.stream().sorted(Comparator.comparing(AllotRunningModel::getNeedInjectionAmount).reversed()).collect(Collectors.toCollection(LinkedList::new));
    }
}
