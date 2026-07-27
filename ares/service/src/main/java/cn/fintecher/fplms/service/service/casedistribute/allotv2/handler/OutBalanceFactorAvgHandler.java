package cn.fintecher.fplms.service.service.casedistribute.allotv2.handler;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.OutCompanyDistributeConfig;
import cn.fintecher.fplms.entity.domain.RuleCodeAlgorithm;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.OutCompanyDistributeConfigRepository;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.UserService;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.AllotInputDTO;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.model.OutSourceAllotOutputDTO;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmAvoidTypeEnum;
import cn.fintecher.fplms.service.service.enums.AlgorithmResourceTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum.OVERDUE_AMOUNT;
import static cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum.TOTAL_AMOUNT;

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
    private OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    @SuppressWarnings("unchecked")
    @Override
    public List<OutSourceAllotOutputDTO> dealAllot(AllotInputDTO allotInputDTO) {
        RuleCodeAlgorithm algorithmConfig = super.getAlgorithm(allotInputDTO.getRuleCode());
        if (Objects.isNull(algorithmConfig)) {
            return null;
        }
        return allotProcess(algorithmConfig, allotInputDTO.getCaseInfoList(), allotInputDTO.getAllocatedList());
    }

    private /*static*/ List<OutSourceAllotOutputDTO> allotProcess(RuleCodeAlgorithm algorithmConfig, List<CaseInfo> caseInfoList, List<Long> allocatedList) {
        if (CollectionUtils.isEmpty(caseInfoList)) {
            return Collections.emptyList();
        }
        BigDecimal totalAmount = caseInfoList.stream().map(caseInfo -> getAmountByType(caseInfo, algorithmConfig.getAmountType())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAvgAmount = totalAmount.divide(new BigDecimal(caseInfoList.size()), 4, RoundingMode.HALF_UP);
        BigDecimal baseAmount = totalAvgAmount.multiply(algorithmConfig.getBalanceFactor());
        // 装配待分配公司的规则配置
        List<OutSourceAllotOutputDTO> companyAllotResult =
                outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn(algorithmConfig.getRuleCode(), allocatedList).stream()
                        .sorted(Comparator.comparingInt(OutCompanyDistributeConfig::getSort)).map(config -> {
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
        // mock
        //List<OutSourceAllotOutputDTO> companyAllotResult = mockDTOList();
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
            Department department = departmentService.queryById(dto.getDeptId()).orElseThrow(() -> {
                log.error("委外算法分配异常:数据异常,无法找到deptId={}的机构", dto.getDeptId());
                return new CjjClientException(500, "数据异常,无法找到deptId=" + dto.getDeptId() + "的部门数据");
            });
            List<User> userList = userService.findUsersByDeptCodeV2(department.getDeptCode());
            BigDecimal proportionByDept = userList.stream()
                    .filter(user -> Objects.equals(user.getUserStatus(), ProfessionalStatus.ONTHEJOB) && Objects.equals(user.getCaseSwitch(), SwitchState.OPEN))
                    .map(User::getProportion).reduce(BigDecimal.ZERO, BigDecimal::add);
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
    private static void sendCase(List<OutSourceAllotOutputDTO> outputDTOList, List<CaseInfo> caseInfoList, BigDecimal baseAmount, String amountType, BigDecimal totalAmount, int totalCaseNum) {
        Collections.shuffle(caseInfoList);
        for (CaseInfo caseInfo : caseInfoList) {
            // 计算要发给谁
            OutSourceAllotOutputDTO outSourceAllotOutputDTO = judgeCase(caseInfo, outputDTOList, baseAmount, amountType, totalAmount, totalCaseNum);
            // 分配案件给它
            sendCaseToCompany(outSourceAllotOutputDTO, caseInfo, amountType);
        }
    }

    private static OutSourceAllotOutputDTO judgeCase(CaseInfo caseInfo, List<OutSourceAllotOutputDTO> companyList, BigDecimal baseAmount, String amountType, BigDecimal totalAmount, int totalCaseNum) {
        if (companyList.size() == 1) {
            return companyList.get(0);
        }
        TreeMap<BigDecimal, OutSourceAllotOutputDTO> tree = new TreeMap<>(BigDecimal::compareTo);
        // 先按分配比例从小到大排序，确保当factor值相等时,比例大的后put，覆盖比例小的。
        companyList.sort(Comparator.comparing(OutSourceAllotOutputDTO::getProportion));
        companyList.forEach(company -> {
            // 若当前要分案的客户金额＞分案均值:公司分案比例-（公司a已分配总金额+当前分案客户b金额）/总金额
            BigDecimal factor;
            if (getAmountByType(caseInfo, amountType).compareTo(baseAmount) >= 0) {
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

    private static void sendCaseToCompany(OutSourceAllotOutputDTO company, CaseInfo caseInfo, String amountType) {
        company.getAllotResult().add(caseInfo);
        company.setAmountSum(company.getAmountSum().add(getAmountByType(caseInfo, amountType)));
        company.setAvgAmount(company.getAmountSum().divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.HALF_UP));
    }

    private static BigDecimal getAmountByType(CaseInfo caseInfo, String amountType) {
        if (Objects.equals(amountType, TOTAL_AMOUNT.getType())) {
            return caseInfo.getTotalUnpaidAmount();
        } else if (Objects.equals(amountType, OVERDUE_AMOUNT.getType())) {
            return caseInfo.getTotalOverdueAmount();
        } else {
            return caseInfo.getTotalOverdueAmount();
        }
    }

    private static List<OutSourceAllotOutputDTO> mockDTOList() {
      /*List<OutSourceAllotOutputDTO> companyAllotResult = outCompanyDistributeConfigRepository.findAllById(allocatedList).stream()
                .sorted(Comparator.comparingInt(OutCompanyDistributeConfig::getSort)).map(config -> {
                    OutSourceAllotOutputDTO outputDTO = new OutSourceAllotOutputDTO();
                    // 初始化分配结果list
                    outputDTO.setAllotResult(new ArrayList<>(500));
                    outputDTO.setBeAllot(config.getCompanyId());
                    outputDTO.setCompanyId(config.getCompanyId());
                    outputDTO.setDeptId(config.getDeptId());
                    outputDTO.setOutCompanyDistributeConfig(config);
                    if (Objects.equals(algorithmConfig.getAvoidType(), AlgorithmAvoidTypeEnum.AVOID_PRE.getType())) {
                        outputDTO.setAvoidPre(true);
                    }
                    if (Objects.equals(algorithmConfig.getResourceType(), AlgorithmResourceTypeEnum.CONFIG_BY_MANUAL.getType())) {
                        outputDTO.setProportion(new BigDecimal(config.getDistributeScore()).divide(new BigDecimal(100), 4, RoundingMode.HALF_UP));
                    }
                    return outputDTO;
                }).collect(Collectors.toList());*/
        List<OutSourceAllotOutputDTO> dtoList = new ArrayList<>();
        OutSourceAllotOutputDTO dto1 = new OutSourceAllotOutputDTO();
        dto1.setAllotResult(new ArrayList<>(2000));
        dto1.setBeAllot(1L);
        dto1.setCompanyId(1L);
        dto1.setDeptId(1L);
        dto1.setAvoidPre(true);
        dto1.setProportion(new BigDecimal("0.10"));

        OutSourceAllotOutputDTO dto2 = new OutSourceAllotOutputDTO();
        dto2.setAllotResult(new ArrayList<>(2000));
        dto2.setBeAllot(2L);
        dto2.setCompanyId(2L);
        dto2.setDeptId(2L);
        dto1.setAvoidPre(true);
        dto2.setProportion(new BigDecimal("0.24"));

        OutSourceAllotOutputDTO dto3 = new OutSourceAllotOutputDTO();
        dto3.setAllotResult(new ArrayList<>(2000));
        dto3.setBeAllot(3L);
        dto3.setCompanyId(3L);
        dto3.setDeptId(3L);
        dto1.setAvoidPre(true);
        dto3.setProportion(new BigDecimal("0.06"));

        OutSourceAllotOutputDTO dto4 = new OutSourceAllotOutputDTO();
        dto4.setAllotResult(new ArrayList<>(2000));
        dto4.setBeAllot(4L);
        dto4.setCompanyId(4L);
        dto4.setDeptId(4L);
        dto1.setAvoidPre(true);
        dto4.setProportion(new BigDecimal("0.60"));


        dtoList.add(dto1);
        dtoList.add(dto2);
        dtoList.add(dto3);
        dtoList.add(dto4);
        return dtoList;
    }

    private static List<CaseInfo> mockCaseInfoList() {
        List<CaseInfo> list = new ArrayList<>();
        String data = "7067.85,796.53,7523.01,771.48,8022.92,750.9,8856.8,660.56,9489.76,607.03,582.8,11983.31,545.96,499.38,416.54,17747.8,348.99,22592.99,251.11,31690.46,216.3,5875.36,958.52,924.7,5957.5,914.79,6040.7,892.24,6321.94,876.04,6606.39,6906.42,7057.96,796.46,7393.46,8000.77,750.29,8334.18,668.28,9213.22,659.47,9416.23,605.41,9647.99,11869.73,515.29,13215.93,462.79,15181.17,412.76,16469.64,333.8,21720.44,249.21,176.99,46212.21,25934.57,1422.1,3851.82,1411.9,3901.71,3936.46,1358.52,3963.95,3974.18,1302,4062.55,1251.95,4109.48,1240.32,4209.5,1206.59,4261.59,1180.49,4347.15,1176.86,4427.53,1164.96,4508.23,1160.91,4632.22,4715.23,1154.54,4744.43,1146.13,4761.64,1129.81,4803.62,1112.71,4879.24,5036.48,1091.32,5205.07,1060.2,5374.67,994.48,5487.08,983.26,5631.39,971.3,5798.88,5912.78,922.87,5923.81,912.74,5990.53,886.47,6056.2,865.2,6372.42,834.94,6671.03,814.55,7051.65,786.8,7149.44,756.84,7618.53,747.82,8143.48,663.86,9042.07,621.72,9236.58,582.96,9540.42,565.99,11363.87,508.45,12698.58,420.38,13691.6,394.27,15186.1,295.65,20216.53,233.38,22832.27,199.38,40330.34,2158.98,2160.54,2146.97,2171.18,2144.49,2212.24,2140.15,2233.79,2131.87,2254.42,2128.66,2261.11,2125.55,2287.23,2102.62,2302.79,2089.42,2313.32,2086.91,2321.23,2083.7,2334.07,2077.58,2382.05,2051.46,2392.16,2046.85,2524.05,2000.14,2532.95,1971.92,2541.52,1966.09,2542.37,1965.62,2554.88,1960.16,2684.57,1957.66,2709.29,1943.97,2739.6,1922.3,2747.88,1918.02,2756.2,1915.3,2769.9,1893.3,2813.18,1867.38,2820.42,1820.21,2822.34,1803.88,2842.3,1756.15,2863.11,1746.46,2869.18,1732.32,2874.35,1662.72,2994.67,1658.36,3095.99,1639.19,3120.12,1636.29,3123.27,1631.55,3125.57,1625.1,3167.56,1623.02,3182.34,1604.39,3185.98,1592.45,3203.09,1587.84,3237.43,1583.58,3267.71,1582.11,3300.71,1572.07,3313.37,1553.53,3317.72,1551.16,3325.9,1549.26,3362.4,1542.88,3389.31,1536.54,3433.27,1520.95,3444.64,1520.12,3489.13,1510.75,3556.92,1509.6,3589.64,1481.3,3639.9,1465.08,3647.1,1461.19,3668.31,1457.57,3679.67,1444.6,3733.14,1437.07,3740.29,1412.08,3750.31,1399.26,3860.07,1395.66,3919.61,1356.44,3942.01,1331.36,3966.86,1255.81,4002.44,1250.56,4076.24,1230.46,4149.43,1204.02,4245.37,1179.52,4288.91,1165.94,4365.28,1161.86,4441.19,1157.55,4574.45,1156.35,4678.27,1146.99,4725.64,1143.73,4746.94,1124.68,4777.16,1104.98,4872.36,1091.96,4883.32,1060.61,5196.58,996.51,5252.5,992.08,5399.28,979.29,5565.18,964.16,5667.99,926.44,5893.85,918.46,5912.86,904.23,5960.93,884.02,6043.1,845.32,6356.56,834.33,6850.97,833.1,6919.42,784.23,7343.08,771.29,7871.17,748.41,8192.25,666.84,9129.39,625.74,9268.85,590.32,9595,570.6,10468.06,508.29,13020.63,422.97,14616.61,405.37,15431.33,313.34,20248.45,240.38,22864.36,199.38,38998.25";
        String[] split = data.split(",");
        int j = 1;
        for (String s : split) {
            CaseInfo caseInfo = new CaseInfo();
            caseInfo.setId((long) j);
            j++;
            //caseInfo.setOverdueDays((int) (Math.random() * 7 + 8));
            caseInfo.setOverdueDays(61);
            caseInfo.setPreOutSourceId((long) (Math.random() * 10 + 1));
            caseInfo.setTotalUnpaidAmount(new BigDecimal(s));
            caseInfo.setTotalOverdueAmount(new BigDecimal(s));
            list.add(caseInfo);
        }

        return list;
    }

    /*public static void main(String[] args) {
        RuleCodeAlgorithm algorithm = new RuleCodeAlgorithm();
        algorithm.setAmountType(OVERDUE_AMOUNT.getType());
        algorithm.setAvoidType(AlgorithmAvoidTypeEnum.AVOID_PRE.getType());
        algorithm.setAvoidType(null);
        algorithm.setBalanceFactor(new BigDecimal("0.75"));
        algorithm.setGapLimit((byte)20);
        long start = System.currentTimeMillis();
        List<CaseInfo> caseInfoList = mockCaseInfoList();

        //List<OutSourceAllotOutputDTO> dtoList = allotProcess(algorithm, caseInfoList, new ArrayList<>());
        OutBalanceFactorAvgHandler handler = new OutBalanceFactorAvgHandler();
        List<OutSourceAllotOutputDTO> outputDTOList = new ArrayList<>();
        boolean amountGapCheck = true;
        int roundTime = 0;
        loop:
        while (amountGapCheck) {
            AllotInputDTO allotInputDTO = new AllotInputDTO();
            allotInputDTO.setRuleCode("1234");
            allotInputDTO.setCaseInfoList(new ArrayList<>(caseInfoList));
            //allotInputDTO.setAllocatedList(configList.stream().map(OutCompanyDistributeConfig::getCompanyId).collect(Collectors.toList()));
            // ***进行算法分案***
            outputDTOList = allotProcess(algorithm, allotInputDTO.getCaseInfoList(), null);
            // 校验平均金额差值,差值达到做失败处理
            amountGapCheck = checkGapLimit(outputDTOList, algorithm);
            roundTime++;
            if (roundTime == 5) {
                break loop;
            }
        }


        BigDecimal total = caseInfoList.stream().map(caseInfo -> getAmountByType(caseInfo, algorithm.getAmountType())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = total.divide(new BigDecimal(caseInfoList.size()), 4, RoundingMode.HALF_UP);
        outputDTOList.sort(Comparator.comparing(OutSourceAllotOutputDTO::getCompanyId));
        System.out.println("分配耗时:" + (System.currentTimeMillis() - start));
        for (OutSourceAllotOutputDTO company : outputDTOList) {
            BigDecimal totalAmount = company.getAllotResult().stream().map(caseInfo -> getAmountByType(caseInfo, algorithm.getAmountType())).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avgAmount = totalAmount.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : totalAmount.divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.UP);
            int overDueDaysTotal = company.getAllotResult().stream().mapToInt(CaseInfo::getOverdueDays).sum();
            BigDecimal avgOverDueDays = overDueDaysTotal == 0 ? BigDecimal.ZERO : new BigDecimal(overDueDaysTotal).divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.UP);
            company.getAllotResult().sort(Comparator.comparing(caseInfo -> getAmountByType(caseInfo, algorithm.getAmountType())));
            BigDecimal max;
            BigDecimal min;
            if (CollectionUtils.isEmpty(company.getAllotResult())) {
                max = BigDecimal.ZERO;
                min = BigDecimal.ZERO;
            } else {
                max = company.getAllotResult().get(company.getAllotResult().size() - 1).getTotalOverdueAmount();
                min = company.getAllotResult().get(0).getTotalOverdueAmount();
            }
            System.out.println("companyId=" + company.getCompanyId() + ",占比:" + company.getProportion() +
                    ",分配总数=" + company.getAllotResult().size() +
                    ",件均金额=" + avgAmount + ",件均逾期天数" + avgOverDueDays +
                    ",最大单件金额" + max + ",最小单件金额" + min + ",偏移量:" + (avgAmount.subtract(avg)).divide(avg, 4, RoundingMode.HALF_UP));
        }
        System.out.println("本次案件均值" + avg);
    }*/

    /**
     * 校验是否达到评价金额波动限值
     *
     * @return true=达到  、 false=未达到
     */
    /*private static boolean checkGapLimit(List<OutSourceAllotOutputDTO> dtoList, RuleCodeAlgorithm algorithm) {
        // 空或0代表不限制金额波动
        if (Objects.isNull(algorithm.getGapLimit()) || Objects.equals(algorithm.getGapLimit(), (byte) 0)) {
            return false;
        }
        // 所有总欠款金额
        BigDecimal allTotalUnPaidAmount = BigDecimal.ZERO;
        // 所有总逾期金额
        BigDecimal allTotalOverDueAmount = BigDecimal.ZERO;
        // 所有案件数
        int allCaseNum = 0;
        for (OutSourceAllotOutputDTO outSourceAllotOutputDTO : dtoList) {
            List<CaseInfo> allotResult = outSourceAllotOutputDTO.getAllotResult();
            // 当前公司总金额
            BigDecimal companyTotalAmount = BigDecimal.ZERO;
            for (CaseInfo caseInfo : allotResult) {
                allTotalUnPaidAmount = allTotalUnPaidAmount.add(caseInfo.getTotalUnpaidAmount());
                allTotalOverDueAmount = allTotalOverDueAmount.add(caseInfo.getTotalOverdueAmount());
                allCaseNum++;
                if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                    companyTotalAmount = companyTotalAmount.add(caseInfo.getTotalUnpaidAmount());
                } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                    companyTotalAmount = companyTotalAmount.add(caseInfo.getTotalOverdueAmount());
                }
            }
            // 设置每个公司的平均金额
            if (companyTotalAmount.compareTo(BigDecimal.ZERO) == 0) {
                outSourceAllotOutputDTO.setAvgAmount(BigDecimal.ZERO);
            } else {
                outSourceAllotOutputDTO.setAvgAmount(companyTotalAmount.divide(new BigDecimal(allotResult.size()), 4, RoundingMode.HALF_UP));
            }
        }
        // 所有总平均欠款金额
        BigDecimal allAvgUnPaidAmount = allCaseNum == 0 ? BigDecimal.ZERO : allTotalUnPaidAmount.divide(new BigDecimal(allCaseNum), 4, RoundingMode.HALF_UP);
        // 所有总平均逾期金额
        BigDecimal allAvgOverDueAmount = allCaseNum == 0 ? BigDecimal.ZERO : allTotalOverDueAmount.divide(new BigDecimal(allCaseNum), 4, RoundingMode.HALF_UP);

        // 需要被比较的平均金额
        BigDecimal comparedAmount = BigDecimal.ZERO;
        if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
            comparedAmount = allAvgUnPaidAmount;
        } else if (Objects.equals(algorithm.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
            comparedAmount = allAvgOverDueAmount;
        }
        // 校验是否某个公司达到金额波动限值
        for (OutSourceAllotOutputDTO dto : dtoList) {
            BigDecimal divide = dto.getAvgAmount().divide(comparedAmount, 4, RoundingMode.HALF_UP);
            BigDecimal gap = divide.subtract(BigDecimal.ONE).abs().multiply(new BigDecimal(100));
            if (gap.compareTo(new BigDecimal(algorithm.getGapLimit())) > 0) {
                log.info("ruleCode={},companyId={},配置差值={},实际差值={}", algorithm.getRuleCode(), dto.getCompanyId(), algorithm.getGapLimit(), gap);
                return true;
            }
        }
        return false;
    }*/
}
