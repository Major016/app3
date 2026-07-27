package cn.caijiajia.aresjob.service.algorithm;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutCompanyDistributeConfigMapper;
import cn.caijiajia.aresjob.enums.AlgorithmAvoidTypeEnum;
import cn.caijiajia.aresjob.enums.AlgorithmResourceTypeEnum;
import cn.caijiajia.aresjob.enums.ProfessionalStatus;
import cn.caijiajia.aresjob.enums.SwitchState;
import cn.caijiajia.aresjob.model.AllotInputDTO;
import cn.caijiajia.aresjob.model.OutSourceAllotOutputDTO;
import cn.caijiajia.aresjob.service.UserService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.aresjob.enums.AlgorithmAmountTypeEnum.OVERDUE_AMOUNT;
import static cn.caijiajia.aresjob.enums.AlgorithmAmountTypeEnum.TOTAL_AMOUNT;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: AverageSlicingHanlder
 *
 * @author: feiyang.duan
 * @date: 2022/8/29 10:13 PM
 * @description: 委外户数均分切片算法执行器
 */
@Component
@Slf4j
public class OutBalanceFactorAvgHandler extends AlgorithmAbstractHandler {

    @Autowired
    private PlcOutCompanyDistributeConfigMapper outCompanyDistributeConfigMapper;

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private UserService userService;

    @SuppressWarnings("unchecked")
    @Override
    public List<OutSourceAllotOutputDTO> dealAllot(AllotInputDTO allotInputDTO) {
        PlcRuleCodeAlgorithm algorithmConfig = super.getAlgorithm(allotInputDTO.getRuleCode());
        if (Objects.isNull(algorithmConfig)) {
            return null;
        }
        return allotProcess(algorithmConfig, allotInputDTO.getCaseInfoList(), allotInputDTO.getAllocatedList());
    }

    private /*static*/ List<OutSourceAllotOutputDTO> allotProcess(PlcRuleCodeAlgorithm algorithmConfig, List<PlcCaseInfo> caseInfoList, List<Long> allocatedList) {
        if (CollectionUtils.isEmpty(caseInfoList)) {
            return Collections.emptyList();
        }
        BigDecimal totalAmount = caseInfoList.stream().map(caseInfo -> getAmountByType(caseInfo, algorithmConfig.getAmountType())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAvgAmount = totalAmount.divide(new BigDecimal(caseInfoList.size()), 4, RoundingMode.HALF_UP);
        BigDecimal baseAmount = totalAvgAmount.multiply(algorithmConfig.getBalanceFactor());
        PlcOutCompanyDistributeConfigExample configExample = new PlcOutCompanyDistributeConfigExample();
        configExample.createCriteria().andRuleCodeEqualTo(algorithmConfig.getRuleCode());
        configExample.createCriteria().andCompanyIdIn(allocatedList);
        // 装配待分配公司的规则配置
        List<OutSourceAllotOutputDTO> companyAllotResult =
                outCompanyDistributeConfigMapper.selectByExample(configExample).stream()
                        .sorted(Comparator.comparingInt(PlcOutCompanyDistributeConfig::getSort)).map(config -> {
                            OutSourceAllotOutputDTO outputDTO = new OutSourceAllotOutputDTO();
                            // 初始化分配结果list
                            outputDTO.setAllotResult(new ArrayList<>(500));
                            outputDTO.setBeAllot(config.getCompanyId());
                            outputDTO.setCompanyId(config.getCompanyId());
                            outputDTO.setDeptId(config.getDeptId());
                            if (Objects.equals(algorithmConfig.getAvoidType(), AlgorithmAvoidTypeEnum.AVOID_PRE.getType())) {
                                outputDTO.setAvoidPre(true);
                            }
                            if (Objects.equals(algorithmConfig.getResourceType(), AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType())) {
                                outputDTO.setProportion(new BigDecimal(config.getDistributeScore()).divide(new BigDecimal(1000), 4, RoundingMode.HALF_UP));
                            }
                            return outputDTO;
                        }).collect(Collectors.toList());
        // 若资源分配方式DEPARTMENT为设置待分配公司的案件数比例
        if (Objects.equals(algorithmConfig.getResourceType(), AlgorithmResourceTypeEnum.DEPARTMENT.getType())) {
            this.setOutCompanyProportionByDepartment(companyAllotResult);
        }
        log.info("委外算法公司属性初始化完毕:{}", companyAllotResult);
        // 重点函数:发牌
        sendCase(companyAllotResult, caseInfoList, baseAmount, algorithmConfig.getAmountType(), totalAmount, caseInfoList.size());
        return companyAllotResult;
    }

    /**
     * 设置公司案件分配占比
     */
    private void setOutCompanyProportionByDepartment(List<OutSourceAllotOutputDTO> outputDTOList) {
        // 先设置各个公司的总系数
        BigDecimal totalProportion = BigDecimal.ZERO;
        for (OutSourceAllotOutputDTO dto : outputDTOList) {
            PlcDepartment department = Optional.of(plcDepartmentMapper.selectByPrimaryKey(dto.getDeptId())).orElseThrow(() -> {
                log.error("委外算法分配异常:数据异常,无法找到deptId={}的机构", dto.getDeptId());
                return new CjjClientException(500, "数据异常,无法找到deptId=" + dto.getDeptId() + "的部门数据");
            });
            List<PlcUser> userList = userService.findUsersByDeptCodeV2(department.getDeptCode());
            BigDecimal proportionByDept = userList.stream()
                    .filter(user -> Objects.equals(user.getUserStatus(), ProfessionalStatus.ONTHEJOB.name()) && Objects.equals(user.getCaseSwitch(), SwitchState.OPEN.name()))
                    .map(PlcUser::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add);
            dto.setUserProportionByDeptSum(proportionByDept);
            totalProportion = totalProportion.add(proportionByDept);
        }
        // 计算占比
        for (OutSourceAllotOutputDTO dto : outputDTOList) {
            if (totalProportion.compareTo(BigDecimal.ZERO) == 0) {
                dto.setProportion(BigDecimal.ZERO);
            } else {
                dto.setProportion(dto.getUserProportionByDeptSum().divide(totalProportion, 4, RoundingMode.HALF_UP));
            }
        }

    }

    /**
     * 给委外公司发牌
     *
     * @param outputDTOList 分配结果
     * @param caseInfoList  待分配案件
     * @param baseAmount    分案基准金额
     */
    private static void sendCase(List<OutSourceAllotOutputDTO> outputDTOList, List<PlcCaseInfo> caseInfoList, BigDecimal baseAmount, String amountType, BigDecimal totalAmount, int totalCaseNum) {
        Collections.shuffle(caseInfoList);
        for (PlcCaseInfo caseInfo : caseInfoList) {
            // 计算要发给谁
            OutSourceAllotOutputDTO outSourceAllotOutputDTO = judgeCase(caseInfo, outputDTOList, baseAmount, amountType, totalAmount, totalCaseNum);
            // 分配案件给它
            sendCaseToCompany(outSourceAllotOutputDTO, caseInfo, amountType);
        }
    }

    private static OutSourceAllotOutputDTO judgeCase(PlcCaseInfo caseInfo, List<OutSourceAllotOutputDTO> companyList, BigDecimal baseAmount, String amountType, BigDecimal totalAmount, int totalCaseNum) {
        if (companyList.size() == 1) {
            return companyList.get(0);
        }
        TreeMap<BigDecimal, OutSourceAllotOutputDTO> tree = new TreeMap<>(BigDecimal::compareTo);
        // 先按分配比例从小到大排序，确保当factor值相等时,比例大的后put，覆盖比例小的。
        companyList.sort(Comparator.comparing(OutSourceAllotOutputDTO::getProportion));
        companyList.forEach(company -> {
            // 若当前要分案的客户金额＞分案均值:公司分案比例-（公司a已分配总金额+当前分案客户b金额）/总金额
            BigDecimal factor;
            if (getAmountByType(caseInfo, amountType).compareTo(baseAmount) >= 0 && baseAmount.compareTo(BigDecimal.ZERO) > 0) {
                factor = company.getProportion().subtract((company.getAmountSum().add(getAmountByType(caseInfo, amountType))).divide(totalAmount, 4, RoundingMode.HALF_UP));
            }
            // 若当前要分案的客户金额＜分案均值:公司分案比例-（公司A已分配客户数+当前客户数）/案件数
            else {
                factor = company.getProportion().subtract(new BigDecimal(company.getAllotResult().size() + 1).divide(new BigDecimal(totalCaseNum), 4, RoundingMode.HALF_UP));
            }
            tree.put(factor, company);
        });
        OutSourceAllotOutputDTO result = tree.pollLastEntry().getValue();
        // 是否规避前手，规避前手则给下一个公司
        if (result.isAvoidPre() && Objects.equals(caseInfo.getPreOutSourceId(), result.getCompanyId())) {
            // 保护措施：防止塞入map的时候，key都一样，导致于只有一个key-value，后续规避前手再次pollLastEntry会空指针
            Map.Entry<BigDecimal, OutSourceAllotOutputDTO> last = tree.pollLastEntry();
            if (Objects.isNull(last)) {
                return result;
            } else {
                return last.getValue();
            }
        } else {
            return result;
        }
    }

    private static void sendCaseToCompany(OutSourceAllotOutputDTO company, PlcCaseInfo caseInfo, String amountType) {
        company.getAllotResult().add(caseInfo);
        company.setAmountSum(company.getAmountSum().add(getAmountByType(caseInfo, amountType)));
        company.setAvgAmount(company.getAmountSum().divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.HALF_UP));
    }

    private static BigDecimal getAmountByType(PlcCaseInfo caseInfo, String amountType) {
        if (Objects.equals(amountType, TOTAL_AMOUNT.getType())) {
            return caseInfo.getTotalUnpaidAmount();
        } else if (Objects.equals(amountType, OVERDUE_AMOUNT.getType())) {
            return caseInfo.getTotalOverdueAmount();
        } else {
            return caseInfo.getTotalOverdueAmount();
        }
    }
}
