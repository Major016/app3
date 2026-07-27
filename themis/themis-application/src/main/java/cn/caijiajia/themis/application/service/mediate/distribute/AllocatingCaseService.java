package cn.caijiajia.themis.application.service.mediate.distribute;

import cn.caijiajia.collectionbase.algorithm.AlgorithmHandle;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.algorithm.model.DistributeContext;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import cn.caijiajia.collectionbase.algorithm.model.UserInfoModel;
import cn.caijiajia.collectionbase.enums.AlgorithmType;
import cn.caijiajia.themis.application.converter.mediate.MediateCaseInfoConverter;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.bo.allot.AllotCaseInfoBo;
import cn.caijiajia.themis.dto.req.mediate.MedDistributeReq;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedCaseInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Vinson
 * @version 1.0
 * @description: 分配执行服务类
 * @date 2024/8/8 18:00
 */

@Slf4j
@Service
public class AllocatingCaseService {

    @Resource
    private MedCaseInfoDAO medCaseInfoDAO;
    @Resource
    private SysUserService sysUserService;

    @Resource
    private AlgorithmHandle algorithmHandle;
    @Resource
    private AllocatedCaseService allocatedCaseService;

    @Resource
    private MediateCaseInfoConverter mediateCaseInfoConverter;


    /**
     * 手动分案
     * @param req 手动分案请求
     * @param userModel 当前用户
     * @param ruleCode 默认规则码
     * @return int 数量
     */
    public int manualDistribute(MedDistributeReq req, SysUserBO userModel, RuleCodeModel ruleCode){
        // 获取待分配经办信息
        List<UserInfoModel> userList = sysUserService.getAllUserModel(req.getUserIds());
        if(CollectionUtils.isEmpty(userList)){
            log.info("手动分案：没有有效(在职及分案开关)的经办信息!");
            return 0;
        }
        //判断催收资源的分案系数是否都为0
        List<UserInfoModel> collectionUsers = userList.stream().filter(user -> user.getProportion() != null && user.getProportion().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
        if (collectionUsers == null || collectionUsers.isEmpty()) {
            log.info("手动分案:共{}个催收资源分案系数均为无效(为0或空)!", userList.size());
            return 0;
        }
        // 获取渠道
        String channel = Constants.CHANNEL_HUANBEI;
        // 获取待分配客户信息
        List<AllotCaseInfoBo> allotCaseInfoList = medCaseInfoDAO.selectAllocatingForManual(req.getMedSerials(), channel);
        if(allotCaseInfoList == null || allotCaseInfoList.isEmpty()){
            log.info("手动分案:没有客户信息!");
            return 0;
        }
        // 获取待分配经办信息和分案上下文
        Integer caseListSize = allotCaseInfoList.size();
        log.info("手动分案：分案开始,待处理[{}]条数据", caseListSize);

        // 分配算法类型-填充方式
        AlgorithmType distributionMode = AlgorithmType.valueOf(req.getDistributionMde());
        switch (distributionMode) {
            // 户数均分随机蛇形分配
            case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                processNumAvgSnake(ruleCode, allotCaseInfoList, collectionUsers, userModel);
                break;
            case NUMBER_AVERAGE_SLICE_NO_STOCK:
                processNumAvgSliceNoStock(ruleCode, allotCaseInfoList, collectionUsers, userModel);
                break;
            default:
                // 处理未知的distributionMode
                log.warn("Unknown distribution mode: {}", distributionMode);
                break;
        }

        // 执行后批次参数处理
        log.info("手动分案：默认规则码{}分案结束,此次处理数量[{}]", ruleCode.getRuleCode(), caseListSize);

        return caseListSize;
    }

    /**
     * 规则码分案
     * @param ruleCode 规则码
     * @param batchNo 批次号
     * @param channel 渠道
     * @return int 数量
     */
    public Integer ruleCaseDistribute(RuleCodeModel ruleCode, String batchNo, String channel){
        List<UserInfoModel> userList = sysUserService.getAllUserModel(ruleCode);

        if(CollectionUtils.isEmpty(userList)){
            log.info("该规则码下{}:没有配置有效(在职及分案开关)的经办信息!", ruleCode.getRuleCode());
            return 0;
        }
        //判断催收资源的分案系数是否都为0
        List<UserInfoModel> collectionUsers = userList.stream().filter(user -> user.getProportion() != null && user.getProportion().compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
        if (collectionUsers == null || collectionUsers.isEmpty()) {
            log.info("该规则码下{}:共{}个催收资源分案系数均为无效(为0或空)!", ruleCode.getRuleCode(), userList.size());
            return 0;
        }
        // 获取待分配客户信息
        List<AllotCaseInfoBo> plcCaseInfoList = medCaseInfoDAO.selectAllocatingByRuleCode(batchNo, channel, ruleCode.getRuleCode());
        if(plcCaseInfoList == null || plcCaseInfoList.isEmpty()){
            log.info("该规则码下{}:没有客户信息!", ruleCode.getRuleCode());
            return 0;
        }
        // 获取待分配经办信息和分案上下文
        Integer caseListSize = plcCaseInfoList.size();
        // 分配算法类型-填充方式
        AlgorithmType distributionMode = AlgorithmType.valueOf(ruleCode.getAlgorithmType());
        log.info("规则码:{}-{}分案开始,待处理[{}]条数据", ruleCode.getRuleCode(), distributionMode, caseListSize);
        switch (distributionMode) {
            // 户数均分随机蛇形分配
            case NUM_AVG_NOSTOCK_RANDOM_SNAKE:
                processNumAvgSnake(ruleCode, plcCaseInfoList, collectionUsers, null);
                break;
            case NUMBER_AVERAGE_SLICE_NO_STOCK:
                processNumAvgSliceNoStock(ruleCode, plcCaseInfoList, collectionUsers, null);
                break;
            default:
                // 处理未知的distributionMode
                log.warn("Unknown distribution mode: {}", distributionMode);
                break;
        }

        // 执行后批次参数处理
        log.info("规则码:{}分案结束,此次处理数量[{}]", ruleCode.getRuleCode(), caseListSize);

        return caseListSize;
    }

    /**
     * 执行户数均分蛇形算法分配
     * @param ruleCode 规则码
     * @param dbCaseInfoList 待分配客户信息
     * @param plcUserList 待分配经办信息
     * @param userModel 当前用户
     */
    public void processNumAvgSnake(RuleCodeModel ruleCode, List<AllotCaseInfoBo> dbCaseInfoList, List<UserInfoModel> plcUserList, SysUserBO userModel) {
        if (CollectionUtils.isEmpty(dbCaseInfoList) || CollectionUtils.isEmpty(plcUserList)) {
            return;
        }
        // 获取待分配经办信息和分案上下文
        DistributeContext distributeContext = new DistributeContext();
        Pair<List<UserInfoModel>, List<CaseInfoModel>> userAndCaseList = buildAllotModelContext(plcUserList, dbCaseInfoList);
        distributeContext.setAlgorithmType(AlgorithmType.NUM_AVG_NOSTOCK_RANDOM_SNAKE);
        distributeContext.setRuleCode(ruleCode.getRuleCode());
        distributeContext.setCaseInfoList(userAndCaseList.getRight());
        distributeContext.setAmountType(ruleCode.getAmountType());
        // 获取具体算法实现类并执行分案
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userAndCaseList.getLeft());

        // 转换案件业务对象为案件信息
        List<MedCaseInfo> caseInfoList = mediateCaseInfoConverter.allotCase2MedCaseInfoList(dbCaseInfoList);

        // 保存分案结果数据
        allocatedCaseService.saveAllotCaseResult(ruleCode, distributeContext.getUserList(), caseInfoList, userModel);
    }

    /**
     * 执行户数均分切片不考虑存量算法分配
     * @param ruleCode 规则码
     * @param dbCaseInfoList 待分配客户信息
     * @param allotUserList 待分配经办信息
     * @param userModel 当前用户
     */
    public void processNumAvgSliceNoStock(RuleCodeModel ruleCode, List<AllotCaseInfoBo> dbCaseInfoList, List<UserInfoModel> allotUserList, SysUserBO userModel) {
        // 校验待分配客户信息
        if (CollectionUtils.isEmpty(dbCaseInfoList) || CollectionUtils.isEmpty(allotUserList)) {
            return;
        }
        // 获取待分配经办信息和分案上下文
        DistributeContext distributeContext = new DistributeContext();
        Pair<List<UserInfoModel>, List<CaseInfoModel>> userAndCaseList = buildAllotModelContext(allotUserList, dbCaseInfoList);
        distributeContext.setAlgorithmType(AlgorithmType.NUMBER_AVERAGE_SLICE_NO_STOCK);
        distributeContext.setRuleCode(ruleCode.getRuleCode());
        distributeContext.setCaseInfoList(userAndCaseList.getRight());
        distributeContext.setAmountType(ruleCode.getAmountType());
        // 获取具体算法实现类并执行分案
        algorithmHandle.getStrategyImpl(distributeContext).allot(distributeContext, userAndCaseList.getLeft());

        // 转换案件业务对象为案件信息
        List<MedCaseInfo> dbcaseBoList = mediateCaseInfoConverter.allotCase2MedCaseInfoList(dbCaseInfoList);

        // 保存分案结果数据
        allocatedCaseService.saveAllotCaseResult(ruleCode, distributeContext.getUserList(), dbcaseBoList, userModel);
    }

    /**
     * 构建分配算法模型的上下文
     * @param userList 待分配经办信息
     * @param caseInfoList 待分配客户信息
     * @return Pair<List<UserInfoModel>, DistributeContext> 分案上下文
     */
    private Pair<List<UserInfoModel>, List<CaseInfoModel>> buildAllotModelContext(List<UserInfoModel> userList, List<AllotCaseInfoBo> caseInfoList) {
        List<UserInfoModel> allotRunningModels = getUserInfoModels(userList);
        // 案件根据逾期总金额倒序
        List<CaseInfoModel> caseInfoModelList = toCaseInfoModelList(caseInfoList);
        // 返回
        return Pair.of(allotRunningModels, caseInfoModelList);
    }

    /**
     * 转换案件模型
     * @param caseInfoList 待分配客户信息
     * @return 待分配客户信息
     */
    public List<CaseInfoModel> toCaseInfoModelList(List<AllotCaseInfoBo> caseInfoList){
        List<CaseInfoModel> caseInfoModelList = Lists.newArrayList();
        caseInfoList.forEach(caseInfo -> {
            CaseInfoModel caseInfoModel = new CaseInfoModel();
            caseInfoModel.setCaseNumber(caseInfo.getMedSerial());
            caseInfoModel.setUid(caseInfo.getChannelCustNo());
            caseInfoModel.setRuleCode(caseInfo.getRuleCode());
            caseInfoModel.setAllocatedStatus(caseInfo.getAllotStatus());
            caseInfoModel.setCustomerName(caseInfo.getRespondentName());
            caseInfoModel.setTenantCode(caseInfo.getChannel());
            caseInfoModel.setTotalLimit(caseInfo.getMedMoney());
            caseInfoModel.setTotalOverdueAmount(caseInfo.getMedMoney());
            caseInfoModel.setTotalUnpaidAmount(caseInfo.getMedMoney());
            caseInfoModel.setTotalOverduePrincipal(caseInfo.getMedMoney());
            caseInfoModel.setTotalUnpaidPrincipal(caseInfo.getMedMoney());
            // 逾期天数为null时，默认为0
            caseInfoModel.setOverdueDays(caseInfo.getOverdueDays() == null ? 0 : caseInfo.getOverdueDays());
            caseInfoModelList.add(caseInfoModel);
        });
        return caseInfoModelList;
    }

    /**
     * 获取转换后的待分配经办信息
     * @param userList 用户列表
     * @return 待分配经办信息
     */
    private List<UserInfoModel> getUserInfoModels(List<UserInfoModel> userList) {
        List<UserInfoModel> allotRunningModels = Lists.newArrayList();
        for (UserInfoModel user : userList) {
            UserInfoModel allotRunningModel = new UserInfoModel();
            allotRunningModel.setProportion(user.getProportion());
            allotRunningModel.setUserId(user.getUserId());
            allotRunningModel.setHandCode(user.getHandCode());
            allotRunningModel.setRealName(user.getRealName());
            allotRunningModel.setDeptId(user.getDeptId());
            allotRunningModels.add(allotRunningModel);
        }
        return allotRunningModels;
    }
}
