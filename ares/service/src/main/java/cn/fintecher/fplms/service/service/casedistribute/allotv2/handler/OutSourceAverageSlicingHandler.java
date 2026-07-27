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
import cn.fintecher.fplms.service.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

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
public class OutSourceAverageSlicingHandler extends AlgorithmAbstractHandler {

    @Autowired
    private OutCompanyDistributeConfigRepository outCompanyDistributeConfigRepository;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    @SuppressWarnings("unchecked")
    @Override
    public List<OutSourceAllotOutputDTO> dealAllot(AllotInputDTO allotInputDTO) {
        log.info("ruleCode={}开始执行户数均分切片算法，待分配案件数={}",allotInputDTO.getRuleCode(),allotInputDTO.getCaseInfoList().size());
        RuleCodeAlgorithm algorithmConfig = super.getAlgorithm(allotInputDTO.getRuleCode());
        if (Objects.isNull(algorithmConfig)) {
            return null;
        }
        return this.allotProcess(algorithmConfig, allotInputDTO.getCaseInfoList(), allotInputDTO.getAllocatedList());
    }

    private /*static*/ List<OutSourceAllotOutputDTO> allotProcess(RuleCodeAlgorithm algorithmConfig, List<CaseInfo> caseInfoList, List<Long> allocatedList) {
        int totalCaseNum = caseInfoList.size();
        // 装配待分配公司的规则配置
        List<OutSourceAllotOutputDTO> companyAllotResult =
                outCompanyDistributeConfigRepository.findByRuleCodeAndCompanyIdIn(algorithmConfig.getRuleCode(),allocatedList).stream()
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
        /*// mock
        long start = System.currentTimeMillis();
        List<OutSourceAllotOutputDTO> companyAllotResult = mockDTOList();*/
        // 若资源分配方式DEPARTMENT为设置待分配公司的案件数比例
        if (Objects.equals(algorithmConfig.getResourceType(), AlgorithmResourceTypeEnum.DEPARTMENT.getType())) {
            this.setOutCompanyProportionByDepartment(companyAllotResult);
        }
        log.info("委外算法公司属性初始化完毕:{}", companyAllotResult);
        // 根据逾期天数建立切片(按照天数把案件划分)
        Map<Integer, List<CaseInfo>> overDueDaysCaseMap = caseInfoList.stream()
                .collect(Collectors.groupingBy(CaseInfo::getOverdueDays));
        TreeMap<Integer, List<CaseInfo>> shardingMap = new TreeMap<>(Comparator.comparing(Integer::intValue));
        shardingMap.putAll(overDueDaysCaseMap);
        // other切片用来存将每个切片中未分配的案件(提前初始化长度增强性能)
        List<CaseInfo> otherSharding = new ArrayList<>(1000);
        // 是否取尾部的分片,true=取尾部,false=取头部(此字段每次循环都会取反)
        boolean isLastSharding = false;
        // 分片内部案件金额倒序(此字段每次循环都会取反),true为从大到小,false为从小到大
        AtomicBoolean amountDesc = new AtomicBoolean(true);
        // 重点逻辑:取分片并发牌
        while (!shardingMap.isEmpty()) {
            // 获取待分配的分片
            Map.Entry<Integer, List<CaseInfo>> allotEntry = isLastSharding ? shardingMap.pollLastEntry() : shardingMap.pollFirstEntry();
            // 获取完分片把isLastSharding取反
            isLastSharding = !isLastSharding;
            List<CaseInfo> toAllotCaseList = allotEntry.getValue();
            // 根据算法配置取按照哪一种金额排序
            if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                toAllotCaseList.sort((c1, c2) -> amountDesc.get() ?
                        c2.getTotalUnpaidAmount().subtract(c1.getTotalUnpaidAmount()).compareTo(BigDecimal.ZERO) :
                        c1.getTotalUnpaidAmount().subtract(c2.getTotalUnpaidAmount()).compareTo(BigDecimal.ZERO));
            } else if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                toAllotCaseList.sort((c1, c2) -> amountDesc.get() ?
                        c2.getTotalOverdueAmount().subtract(c1.getTotalOverdueAmount()).compareTo(BigDecimal.ZERO) :
                        c1.getTotalOverdueAmount().subtract(c2.getTotalOverdueAmount()).compareTo(BigDecimal.ZERO));
            }
            AtomicBoolean shardingInsideDesc = new AtomicBoolean(amountDesc.get());
            amountDesc.set(!amountDesc.get());
            // 重点函数:发牌
            List<CaseInfo> remainCaseList = sendCase(companyAllotResult, toAllotCaseList, toAllotCaseList.size(), algorithmConfig, shardingInsideDesc);
            log.info("ruleCode={}户数均分切片算法，常规切片分案结束,还剩{}个案子进入other切片", algorithmConfig.getRuleCode(), remainCaseList.size());
            // 发完牌对公司进行分配金额排序,排序方式与案件排序相反,true=从小到大,false=从大到小
            if (amountDesc.get()) {
                companyAllotResult.sort(Comparator.comparing(OutSourceAllotOutputDTO::getAmountSum));
            } else {
                companyAllotResult.sort(Comparator.comparing(OutSourceAllotOutputDTO::getAmountSum).reversed());
            }
            // 剩余案件放入other分片
            otherSharding.addAll(remainCaseList);
        }
        // 最后一轮对other分片进行发牌
        if (CollectionUtils.isNotEmpty(otherSharding)) {
            sendCaseByLastSharding(companyAllotResult, otherSharding, algorithmConfig, amountDesc.get(), totalCaseNum);
        }
        log.info("rule={},算法为户数均分切片，分配完毕,时间:{}",algorithmConfig.getRuleCode(), DateUtils.convert2Str(new Date(),DateUtils.YMDHMS2));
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
     * @param outputDTOList   分配结果
     * @param caseInfoList    待分配案件
     * @param shardingCaseNum 当前分片总案件数
     * @param algorithmConfig 分案配置
     * @return 剩余未分配案件
     */
    private /*static*/ List<CaseInfo> sendCase(List<OutSourceAllotOutputDTO> outputDTOList, List<CaseInfo> caseInfoList, int shardingCaseNum, RuleCodeAlgorithm algorithmConfig, AtomicBoolean amountDesc) {
        // (当待分配案件数<可分配公司数 || 案件分完) 跳出递归
        if (caseInfoList.size() < outputDTOList.stream().filter(dto -> !dto.isCurrentShardLimit()).count()
                || CollectionUtils.isEmpty(caseInfoList)) {
            // 跳出递归前,初始化各个公司的当前分片属性
            outputDTOList.forEach(company -> {
                company.setCurrentShardNum(0);
                company.setCurrentShardLimit(false);
                if (Objects.equals(algorithmConfig.getAvoidType(), AlgorithmAvoidTypeEnum.AVOID_PRE.getType())) {
                    company.setAvoidPre(true);
                }
            });
            return caseInfoList;
        } else {
            /*
             如果需要规避前手且剩下的案件的前手id都一致,则将所有公司设置为不规避前手
             解释:走到这代表分配了n轮,剩下的案件全为同一个公司的前手规避项,将这些案件进行兜底分配,不然会无法跳出递归
             */
            if (Objects.equals(algorithmConfig.getAvoidType(), AlgorithmAvoidTypeEnum.AVOID_PRE.getType())) {
                // 函数-判断案件集合是否全为一个前手公司 或 只剩下一个未达到分配上限公司
                if (avoidIsOnlyOne(caseInfoList, outputDTOList.stream().map(OutSourceAllotOutputDTO::getCompanyId).collect(Collectors.toList())) ||
                        notLimitOnlyOne(outputDTOList)) {
                    outputDTOList.forEach(company -> company.setAvoidPre(false));
                }
            }

            for (OutSourceAllotOutputDTO company : outputDTOList) {
                // 该公司如果已经分配完毕,跳出
                if (company.isCurrentShardLimit()) {
                    continue;
                }
                // 如果需要规避前手且前手公司id与当前公司id一致,则跳过该公司
                if (company.isAvoidPre()) {
                    CaseInfo caseInfo = caseInfoList.get(0);
                    if (Objects.equals(caseInfo.getPreOutSourceId(), company.getCompanyId())) {
                        continue;
                    }
                }
                BigDecimal companyCaseNumLimit = new BigDecimal(shardingCaseNum).multiply(company.getProportion()).setScale(4, RoundingMode.UP);
                // 当前分片总案件数*公司分配系数 compareTo 当前分片已分配案件数
                if (companyCaseNumLimit.compareTo(new BigDecimal(company.getCurrentShardNum())) > 0) {
                    CaseInfo caseInfo = caseInfoList.get(0);
                    company.getAllotResult().add(caseInfo);
                    company.setCurrentShardNum(company.getCurrentShardNum() + 1);
                    if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                        company.setAmountSum(company.getAmountSum().add(caseInfo.getTotalUnpaidAmount()));
                    } else if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                        company.setAmountSum(company.getAmountSum().add(caseInfo.getTotalOverdueAmount()));
                    }
                    caseInfoList.remove(0);
                    // 案件发完也跳出递归
                    if (CollectionUtils.isEmpty(caseInfoList)) {
                        // 跳出递归前,初始化各个公司的当前分片属性字段
                        outputDTOList.forEach(dto -> {
                            dto.setCurrentShardNum(0);
                            dto.setCurrentShardLimit(false);
                        });
                        return new ArrayList<>();
                    }
                } else {
                    company.setCurrentShardLimit(true);
                }
            }
            // 排序取反
            amountDesc.set(!amountDesc.get());
            // 案件排序
            caseInfoList.sort((a, b) -> {
                        if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                            return amountDesc.get() ? b.getTotalUnpaidAmount().subtract(a.getTotalUnpaidAmount()).compareTo(BigDecimal.ZERO)
                                    : a.getTotalUnpaidAmount().subtract(b.getTotalUnpaidAmount()).compareTo(BigDecimal.ZERO);
                        } else if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                            return amountDesc.get() ? b.getTotalOverdueAmount().subtract(a.getTotalOverdueAmount()).compareTo(BigDecimal.ZERO)
                                    : a.getTotalOverdueAmount().subtract(b.getTotalOverdueAmount()).compareTo(BigDecimal.ZERO);
                        } else {
                            // 默认按逾期金额
                            return amountDesc.get() ? b.getTotalOverdueAmount().subtract(a.getTotalOverdueAmount()).compareTo(BigDecimal.ZERO)
                                    : a.getTotalOverdueAmount().subtract(b.getTotalOverdueAmount()).compareTo(BigDecimal.ZERO);
                        }
                    }
            );
            // 公司排序(amountDesc=true,正序;amountDesc=false,倒序)
            outputDTOList
                    .sort(amountDesc.get() ? Comparator.comparing(OutSourceAllotOutputDTO::getAmountSum) : Comparator.comparing(OutSourceAllotOutputDTO::getAmountSum).reversed());
            // 递归
            return sendCase(outputDTOList, caseInfoList, shardingCaseNum, algorithmConfig, amountDesc);
        }
    }

    /**
     * 最后一轮other分片发牌
     *
     * @param outputDTOList   分配结果
     * @param caseInfoList    待分配案件
     * @param algorithmConfig 分案配置
     */
    private /*static*/ void sendCaseByLastSharding(List<OutSourceAllotOutputDTO> outputDTOList, List<CaseInfo> caseInfoList, RuleCodeAlgorithm algorithmConfig, boolean amountDesc, int totalCaseNum) {
        // 排序标识(这里注意，与之前正常分片相反,true=逾期天数+逾期总金额正序,false=逾期天数+逾期总金额逆序)
        boolean ascFlag = !amountDesc;
        // 把案件进行逾期天数和欠款/逾期总金额进行组合排序,当前为从小到大正序
        if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
            caseInfoList.sort(Comparator.comparing(CaseInfo::getOverdueDays).thenComparing(CaseInfo::getTotalUnpaidAmount));
        } else if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
            caseInfoList.sort(Comparator.comparing(CaseInfo::getOverdueDays).thenComparing(CaseInfo::getTotalOverdueAmount));
        }
        // 计算待分配公司的平均逾期天数,并进行逾期天数和分配总金额进行组合排序
        List<OutSourceAllotOutputDTO> sortedCompanyList;
        // 案件升序则公司降序
        if (ascFlag) {
            sortedCompanyList = outputDTOList.stream().peek(company -> {
                int totalOverDueDays = company.getAllotResult().stream().mapToInt(CaseInfo::getOverdueDays).sum();
                if (CollectionUtils.isEmpty(company.getAllotResult())) {
                    company.setOverDueDaysAverage(BigDecimal.ZERO);
                } else {
                    company.setOverDueDaysAverage(new BigDecimal(totalOverDueDays).divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.UP));
                }
            }).sorted((Comparator.comparing(OutSourceAllotOutputDTO::getOverDueDaysAverage).reversed())
                    .thenComparing(OutSourceAllotOutputDTO::getAmountSum).reversed()).collect(Collectors.toList());
        }
        // 案件降序则公司升序
        else {
            sortedCompanyList = outputDTOList.stream().peek(company -> {
                int totalOverDueDays = company.getAllotResult().stream().mapToInt(CaseInfo::getOverdueDays).sum();
                if (CollectionUtils.isEmpty(company.getAllotResult())) {
                    company.setOverDueDaysAverage(BigDecimal.ZERO);
                } else {
                    company.setOverDueDaysAverage(new BigDecimal(totalOverDueDays).divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.UP));
                }
            }).sorted((Comparator.comparing(OutSourceAllotOutputDTO::getOverDueDaysAverage))
                    .thenComparing(OutSourceAllotOutputDTO::getAmountSum)).collect(Collectors.toList());
        }


        // 开始发牌
        List<Long> companyIdList = sortedCompanyList.stream().map(OutSourceAllotOutputDTO::getCompanyId).collect(Collectors.toList());
        LinkedList<CaseInfo> allotCaseList = new LinkedList<>(caseInfoList);
        int limitNum = 0;
        int loopNum = 0;
        firstLoop:
        while (CollectionUtils.isNotEmpty(allotCaseList)) {
            // 如果规避前手且案件都为一个公司,把所有公司规避前手的配置改为false
            if (Objects.equals(algorithmConfig.getAvoidType(), AlgorithmAvoidTypeEnum.AVOID_PRE.getType())) {
                // 函数-判断案件集合是否全为一个前手公司 或 只剩下一个未达到分配上线的公司
                if (avoidIsOnlyOne(allotCaseList, companyIdList) || notLimitOnlyOne(sortedCompanyList)) {
                    sortedCompanyList.forEach(company -> company.setAvoidPre(false));
                }
            }
            // 记录达到分配上限的公司数
            for (OutSourceAllotOutputDTO company : sortedCompanyList) {
                if (company.isCurrentShardLimit()) {
                    continue;
                }
                BigDecimal companyCaseNumLimit = new BigDecimal(totalCaseNum).multiply(company.getProportion()).setScale(4, RoundingMode.UP);
                // 总案件数*公司分配系数 compareTo 当前已分配案件数
                if (companyCaseNumLimit.compareTo(new BigDecimal(company.getAllotResult().size())) > 0) {
                    CaseInfo caseInfo = allotCaseList.pollFirst();
                    if (Objects.isNull(caseInfo)) {
                        break firstLoop;
                    }
                    // 如果需要规避前手且前手公司id与当前公司id一致,则跳过该公司,并把caseInfo放回去
                    if (company.isAvoidPre() && Objects.equals(caseInfo.getPreOutSourceId(), company.getCompanyId())) {
                        allotCaseList.addFirst(caseInfo);
                        continue;
                    }
                    company.getAllotResult().add(caseInfo);
                    company.setCurrentShardNum(company.getCurrentShardNum() + 1);
                    if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                        company.setAmountSum(company.getAmountSum().add(caseInfo.getTotalUnpaidAmount()));
                    } else if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                        company.setAmountSum(company.getAmountSum().add(caseInfo.getTotalOverdueAmount()));
                    }
                    // 如果案件分完了,结束整个大循环
                    if (CollectionUtils.isEmpty(caseInfoList)) {
                        break firstLoop;
                    }
                } else {
                    limitNum++;
                    company.setCurrentShardLimit(true);
                }
            }
            log.info("ruleCode={}other分片剩余案件数={}", algorithmConfig.getRuleCode(), allotCaseList.size());
            Collections.reverse(allotCaseList);
            // 如果所有公司都达到了分配上限,停止loop
            if (limitNum == sortedCompanyList.size()) {
                break;
            }
            loopNum++;
            // 类似看门狗,防止有bug死循环,达到一定次数强制退出while循环
            if (loopNum >= 1000000) {
                break;
            }
        }
        // 如果还有案件未分完,先将公司按照分配比例倒序,然后进行均撒
        outputDTOList.sort(Comparator.comparing(OutSourceAllotOutputDTO::getProportion).reversed());
        loop:
        while (CollectionUtils.isNotEmpty(allotCaseList)) {
            for (OutSourceAllotOutputDTO company : outputDTOList) {
                CaseInfo caseInfo = allotCaseList.pollFirst();
                if (Objects.nonNull(caseInfo)) {
                    company.getAllotResult().add(caseInfo);
                    if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType())) {
                        company.setAmountSum(company.getAmountSum().add(caseInfo.getTotalUnpaidAmount()));
                    } else if (Objects.equals(algorithmConfig.getAmountType(), AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType())) {
                        company.setAmountSum(company.getAmountSum().add(caseInfo.getTotalOverdueAmount()));
                    }
                }
                if (CollectionUtils.isEmpty(allotCaseList)) {
                    break loop;
                }
            }
        }

    }

    private static boolean avoidIsOnlyOne(List<CaseInfo> caseInfoList,List<Long> companyIdList) {
        HashSet<Long> preOutSourceSet = new HashSet<>();
        for (CaseInfo caseInfo : caseInfoList) {
            preOutSourceSet.add(caseInfo.getPreOutSourceId());
        }
        if (preOutSourceSet.size() == 1) {
            Long id = preOutSourceSet.iterator().next();
            return companyIdList.contains(id);
        }
        return false;
    }

    /**
     * 未达到limit上线的公司是否只剩一个
     */
    private static boolean notLimitOnlyOne(List<OutSourceAllotOutputDTO> companyList) {
        List<OutSourceAllotOutputDTO> notLimit = companyList.stream().filter(c -> !c.isCurrentShardLimit()).collect(Collectors.toList());
        return notLimit.size() == 1;
    }

    /*private static List<OutSourceAllotOutputDTO> mockDTOList() {
      *//*List<OutSourceAllotOutputDTO> companyAllotResult = outCompanyDistributeConfigRepository.findAllById(allocatedList).stream()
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
                }).collect(Collectors.toList());*//*
        List<OutSourceAllotOutputDTO> dtoList = new ArrayList<>();
        OutSourceAllotOutputDTO dto1 = new OutSourceAllotOutputDTO();
        dto1.setAllotResult(new ArrayList<>(2000));
        dto1.setBeAllot(1L);
        dto1.setCompanyId(1L);
        dto1.setDeptId(1L);
        dto1.setProportion(new BigDecimal("0.15"));

        OutSourceAllotOutputDTO dto2 = new OutSourceAllotOutputDTO();
        dto2.setAllotResult(new ArrayList<>(2000));
        dto2.setBeAllot(2L);
        dto2.setCompanyId(2L);
        dto2.setDeptId(2L);
        dto2.setProportion(new BigDecimal("0.15"));

        OutSourceAllotOutputDTO dto3 = new OutSourceAllotOutputDTO();
        dto3.setAllotResult(new ArrayList<>(2000));
        dto3.setBeAllot(3L);
        dto3.setCompanyId(3L);
        dto3.setDeptId(3L);
        dto3.setProportion(new BigDecimal("0.15"));

        OutSourceAllotOutputDTO dto4 = new OutSourceAllotOutputDTO();
        dto4.setAllotResult(new ArrayList<>(2000));
        dto4.setBeAllot(4L);
        dto4.setCompanyId(4L);
        dto4.setDeptId(4L);
        dto4.setProportion(new BigDecimal("0.15"));

        OutSourceAllotOutputDTO dto5 = new OutSourceAllotOutputDTO();
        dto5.setAllotResult(new ArrayList<>(2000));
        dto5.setBeAllot(5L);
        dto5.setCompanyId(5L);
        dto5.setDeptId(5L);
        dto5.setProportion(new BigDecimal("0.15"));

        OutSourceAllotOutputDTO dto6 = new OutSourceAllotOutputDTO();
        dto6.setAllotResult(new ArrayList<>(2000));
        dto6.setBeAllot(6L);
        dto6.setCompanyId(6L);
        dto6.setDeptId(6L);
        dto6.setProportion(new BigDecimal("0.25"));

        dtoList.add(dto1);
        dtoList.add(dto2);
        dtoList.add(dto3);
        dtoList.add(dto4);
        dtoList.add(dto5);
        dtoList.add(dto6);
        return dtoList;
    }

    private static List<CaseInfo> mockCaseInfoList() {
        List<CaseInfo> list = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            CaseInfo caseInfo = new CaseInfo();
            int j = i + 1;
            caseInfo.setId((long) j);
            caseInfo.setOverdueDays((int) (Math.random() * 7 + 8));
            caseInfo.setPreOutSourceId((long) (Math.random() * 10 + 1));
            caseInfo.setTotalUnpaidAmount(BigDecimal.valueOf(Math.random() * 100000 +1).setScale(4, RoundingMode.UP));
            caseInfo.setTotalOverdueAmount(BigDecimal.valueOf(Math.random() * 100000 +1).setScale(4, RoundingMode.UP));
            list.add(caseInfo);
        }
        return list;
    }

    public static void main(String[] args) {
        RuleCodeAlgorithm algorithm = new RuleCodeAlgorithm();
        algorithm.setAmountType(AlgorithmAmountTypeEnum.TOTAL_AMOUNT.getType());
        algorithm.setAvoidType(AlgorithmAvoidTypeEnum.AVOID_PRE.getType());
        long start = System.currentTimeMillis();
        List<OutSourceAllotOutputDTO> dtoList = allotProcess(algorithm, mockCaseInfoList(), new ArrayList<>());
        System.out.println("分配耗时:" + (System.currentTimeMillis() - start));
        for (OutSourceAllotOutputDTO company : dtoList) {
            BigDecimal totalAmount = company.getAllotResult().stream().map(CaseInfo::getTotalUnpaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avgAmount = totalAmount.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : totalAmount.divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.UP);
            int overDueDaysTotal = company.getAllotResult().stream().mapToInt(CaseInfo::getOverdueDays).sum();
            BigDecimal avgOverDueDays = overDueDaysTotal == 0 ? BigDecimal.ZERO : new BigDecimal(overDueDaysTotal).divide(new BigDecimal(company.getAllotResult().size()), 4, RoundingMode.UP);
            company.getAllotResult().sort(Comparator.comparing(CaseInfo::getTotalUnpaidAmount));
            BigDecimal max;
            BigDecimal min;
            if (CollectionUtils.isEmpty(company.getAllotResult())) {
                max = BigDecimal.ZERO;
                min = BigDecimal.ZERO;
            } else {
                max = company.getAllotResult().get(company.getAllotResult().size() - 1).getTotalUnpaidAmount();
                min = company.getAllotResult().get(0).getTotalUnpaidAmount();
            }
            System.out.println("companyId=" + company.getCompanyId() + ",占比:" + company.getProportion() +
                    ",分配总数=" + company.getAllotResult().size() +
                    ",件均金额=" + avgAmount + ",件均逾期天数" + avgOverDueDays +
                    ",最大单件金额" + max + ",最小单件金额" + min);
        }
    }*/
}
