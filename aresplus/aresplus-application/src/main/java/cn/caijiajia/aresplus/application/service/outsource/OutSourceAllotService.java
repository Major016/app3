package cn.caijiajia.aresplus.application.service.outsource;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.application.feignclient.AresjobFeignClient;
import cn.caijiajia.aresplus.application.feignclient.req.CaseAllotReq;
import cn.caijiajia.aresplus.application.service.CaseInfoService;
import cn.caijiajia.aresplus.dto.enums.DistributionMode;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.model.AllotRunningModel;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.enums.AlgorithmType;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.collectionbase.enums.TurnProperty;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OutSourceAllotService {

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Autowired
    private CaseInfoConverter caseInfoConverter;

    @Autowired
    private AlgorithmHandle algorithmHandle;

    @Autowired
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Autowired
    private AresjobFeignClient aresjobFeignClient;

    @Autowired
    private OutSourceSaveAllotCaseInfo outSourceSaveAllotCaseInfo;

    @Autowired
    private CaseInfoService caseInfoService;


    public void outSourceManualAllot(ManualAllotRequest request, UserModel userModel) {
        // 协催
        AlgorithmType distributionMode = AlgorithmType.valueOf(request.getDistributionMode());
        if (StringUtils.equals(request.getTurnProperty(), TurnProperty.ASSIST.name())) {
            switch (distributionMode) {
                // 户数均分
                case NUMBER_AVERAGE:
                    processNumberAverage(request, userModel);
                    break;
                // 户数均分随机蛇形分配
                case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                    caseInfoService.processNumAvgSnake(request, userModel, RuleCategory.OUTER);
                    break;
                // 户数注水
                case NUMBER_WATER:
                    processNumberWater(request, userModel);
                    break;
                default:
                    // 处理未知的distributionMode
                    log.warn("Unknown distribution mode: {}", request.getDistributionMode());
                    break;
            }
        }else if (StringUtils.equals(request.getTurnProperty(), TurnProperty.MAJOR.name())) {
            switch (distributionMode) {
                // 户数均分随机蛇形分配
                case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                    caseInfoService.processNumAvgSnake(request, userModel, RuleCategory.OUTER);
                    break;
                default:
                    // 处理未知的distributionMode
                    log.warn("Unknown distribution mode: {}", request.getDistributionMode());
                    break;
            }
        }
    }

    // 处理户数均分逻辑
    private void processNumberAverage(ManualAllotRequest request, UserModel userModel) {
        CaseAllotReq caseAllotReq = buildNumAvgAllotReq(request, userModel);
        aresjobFeignClient.caseAllot(caseAllotReq);
    }

    /**
     * 构建CaseAllotReq对象
     * @param request
     * @param userModel
     * @return
     */
    private CaseAllotReq buildNumAvgAllotReq(ManualAllotRequest request, UserModel userModel) {
        CaseAllotReq caseAllotReq = new CaseAllotReq();
        UserModel reqUserModel = UserModel.builder()
                .userId(userModel.getUserId())
                .userName(userModel.getUserName())
                .realName(userModel.getRealName())
                .deptId(userModel.getDeptId())
                .deptName(userModel.getDeptName())
                .build();
        caseAllotReq.setAmountType(request.getAmountType());
        caseAllotReq.setDistributionMode(DistributionMode.NUMBER_AVERAGE.name());
        caseAllotReq.setUserModel(reqUserModel);
        caseAllotReq.setTurnProperty(TurnProperty.ASSIST.name());
        caseAllotReq.setRuleCategory(RuleCategory.OUTER.name());
        caseAllotReq.setCaseNumbers(request.getCaseNumbers());
        caseAllotReq.setUserIds(request.getUserIdList());
        caseAllotReq.setAssistDays(request.getAssistDays());
        return caseAllotReq;
    }

    /**
     * 处理户数注水逻辑
     * @param request
     * @param userModel
     */
    private void processNumberWater(ManualAllotRequest request, UserModel userModel) {
        List<String> caseNumberList = request.getCaseNumbers();
        if (CollectionUtils.isEmpty(caseNumberList)) {
            return;
        }

        List<PlcUser> userList = plcUserMapper.findByIds(request.getUserIdList());
        if (CollectionUtils.isEmpty(userList)) {
            return;
        }

        DistributeContext distributeContext = buildWaterDistributeContext(userList, caseNumberList, request);
        // 获取具体算法实现类并执行分案，待分配经办不需排序整理
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, null);

        // 保存分案数据
        outSourceSaveAllotCaseInfo.saveAllotCaseInfoForWater(userModel, distributeContext.getUserList(), request.getAssistDays());
    }

    /**
     * 构建注水算法的DistributeContext对象
     * @param userList
     * @param caseNumberList
     * @param request
     * @return
     */
    private DistributeContext buildWaterDistributeContext(List<PlcUser> userList, List<String> caseNumberList, ManualAllotRequest request) {
        DistributeContext distributeContext = new DistributeContext();
        LinkedList<AllotRunningModel> allotRunningModels = initAllotRunningModel(userList, caseNumberList);
        // 初始化分案模型
        allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getStockOverdueMoney)
                .thenComparing(AllotRunningModel::getRandomValue));
        distributeContext.setUserList(allotRunningModels);

        List<CaseInfo> caseInfoList = plcCaseInfoMapper.findByCaseNumberListForAllot(caseNumberList);
        // 案件根据逾期总金额倒序
        caseInfoList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<CaseInfoModel> caseInfoModelList = caseInfoConverter.toCaseInfoModelList(caseInfoList);
        distributeContext.setCaseInfoList(caseInfoModelList);
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_WATER);
        distributeContext.setRuleId(request.getRuleId());
        distributeContext.setAmountType(request.getAmountType());
        return distributeContext;
    }

    /**
     * 初始化注水算法的分案模型
     * @param userList
     * @param caseNumberList
     * @return
     */
    private LinkedList<AllotRunningModel> initAllotRunningModel(List<PlcUser> userList, List<String> caseNumberList) {
        LinkedList<AllotRunningModel> allotRunningModels = Lists.newLinkedList();
        for (PlcUser user : userList) {
            AllotRunningModel allotRunningModel = new AllotRunningModel();
            allotRunningModel.setHandleId(user.getId());
            allotRunningModel.setEmployeeNumber(user.getEmployeeNumber());
            // 经办名下存量案件逾期总金额，已剔除经办名下案件与所选案件相同的案件
            allotRunningModel.setStockOverdueMoney(handleStockOverdueMoneyForManual(caseNumberList, user.getId()));
            allotRunningModel.setRandomValue(new Random().nextInt());
            allotRunningModels.add(allotRunningModel);
        }
        return allotRunningModels;
    }

    /**
     * 处理注水算法的经办名下存量案件逾期总金额
     * @param caseNumbers
     * @param userId
     * @return
     */
    public BigDecimal handleStockOverdueMoneyForManual(List<String> caseNumbers, Long userId) {
        BigDecimal stockMoney = new BigDecimal(0);
        List<CaseInfoRecord> caseInfoRecords = plcCaseInfoRecordMapper.findByAssistCollectorId(userId);

        if (CollectionUtils.isNotEmpty(caseInfoRecords)) {
            //计算出当初经办下所有的客户号，与当前选择的案件信息计算差集
            List<String> caseNumbersForUser = caseInfoRecords.stream().map(CaseInfoRecord::getCaseNumber).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(caseNumbersForUser)) {
                caseNumbersForUser.removeAll(caseNumbers);
            }
            //拿差集进行当前经办名下存量案件金额计算
            //差集为空，直接return 0
            if (CollectionUtils.isNotEmpty(caseNumbersForUser)) {
                stockMoney = plcCaseInfoMapper.getTotalOverdueAmount(caseNumbersForUser);
            }
        }
        return stockMoney;
    }

}
