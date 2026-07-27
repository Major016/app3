package cn.caijiajia.collectioncore.service.quality;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.*;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemDefineInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.collectioncore.repository.QualityItemDefineBoRepository;
import cn.caijiajia.collectioncore.repository.QualityOrderInfoBoRepository;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.feignclient.InnerssoUserFeignClientV2;
import cn.caijiajia.innersso.vo.User;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.caijiajia.web.vo.TreeNode;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 质检单信息服务类
 * @author: Vinson
 * @version: 1.0
 * @create: 2022-02-09 18:19
 **/
@Slf4j
@Service
public class QualityOrderInfoService {

    @Autowired
    private QualityOrderInfoBoRepository orderInfoBoRepository;
    @Autowired
    private QualityIllegalItemService qualityIllegalItemService;
    @Autowired
    private QualityItemDefineBoRepository qualityItemDefineBoRepository;
    @Autowired
    private SequenceClient sequenceClient;
    @Autowired
    private Configs configs;
    @Autowired
    private QualityIllegalClassifyService qualityIllegalClassifyService;
    @Autowired
    private QualityBpmFlowService qualityBpmFlowService;
    @Resource(name = "qualityBpmStartExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Resource
    private QualityItemDefineInfoMapper itemDefineInfoMapper;
    @Autowired
    private InnerssoUserFeignClientV2 userFeignClientV2;


    public QualityOrderInfoQueryVo responsibleList(QualityOrderReq qualityOrderReq){
        QualityOrderInfoQueryVo orderInfoQueryVo = orderInfoBoRepository.responsibleList(qualityOrderReq);
        //违规分类列表
        QualityIllegalClassifyQueryReq req =new QualityIllegalClassifyQueryReq();
        req.setBizSceneCodes(qualityOrderReq.getBizSceneCode());
        List<QualityIllegalClassifyVo> classifyVoList = qualityIllegalClassifyService.queryIllegalClassifyTree(req);
        if(CollectionUtils.isNotEmpty(classifyVoList)){
            orderInfoQueryVo.setClassifyVoList(classifyVoList);
        }else{
            orderInfoQueryVo.setClassifyVoList(new ArrayList<>());
        }
        return orderInfoQueryVo;
    }

    /**
     * 质检订单信息列表
     *
     * @param queryReq 查询 req
     * @return Page Bean< 质量订单信息查询 resp>
     */
    public PageBean<QualityOrderInfoQueryResp> qualityOrderInfoList(QualityOrderInfoQueryReq queryReq) {
        if (CollectionUtils.isEmpty(queryReq.getBizSceneCode())) {
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "业务场景不能为空");
        }
        QualityClassifyCodesResp codesResp = qualityIllegalItemService.getClassifyCodes(queryReq);
        // 若为空则使用业务场景条件的所有分类
        if (Objects.isNull(codesResp) || CollectionUtils.isEmpty(codesResp.getClassifyCodes())) {
            return new PageBean<>();
        }
        queryReq.setClassifyCodes(codesResp.getClassifyCodes());
        queryReq.setIsQuery(codesResp.getIsQuery());
        return orderInfoBoRepository.qualityOrderInfoList(queryReq);
    }

    public List<QualitySelfParamVo> queryItemBindSelfParam(String qualityItemCode){
        return orderInfoBoRepository.queryItemBindSelfParam(qualityItemCode);
    }

    /**
     * 生成质检单流水号，格式：ZJ+yyyyMMDD+当前最大ID+1，如ZJ2022012991
     */
    public String getOrderInfoNo() {
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMD);
        Long seq = 0L;
        try {
            seq = sequenceClient.getNormalSeqNum(configs.getQualityOrderNoKey());
        } catch (Exception e) {
            log.error("序列号生成失败：key = {},pre = {}", configs.getQualityOrderNoKey(), "ZJ", e);
        }
        return "ZJ" + today + seq;
    }

    public void saveQualityOrderInfo(QualityOrderInfoSaveReq saveReq){
        // 查询质检项基本信息
        QualityItemDefineInfo itemDefineInfo = qualityItemDefineBoRepository.getQualityItemDefineByCode(saveReq.getQualityItemCode());
        if(itemDefineInfo == null) {
            log.error("手工创建质检单时未找到对应的质检项信息，请检查请求数据:[{}]", JSON.toJSONString(saveReq));
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_NOT_EXIST_ERROR_CODE, "新建质检单时未找到对应的质检项记录，请检查后再试");
        }
        QualityOrderInfo orderInfo = new QualityOrderInfo();
        BeanUtils.copyProperties(saveReq, orderInfo);
        orderInfo.setTenant(saveReq.getBizSceneCode());
        orderInfo.setUnionPagePkValue(saveReq.getUnionIdentity());
        orderInfo.setQualityOrderNo(getOrderInfoNo());
        orderInfo.setBpmProcessKey(itemDefineInfo.getBpmProcessKey());
        List<QualityItemDefineInfoVo.IllegalItem> bindIllegalItems = orderInfoBoRepository.saveQualityOrderInfo(orderInfo, saveReq.getIllegalItems(),saveReq.getParamReqList());
        // 重新引用
        List<QualityItemDefineInfoVo.IllegalItem> bindIllegalItemList = new ArrayList<>(bindIllegalItems);
        // 发起BPM流程
        taskExecutor.execute(() -> qualityBpmFlowService.startQualityOrderBpmProcess(orderInfo, itemDefineInfo, bindIllegalItemList, ParameterThreadLocal.getUid()));
    }

    public QualityStaffNameResp getStaffNameList(){
        return orderInfoBoRepository.getStaffNameList();
    }


    public List<User> getLiableStaffNameList(){
       return orderInfoBoRepository.getLiableStaffNameList();
    }

    public QualityOrderInfoVo getQualityOrderInfo(QualityOrderInfoReq orderInfoReq) {
        return orderInfoBoRepository.getQualityOrderInfo(orderInfoReq);
    }

    public void getCallRecordFile(String callId,HttpServletResponse response){
        orderInfoBoRepository.getCallRecordFile(callId,response);
    }

    public QualityOrderFlowRecordResp getOrderFlowRecord(String qualityOrderNo){
       return orderInfoBoRepository.getOrderFlowRecord(qualityOrderNo);
    }

    /**
     * 创建 质检订单
     *
     * @param req 要求
     */
    public void createQualityOrder(QualityOrderCreateReq req){
        // 查询质检项基本信息
        QualityItemDefineInfo itemDefineInfo = qualityItemDefineBoRepository.getQualityItemDefineByCode(req.getQualityItemCode());
        if(itemDefineInfo == null) {
            log.error("创建质检单时未找到对应的质检项信息，质检计划调用方请检查请求数据:[{}]", JSON.toJSONString(req));
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_NOT_EXIST_ERROR_CODE, "创建质检单时未找到对应的质检项记录，请检查请求数据");
        }
        Map<String, QualityProcessKeyVo> bpmProcessKeyConfig = configs.getQualityBpmProcessKeyConfig();
        if (bpmProcessKeyConfig == null || bpmProcessKeyConfig.get(itemDefineInfo.getBpmProcessKey()) == null) {
            throw new CjjClientException(ErrorResponseConstant.QUALITY_PROCESS_NOT_CONFIG_ERROR_CODE, ErrorResponseConstant.QUALITY_PROCESS_NOT_CONFIG_ERROR_MSG);
        }
        Map<String, String> paramData = parseParamDataStr(req.getSelfParamData());
        // 获取质检项绑定信息
        List<QualityBindSelfParamVo> bindSelfParamVos = qualityItemDefineBoRepository.getItemBindSelfParamList(itemDefineInfo.getQualityItemCode());
        // 匹配需DB的参数列表
        List<QualitySelfParamReq> paramSaveDataList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(bindSelfParamVos) && paramData!=null) {
            bindSelfParamVos.stream().forEach(selfParam -> {
                String paramCode = selfParam.getSelfParamCode();
                List<String> paramCodes =new ArrayList<>();
                if (paramData.containsKey(paramCode)) {
                    String selfParamCode = paramData.get(paramCode);
                    paramCodes.add(selfParamCode);
                    paramSaveDataList.add(new QualitySelfParamReq(paramCode, paramCodes));
                }
            });
        }
        // 获取责任人名称
        TreeNode treeNode = userFeignClientV2.showUserByUsername(req.getLiableStaffId());
        // 生成订单号
        String orderNo = getOrderInfoNo();
        // 组装质检单实体
        QualityOrderInfo orderInfo = QualityOrderInfo.builder()
                .qualityItemCode(itemDefineInfo.getQualityItemCode())
                .bpmProcessKey(itemDefineInfo.getBpmProcessKey())
                .actionSerial(req.getActionSerial())
                .bizSceneCode(itemDefineInfo.getTenant())
                .tenant(itemDefineInfo.getTenant())
                .planBizSerial(req.getBizSerial())
                .qualityOrderNo(orderNo)
                .liableStaffId(treeNode.getId())
                .liableStaffName(treeNode.getLabel())
                .remark(req.getRemark())
                .taskId(req.getTaskId())
                .unionPageCode(itemDefineInfo.getUnionPageCode())
                .unionPagePkValue(req.getUnionPagePkValue())
                .build();
        if (StringUtils.isNotBlank(req.getCreatedBy())) {
            TreeNode user = null;
            try {
                user = userFeignClientV2.showUserByUsername(req.getCreatedBy());
            } catch (Exception e) {
                log.warn("查询用户姓名异常", e);
            }
            if (Objects.nonNull(user) && StringUtils.isNotBlank(user.getLabel())) {
                ParameterThreadLocal.setName(user.getLabel());
                ParameterThreadLocal.setUid(user.getId());
            }
        }
        if(CollectionUtils.isEmpty(req.getIllegalItems())){
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_NOT_EXIST_ERROR_CODE, "违规项不能为空");
        }
        //校验违规项是否匹配
        List<String> illegalList = req.getIllegalItems().stream().distinct().collect(Collectors.toList());
        Long illegalItemSize = qualityIllegalItemService.checkIllegalItem(itemDefineInfo.getTenant(), illegalList);
        if(illegalList.size() != illegalItemSize.intValue()){
            log.error("违规项有与质检项code对应的业务场景不一致&&有未启用的[{}]", JSON.toJSONString(req.getIllegalItems()));
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_NOT_EXIST_ERROR_CODE, "违规项有与质检项code对应的业务场景不一致&&有未启用的");
        }
        List<QualityItemDefineInfoVo.IllegalItem> illegalItems = orderInfoBoRepository.saveQualityOrderInfo(orderInfo,illegalList, paramSaveDataList);
        // 重新引用
        List<QualityItemDefineInfoVo.IllegalItem> bindIllegalItemList = new ArrayList<>(illegalItems);
        // 发起BPM流程
        taskExecutor.execute(() -> qualityBpmFlowService.startQualityOrderBpmProcess(orderInfo, itemDefineInfo, bindIllegalItemList,ParameterThreadLocal.getUid()));
    }

    private Map<String, String> parseParamDataStr(String paramDataStr) {
        if (StringUtils.isBlank(paramDataStr)) {
            return null;
        }
        try {
            return JSON.parseObject(paramDataStr, Map.class);
        }catch (Exception e) {
            log.error("创建质检单时自定义参数不合法，质检计划调用方请检查请求数据：", e);
        }
        return null;
    }

    public void retryInitQualityOrderStartBpm(int days, int nums) {
        Date baseDate = DateUtil.dateAdd(new Date(), -days);
        List<QualityOrderInfo> orderInfos = orderInfoBoRepository.getInitOrdersByOrderStatus(baseDate, nums);
        if (CollectionUtils.isEmpty(orderInfos)) {
            log.info("没有初始状态的质检单需重试发起质检BPM流程");
            return;
        }
        int processNums = 0;
        // 归纳质检项
        for (QualityOrderInfo orderInfo : orderInfos) {
            String itemCode = orderInfo.getQualityItemCode();
            // 获取质检项
            QualityItemDefineInfo itemDefineInfo = qualityItemDefineBoRepository.getQualityItemDefineByCode(itemCode);
            if(itemDefineInfo == null) {
                log.error("重试发起质检BPM流程时未找到有效的质检项信息:[{}]", itemCode);
                continue;
            }
            // 获取绑定违规项
            List<QualityIllegalItemVo> illegalItemVos = orderInfoBoRepository.getBindIllegalItemsByOrderNo(orderInfo.getQualityOrderNo());
            if(CollectionUtils.isEmpty(illegalItemVos)) {
                log.error("重试发起质检BPM流程时未找到质检单[{}]的质检项[{}]绑定的违规项记录", orderInfo.getQualityOrderNo(), itemCode);
                continue;
            }
            try {
                List<QualityItemDefineInfoVo.IllegalItem> illegalItemList = illegalItemVos.stream().map(illegalItem ->
                        new QualityItemDefineInfoVo.IllegalItem(illegalItem.getIllegalItemCode(), illegalItem.getIllegalItemName(), illegalItem.getIllegalLevel()))
                        .collect(Collectors.toList());
                // 发起BPM流程
                qualityBpmFlowService.startQualityOrderBpmProcess(orderInfo, itemDefineInfo, illegalItemList, null);
                processNums ++;
            } catch (Exception e) {
                log.warn("质检单[{}]的质检项[{}],重试发起质检BPM流程异常", orderInfo.getQualityOrderNo(), itemCode, e);
            }
        }
        log.info("重试发起初始状态的质检单的BPM流程任务end,5分钟前[{}]天内，总数量[{}]，处理成功数量[{}]", days, orderInfos.size(), processNums);
    }

    public UnionNameResp getUnionName(String qualityItemCode){
        //查询质检项关联的系统页面
        Condition<QualityItemDefineInfo> condition =new Condition<>(QualityItemDefineInfo.class);
        condition.and().andEqual(QualityItemDefineInfo::getQualityItemCode,qualityItemCode);
        QualityItemDefineInfo defineInfo = itemDefineInfoMapper.findOne(condition);
        if(Objects.isNull(defineInfo)){
            return null;
        }
        //关联主键详情
        Map<String, QualityUnionPageVo> qualityUnionPageConfig = configs.getQualityUnionPageConfig();
        if(!qualityUnionPageConfig.isEmpty()){
            for (Map.Entry<String, QualityUnionPageVo> stringQualityUnionPageVoEntry : qualityUnionPageConfig.entrySet()) {
                if(defineInfo.getUnionPageCode().equals(stringQualityUnionPageVoEntry.getKey())){
                    UnionNameResp unionNameResp =new UnionNameResp();
                    QualityUnionPageVo pageVo = stringQualityUnionPageVoEntry.getValue();
                    BeanUtils.copyProperties(pageVo,unionNameResp);
                    unionNameResp.setUnionPageCode(stringQualityUnionPageVoEntry.getKey());
                    return unionNameResp;
                }
            }
        }
        return null;
    }

    public void qualityUpdateStatus(){
         orderInfoBoRepository.qualityUpdateStatus();
    }

    public String getQualityDetailUrl(String qualityOrderNo){
        return orderInfoBoRepository.getQualityDetailUrl(qualityOrderNo);
    }

    public String getBpmTodoUrl(String processInstIds){
        return orderInfoBoRepository.getBpmTodoUrl(processInstIds);
    }

    public String getProcessInstIdUrl(String processInstId){
        return orderInfoBoRepository.getProcessInstIdUrl(processInstId);
    }

    public PageBean<QualityItemCodeInfoVo> getFinalResultPage(QualityFinalPageReq req){
        return orderInfoBoRepository.getFinalResultPage(req);
    }

    public List<QualityIllegalItemVo> getIllegalItemDefineList(String classifyCode){
        return orderInfoBoRepository.getIllegalItemDefineList(classifyCode);
    }

    public List<QualityIllegalClassifyVo> getIllegalClassifyTree(QualityOrderReq orderReq){
        QualityIllegalClassifyQueryReq req =new QualityIllegalClassifyQueryReq();
        req.setBizSceneCodes(orderReq.getBizSceneCode());
        List<QualityIllegalClassifyVo> classifyVoList = qualityIllegalClassifyService.queryIllegalClassifyTree(req);
        if(CollectionUtils.isEmpty(classifyVoList)){
            return new ArrayList<>();
        }
        return classifyVoList;
    }
}
