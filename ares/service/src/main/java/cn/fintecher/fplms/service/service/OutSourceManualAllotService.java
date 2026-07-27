package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.req.ManualAllotRequest;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.request.CaseAllotReq;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.AresjobFeignClient;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordExtRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.resource.UserResource;
import cn.fintecher.fplms.service.service.enums.AlgorithmAmountTypeEnum;
import cn.fintecher.fplms.service.utils.AllotCaseReqConvert;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**  委外手动分配
 * @Author: chenyuhu
 * @Date: 2021/8/27 17:43
 * @Description:
 */
@Service
@Slf4j
public class OutSourceManualAllotService {

    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private JPAQueryFactory jpaQueryFactory;

    @Autowired
    private UserResource managementClient;

    @Autowired
    private CaseInfoRecordService caseInfoRecordService;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private CaseTurnRecordService caseTurnRecordService;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private MsgNoticeService msgNoticeService;

    @Autowired
    private AllotCaseService allotCaseService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ManualAllotForMajorService manualAllotForMajorService;

    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    @Autowired
    @Lazy
    private OutSourceManualAllotService interiorOutSourceManualAllotService;

    @Autowired
    private Configs configs;
    @Autowired
    private AresjobFeignClient aresjobFeignClient;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private CaseInfoRecordExtRepository caseInfoRecordExtRepository;

    /**
     * 处理分配的客户信息
     * @param manualAllotCaseRequest
     * @return
     */
    public List<CaseInfo> dealWithCaseInfo(ManualAllotCaseRequest manualAllotCaseRequest){
        List<CaseInfo> caseInfoList ;
        QCaseInfo caseInfo = QCaseInfo.caseInfo;
        if (manualAllotCaseRequest.getIsFullData() && Objects.nonNull(manualAllotCaseRequest.getOutSourceCasePoolRequest())) {
            BooleanBuilder builder = manualAllotCaseRequest.getOutSourceCasePoolRequest().generateQueryBuilder();
            caseInfoList = jpaQueryFactory.select(
                    Projections.bean(CaseInfo.class,
                            caseInfo.caseNumber,
                            caseInfo.totalOverdueAmount,
                            caseInfo.overdueDays,
                            caseInfo.ruleCode,
                            caseInfo.ruleName,
                            caseInfo.ruleCategory,
                            caseInfo.entrustEndDate
                    )
            ).from(caseInfo).where(builder).fetchResults().getResults();
        }else {
            caseInfoList = IterableUtils.toList(caseInfoRepository.findAll(caseInfo.caseNumber.in(manualAllotCaseRequest.getCaseNumbers())));
        }
        return caseInfoList;
    }

    /**
     * 进行手动分案
     * @param manualAllotCaseRequest
     */
    public void outSourceManualAllot(ManualAllotCaseRequest manualAllotCaseRequest, UserModel userModel){
        //客户信息
        List<CaseInfo> caseInfoList = dealWithCaseInfo(manualAllotCaseRequest);
        //催收员信息
        List<HandleResponse> handlersInfo = new ArrayList<>(manualAllotCaseRequest.getHandleResponses());
        //排除切片算法
        if (manualAllotCaseRequest.getDistributionMode()!= DistributionMode.NUMBER_AVERAGE_SLICING_ALGORITHM) {
            if (manualAllotForMajorService.proportionAllNull(handlersInfo)){
                log.info("催收资源分案系数全部为0,不能进行分案");
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "催收资源分案系数全部为0,不能进行分案");
            }
        }
        switch (manualAllotCaseRequest.getTurnProperty()) {
            //普通分配 需要考虑分案开关和排班
            case MAJOR:
                //当前规则码下的催收资源过滤（排班开关、参与分案、用户开关）
                List<User> users= allotCaseService.collectionFiltration(handlersInfo.stream().map(HandleResponse::getUserId).collect(Collectors.toList()));
                if (users.isEmpty()) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "勾选的催收资源未参与分案");
                }
                Type type = new TypeToken<List<HandleResponse>>() {}.getType();
                List<HandleResponse> majorHandlers = modelMapper.map(users,type);
                log.info("勾选的催收资源通过参与分案过滤后数量：{}", users.size());
                //主催分配
                manualAllotCaseForMajor(manualAllotCaseRequest, userModel, caseInfoList, majorHandlers);
                break;
            //协催分配
            case ASSIST:
                //过滤系数大于0的经办
                List<HandleResponse> assistHandlers = handlersInfo.stream().filter(v -> Objects.nonNull(v.getProportion()) && v.getProportion().compareTo(BigDecimal.ZERO) > 0)
                        .collect(Collectors.toList());
                //协催分配
                manualAllotCaseForAssist(manualAllotCaseRequest, userModel, caseInfoList, assistHandlers);
                break;
            default:
        }

    }

    private void manualAllotCaseForMajor(ManualAllotCaseRequest manualAllotCaseRequest, UserModel userModel, List<CaseInfo> caseInfoList, List<HandleResponse> handlers) {
        switch (manualAllotCaseRequest.getDistributionMode()){
            case NUMBER_AVERAGE:
                //户数均分
                CaseAllotReq caseAllotReq = new CaseAllotReq();
                caseAllotReq.setAmountType(manualAllotCaseRequest.getAmountType());
                caseAllotReq.setDistributionMode(manualAllotCaseRequest.getDistributionMode().name());
                UserModel reqUserModel = UserModel.builder()
                        .userId(userModel.getUserId())
                        .userName(userModel.getUserName())
                        .realName(userModel.getRealName())
                        .build();
                caseAllotReq.setUserModel(reqUserModel);
                caseAllotReq.setTurnProperty(TurnProperty.MAJOR.name());
                caseAllotReq.setRuleCategory(RuleCategory.OUTER.name());
                List<String> casNumberList = caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList());
                caseAllotReq.setCaseNumbers(casNumberList);
                caseAllotReq.setUserIds(handlers.stream().map(HandleResponse::getId).collect(Collectors.toList()));
                aresjobFeignClient.caseAllot(caseAllotReq);
                break;
            // 户数均分随机蛇形分配
            case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                ManualAllotRequest manualAllotRequest = AllotCaseReqConvert.toManualAllotRequest(manualAllotCaseRequest, caseInfoList, handlers);
                aresPlusFeignClient.outSourceManualAllot(manualAllotRequest, userModel.getToken());
                break;
            //户数注水
            case NUMBER_WATER:
                outerManualAllotNumberWater(caseInfoList, handlers, userModel);
                break;
            default:
                break;
        }
    }

    private void manualAllotCaseForAssist(ManualAllotCaseRequest request, UserModel userModel, List<CaseInfo> caseInfoList, List<HandleResponse> handlers) {
        ManualAllotRequest manualAllotRequest = new ManualAllotRequest();
        manualAllotRequest.setCaseNumbers(caseInfoList.stream().map(CaseInfo::getCaseNumber).collect(Collectors.toList()));
        manualAllotRequest.setUserIdList(handlers.stream().map(HandleResponse::getUserId).collect(Collectors.toList()));
        manualAllotRequest.setAmountType(StringUtils.isBlank(request.getAmountType()) ? AlgorithmAmountTypeEnum.OVERDUE_AMOUNT.getType() : request.getAmountType());
        manualAllotRequest.setDistributionMode(request.getDistributionMode().name());
        manualAllotRequest.setAssistDays(request.getAssistDays());
        manualAllotRequest.setTurnProperty(TurnProperty.ASSIST.name());
        aresPlusFeignClient.outSourceManualAllot(manualAllotRequest, userModel.getToken());
    }

    /**
     *  委外分配 - 户数注水
     * @param caseInfoList
     * @param handlers
     */
    public void outerManualAllotNumberWater(List<CaseInfo> caseInfoList,
                                            List<HandleResponse> handlers,
                                            UserModel operationUser) {
        log.info("委外户数注水,案件数量：{},开始时间:{}", caseInfoList.size(),LocalDateUtils.getDateStr());
        /*
         * 分配数据模型
         **/
//        LinkedList<AllotRunningModel> distributeModels = new LinkedList<>();
        Map<Long, AllotRunningModel> allotModelMap = new HashMap<>();
        for (HandleResponse user : handlers) {
            AllotRunningModel preExecution = new AllotRunningModel();
            preExecution.setHandleId(user.getId());
            preExecution.setCollectorCode(user.getEmployeeNumber());
            // 经办名下存量案件逾期总金额，已剔除经办名下案件与所选案件相同的案件
            preExecution.setStockOverdueMoney(caseInfoRecordService.handleStockOverdueMoneyForManual(caseInfoList,user.getId()));
//            distributeModels.add(preExecution);
            allotModelMap.put(user.getId(),preExecution);
        }
        // 将案件按逾期金额进行降序排序
        caseInfoList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
        LinkedList<CaseInfo> caseInfoLinkedList = Lists.newLinkedList(caseInfoList);
        //进行分案
        outerNumberWaterProcess(caseInfoLinkedList, allotModelMap);
        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        //处理分案中的数据
        dealWithAllotResult(runningModels,operationUser);
        log.info("委外户数注水分配结束,结束时间:{}",LocalDateUtils.getDateStr());
    }

    /**
     * 户数注水分案过程
     * @param caseInfoLinkedList
     * @param allotModelMap
     */
    public void outerNumberWaterProcess(LinkedList<CaseInfo> caseInfoLinkedList,
                                   Map<Long,AllotRunningModel> allotModelMap) {
        while (caseInfoLinkedList.size() > 0) {
            List<AllotRunningModel> allotRunningModels = allotRunningModels(allotModelMap);
            AllotRunningModel runningModel = allotRunningModels.get(0);
            AllotRunningModel allotRunningModel = allotModelMap.get(runningModel.getHandleId());
            CaseInfo caseInfo = caseInfoLinkedList.pollFirst();
            // 每次分配累加存量案件
            allotRunningModel.setStockOverdueMoney(allotRunningModel.getStockOverdueMoney().add(caseInfo.getTotalOverdueAmount()));
            caseInfoLinkedList.remove(caseInfo);
            allotModelMap.put(runningModel.getHandleId(), allotRunningModel);
            List<CaseInfo> alloted = allotRunningModel.getCaseInfo();
            alloted.add(caseInfo);
            allotRunningModel.setCaseInfo(alloted);
        }
    }

    private List<AllotRunningModel> allotRunningModels( Map<Long,AllotRunningModel> allotModelMap){
        LinkedList<AllotRunningModel> runningModels = Lists.newLinkedList(allotModelMap.values());
        runningModels.sort(Comparator.comparing(AllotRunningModel::getStockOverdueMoney));
        return runningModels;
    }

//    /**
//     * 户数均分处理剩余案件
//     *
//     * @param allotRunningModels
//     * @param caseInfoLinkedList
//     */
//    public void dealWithSurplusForNumberAvg(LinkedList<AllotRunningModel> allotRunningModels,
//                                            LinkedList<CaseInfo> caseInfoLinkedList) {
//        caseInfoLinkedList.sort(Comparator.comparing(CaseInfo::getTotalOverdueAmount).reversed());
//        //判断是都满足应分数量，
//        List<AllotRunningModel> runningModels = allotRunningModels.stream().filter(allot -> allot.getFlag() == false).collect(Collectors.toList());
//       if (!runningModels.isEmpty()){
//           allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
//           int r1=1;
//           loop1:
//           while (caseInfoLinkedList.size()>0) {
//               for (AllotRunningModel runDistributeModel : allotRunningModels) {
//                   if (runDistributeModel.getFlag()) {
//                       continue;
//                   }
//                   if (caseInfoLinkedList.isEmpty()) {
//                       break loop1;
//                   }
//                   CaseInfo caseInfo = (r1 % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
//                   r1++;
//                   //此次已分配数量
//                   runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
//                   //此次已分配金额
//                   runDistributeModel.setAllocatedAmount(runDistributeModel.getMonthAllocateAmount().add(caseInfo.getTotalOverdueAmount()));
//                   List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
//                   alloted.add(caseInfo);
//                   runDistributeModel.setCaseInfo(alloted);
//                   if (runDistributeModel.getAllocatedCount() >= runDistributeModel.getThisCaseCount()) {
//                       runDistributeModel.setFlag(true);
//                   }
//                   //剩余经办都满足应分配案件后，跳出
//                   List<AllotRunningModel> isSatisfyInfo = allotRunningModels.stream().filter(allot -> allot.getFlag() == false).collect(Collectors.toList());
//                   if (isSatisfyInfo.isEmpty()) {
//                       break loop1;
//                   }
//                   if (caseInfoLinkedList.isEmpty()) {
//                       break loop1;
//                   }
//               }
//           }
//       }
//
//        // 2.最后剩余的案件均撒，排除系数为0的不分
//        int r2 = 1;
//        loop2:
//        while (caseInfoLinkedList.size() > 0) {
//            allotRunningModels.sort(Comparator.comparing(AllotRunningModel::getAllocatedAmount));
//            for (AllotRunningModel runDistributeModel : allotRunningModels) {
//                //分案系数为0的不分
//                if (runDistributeModel.getProportion().compareTo(new BigDecimal(0)) == 0) {
//                    continue;
//                }
//                CaseInfo caseInfo = (r2 % 2 == 0) ? caseInfoLinkedList.pollLast() : caseInfoLinkedList.pollFirst();
//                r2++;
//                //此次已分配数量
//                runDistributeModel.setAllocatedCount(runDistributeModel.getAllocatedCount() + 1);
//                //此次已分配金额
//                runDistributeModel.setAllocatedAmount(runDistributeModel.getMonthAllocateAmount().add(caseInfo.getTotalOverdueAmount()));
//                List<CaseInfo> alloted = runDistributeModel.getCaseInfo();
//                alloted.add(caseInfo);
//                runDistributeModel.setCaseInfo(alloted);
//                caseInfoLinkedList.remove(caseInfo);
//                if (caseInfoLinkedList.isEmpty()) {
//                    break loop2;
//                }
//            }
//        }
//    }

    /**
     *
     * @param distributedMode
     * @param operationUser
     */
    public void dealWithAllotResult(List<AllotRunningModel> distributedMode,
                                    UserModel operationUser) {
        //将产生分配结果的数据过滤出来
        List<AllotRunningModel> hasDistributedMode = distributedMode.stream().filter(runMode -> !runMode.getCaseInfo().isEmpty()).collect(Collectors.toList());
        this.interiorOutSourceManualAllotService.outerManualAllotDealWithAllotData(hasDistributedMode,operationUser);
    }

    /**
     * 对案件流转、月度、分案记录进行落库
     */
    @Transactional(rollbackFor = Exception.class)
    public void outerManualAllotDealWithAllotData(List<AllotRunningModel> distributedMode,
                                                  UserModel operationUser) {
        //所有经办
        List<UserModel> allUser = managementClient.getAllUserInfo(distributedMode);
        Map<Long, UserModel> userModelMap = allUser.stream().collect(Collectors.toMap(UserModel::getUserId, Function.identity(), (key1, key2) -> key2));
        List<CaseTurnRecord> caseTurnRecords = new ArrayList<>();
        List<CaseInfoRecord> insertCaseInfoRecords = new ArrayList<>();
        List<CaseInfoRecord> updatedCaseInfoRecords = new ArrayList<>();
        List<CaseInfo> caseInfos = new ArrayList<>();
        List<Long> caseInfoRecordId = new ArrayList<>();

        List<String> updateAuthIdList = new ArrayList<>();

        for (AllotRunningModel runDistributeModel : distributedMode) {
            List<CaseInfo> caseInfoList = runDistributeModel.getCaseInfo();
            UserModel handleInfo = userModelMap.get(runDistributeModel.getHandleId());
            if (Objects.isNull(handleInfo)) {
                continue;
            }
            caseInfoList.stream().forEach(caseInfo -> {
                CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
                CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
                caseInfoRecord.setCurrentCollectorId(handleInfo.getUserId());
                caseInfoRecord.setCurrentCollectorRealName(handleInfo.getRealName());
                caseInfoRecord.setCurrentCollectorCode(handleInfo.getHandCode());
                caseInfoRecord.setOperatorId(operationUser.getUserId());
                caseInfoRecord.setOperatorRealName(operationUser.getRealName());
                caseInfoRecord.setDeptId(handleInfo.getDeptId());
                caseInfoRecord.setDeptCode(handleInfo.getDeptCode());
                caseInfoRecord.setDeptName(handleInfo.getDeptName());
                caseTurnRecord = initCaseTurnRecord(caseTurnRecord, caseInfo, handleInfo, operationUser,TurnType.OUTER_DIVISION);
                //公共信息设置
                setPublicResource(caseInfo, caseTurnRecord, caseInfoRecord);
                caseInfos.add(caseInfo);
                caseInfoRecord.setCaseInfo(caseInfo);
                // plc_case_info 有当前案件号就放入更新队列，无就放新增队列
                Optional<CaseInfoRecord> optional = caseInfoRecordRepository.findOne(new BooleanBuilder().and(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseInfo.getCaseNumber())));
                if (optional.isPresent()){
                    updatedCaseInfoRecords.add(caseInfoRecord);
                    caseInfoRecordId.add(optional.get().getId());
                   if (optional.get().getCurrentCollectorId()!=null){
                     caseTurnRecords.add(shiftOutCaseTurnRecord(operationUser,optional.get(),TurnType.OUTER_DIVISION));
                   }
                    //发送案件流转消息
                    msgNoticeService.sendMessageForCaseTurn(optional.get(),true);
                }else {
                    insertCaseInfoRecords.add(caseInfoRecord);
                }
                //先转出在转入
                caseTurnRecords.add(caseTurnRecord);
                updateAuthIdList.add(caseInfo.getCaseNumber());
            });
        }
        //案件流转流水
        caseTurnRecordService.saveAllCaseTurnRecord(caseTurnRecords);
        log.info("案件流转流水入库完成,数量:{}", caseTurnRecords.size());
        //修改案件信息
        caseInfoService.saveAllCaseInfo(caseInfos);
        log.info("客户信息更新完成,数量:{}",caseInfos.size());
        //分案信息
        if (!insertCaseInfoRecords.isEmpty()){
            caseInfoRecordService.saveCaseInforRecords(insertCaseInfoRecords);
            log.info("分案信息入库完成,数量:{}",insertCaseInfoRecords.size());
        }
        if (!updatedCaseInfoRecords.isEmpty()){
            caseInfoRecordService.updatedCaseInforRecords(updatedCaseInfoRecords);
            //删除个人备注
            caseInfoRecordExtRepository.deleteByRecordIdList(caseInfoRecordId);
            log.info("分案信息更新完成", updatedCaseInfoRecords.size());
        }

        if (!updateAuthIdList.isEmpty()){
            // 删除老案件权限
            horizontalUltraViresAuth.updateCaseListAuth(updateAuthIdList);
            // 重新生成案件权限
            horizontalUltraViresAuth.createCaseListAuth(updateAuthIdList);
        }
    }

    /**
     * 电催案件转派流转记录
     *
     * @param caseTurnRecord
     * @param caseInfo
     * @param userModel
     * @param operationUser
     * @param turnType
     * @return
     */
    public CaseTurnRecord initCaseTurnRecord(CaseTurnRecord caseTurnRecord,
                                             CaseInfo caseInfo,
                                             UserModel userModel,
                                             UserModel operationUser,
                                             TurnType turnType) {
        caseTurnRecord.setCaseNumber(caseInfo.getCaseNumber());
        caseTurnRecord.setTurnType(turnType);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_TO);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorId(operationUser.getUserId());
        caseTurnRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord.setDeptId(userModel.getDeptId());
        caseTurnRecord.setDeptName(userModel.getDeptName());
        caseTurnRecord.setCurrentCollectorId(userModel.getUserId());
        caseTurnRecord.setCurrentCollectorName(userModel.getRealName());
        return caseTurnRecord;
    }

    public void setPublicResource(CaseInfo caseInfo, CaseTurnRecord caseTurnRecord, CaseInfoRecord caseInfoRecord) {
        //流转流水
        caseTurnRecord.setRuleCode(caseInfo.getRuleCode());
        caseTurnRecord.setLeaveDueDate(caseInfo.getEntrustEndDate());
        // 客户信息
        caseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED);
//        caseInfo.setRuleCode(caseInfo.getRuleCode());
//        caseInfo.setRuleCategory(caseInfo.getRuleCategory());
//        caseInfo.setRuleName(caseInfo.getRuleName());
        //分案信息
        caseInfoRecord.setRuleCategory(caseInfo.getRuleCategory());
        caseInfoRecord.setRuleCode(caseInfo.getRuleCode());
        caseInfoRecord.setCaseExpireDate(null);
    }

    /**
     *  案件转出流水
     * @param operationUser
     * @param caseInfoRecord
     * @param turnType
     * @return
     */
    public CaseTurnRecord shiftOutCaseTurnRecord(UserModel operationUser, CaseInfoRecord caseInfoRecord,TurnType turnType){
        Date now = new Date();
        CaseTurnRecord caseTurnRecord = new CaseTurnRecord();
        caseTurnRecord.setCaseNumber(caseInfoRecord.getCaseInfo().getCaseNumber());
        caseTurnRecord.setTurnType(turnType);
        caseTurnRecord.setTurnGoal(TurnGoal.SHIFT_OUT);
        caseTurnRecord.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecord.setOperatorRealName(operationUser.getRealName());
        caseTurnRecord.setOperatorId(operationUser.getUserId());
        caseTurnRecord.setLeaveDueDate(caseInfoRecord.getCaseInfo().getEntrustEndDate());
        caseTurnRecord.setDeptId(caseInfoRecord.getDeptId());
        caseTurnRecord.setDeptName(caseInfoRecord.getDeptName());
        caseTurnRecord.setCurrentCollectorId(caseInfoRecord.getCurrentCollectorId());
        caseTurnRecord.setCurrentCollectorName(caseInfoRecord.getCurrentCollectorRealName());
        caseTurnRecord.setRuleCode(caseInfoRecord.getRuleCode());
        caseTurnRecord.setCreatedAt(now);
        caseTurnRecord.setUpdatedAt(now);
        caseTurnRecord.setCaseTurnTime(now);
        return caseTurnRecord;
    }

}
