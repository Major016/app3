package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.bo.CaseInfoBo;
import cn.caijiajia.collectionengine.common.constant.ErrorResponseConstant;
import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfo;
import cn.caijiajia.collectionengine.domain.ares.PlcCaseInfoRecord;
import cn.caijiajia.collectionengine.domain.datahub.*;
import cn.caijiajia.collectionengine.enums.ModelScoreTypeEnum;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoRecordMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseResultInfoMapper;
import cn.caijiajia.collectionengine.mapper.datahub.*;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.collectionengine.util.MD5Utils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan
 * @date 2021/6/1 1:41 PM
 */
@Service
@Slf4j
public class CaseDecisionFactsService {


    @Resource
    private AdsAppCollectPushCustomerInfoDfMapper adsAppCollectPushCustomerInfoDfMapper;

    @Resource
    private AdsAppCollectPushOrderInfoDfMapper adsAppCollectPushOrderInfoDfMapper;

    @Resource
    private AdsAppCollectPushUserCmModelScoreDfMapper adsAppCollectPushUserCmModelScoreDfMapper;

    @Resource
    private AdsAppCollectPushCustomerLabelDfMapper adsAppCollectPushCustomerLabelDfMapper;

    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;

    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;

    @Resource
    private PlcCaseResultInfoMapper plcCaseResultInfoMapper;
    @Resource
    private AdsAppCollectPushBackUpUserCmModelScoreDfMapper adsAppCollectPushBackUpUserCmModelScoreDfMapper;



    /**
     * 构建输入项
     *
     * @param caseInfoBo
     */
    public void buildFacts(CaseInfoBo caseInfoBo) {
        // 订单信息
        List<AdsAppCollectPushOrderInfoDf> orderInfos = listOrderInfo(caseInfoBo);
        List<String> orderTypes = orderInfos.stream().map(AdsAppCollectPushOrderInfoDf::getOrderType).distinct().collect(Collectors.toList());
        // 客户标签信息
        Map<String, String> customerFlagMap = listCustomerFlag(caseInfoBo);
        // 客户模型信息
        Map<String, String> modelScoreMap = ModelScoreTypeEnum.BACK_UP.equals(caseInfoBo.getModelScoreType()) ? listCustomerBackUpModelScore(caseInfoBo) : listCustomerModelScore(caseInfoBo);
        // ares停催等变量
        Map<String, String> params = getCaseDecisionParamsFromAres(caseInfoBo);
        //amq收回日期、手别、委外公司信息
        Map<String, Object> amqOutCaseInfoMap = queryAmqOutCaseInfo(caseInfoBo);
        // 分案uid+batchNo md5
        String caseDecisionMd5 = MD5Utils.getMD5(caseInfoBo.getUid() + caseInfoBo.getBatchNo());
        //基于MD5取0-99随机数
        int caseDecisionRandom = Integer.parseInt(StringUtils.right(caseDecisionMd5, 4), 16) % 100;
        // 输入项赋值
        Map<String, Object> facts = caseInfoBo.getFacts();
        facts.put("productTypes", orderTypes);
        facts.putAll(customerFlagMap);
        facts.putAll(modelScoreMap);
        facts.putAll(params);
        facts.putAll(amqOutCaseInfoMap);
        facts.put("caseDecisionMd5",caseDecisionMd5);
        facts.put("caseDecisionRandom",caseDecisionRandom);
    }


    /**
     * 获取客户信息
     *
     * @param caseInfoBo
     * @return
     */
    private AdsAppCollectPushCustomerInfoDf getCustomerInfo(CaseInfoBo caseInfoBo) {
        AdsAppCollectPushCustomerInfoDfExample custInfoExample = new AdsAppCollectPushCustomerInfoDfExample();
        custInfoExample.createCriteria()
                .andBatchNoEqualTo(caseInfoBo.getBatchNo())
                .andCustomerNoEqualTo(caseInfoBo.getCustomerNo());
        List<AdsAppCollectPushCustomerInfoDf> custInfos = adsAppCollectPushCustomerInfoDfMapper.selectByExample(custInfoExample);
        if (CollectionUtils.isEmpty(custInfos)) {
            throw new CjjServerException(ErrorResponseConstant.CUST_INFO_NOT_EXIST_CODE, String.format(ErrorResponseConstant.CUST_INFO_NOT_EXIST_MSG, caseInfoBo.getCustomerNo()));
        }
        return custInfos.get(0);
    }


    /**
     * 获取用户订单信息
     *
     * @param caseInfoBo
     * @return
     */
    private List<AdsAppCollectPushOrderInfoDf> listOrderInfo(CaseInfoBo caseInfoBo) {
        AdsAppCollectPushOrderInfoDfExample orderInfoExample = new AdsAppCollectPushOrderInfoDfExample();
        orderInfoExample.createCriteria().andBatchNoEqualTo(caseInfoBo.getBatchNo()).andCustomerNoEqualTo(caseInfoBo.getCustomerNo());
        return Optional.ofNullable(adsAppCollectPushOrderInfoDfMapper.selectByExample(orderInfoExample)).orElse(Lists.newArrayList());
    }


    /**
     * 获取客户标签信息
     *
     * @param caseInfoBo
     * @return
     */
    private Map<String, String> listCustomerFlag(CaseInfoBo caseInfoBo) {
        AdsAppCollectPushCustomerLabelDfExample example = new AdsAppCollectPushCustomerLabelDfExample();
        example.createCriteria().andBatchNoEqualTo(caseInfoBo.getBatchNo()).andUidEqualTo(caseInfoBo.getUid());
        List<AdsAppCollectPushCustomerLabelDf> customerLabels = Optional
                .ofNullable(adsAppCollectPushCustomerLabelDfMapper.selectByExample(example))
                .orElse(Lists.newArrayList());
        // 客户标签信息
        return customerLabels.stream()
                .filter(customerLabel -> StringUtils.isNotBlank(customerLabel.getKey()))
                .filter(customerLabel -> StringUtils.isNotBlank(customerLabel.getValue()))
                .collect(Collectors.toMap(AdsAppCollectPushCustomerLabelDf::getKey, AdsAppCollectPushCustomerLabelDf::getValue, (oldValue, newValue) -> newValue));
    }


    /**
     * 获取客户模型分
     *
     * @param caseInfoBo
     * @return
     */
    private Map<String, String> listCustomerModelScore(CaseInfoBo caseInfoBo) {
        AdsAppCollectPushUserCmModelScoreDfExample modelScoreDfExample = new AdsAppCollectPushUserCmModelScoreDfExample();
        modelScoreDfExample.createCriteria().andBatchNoEqualTo(caseInfoBo.getBatchNo()).andUidEqualTo(caseInfoBo.getUid());
        List<AdsAppCollectPushUserCmModelScoreDf> modelScoreDfs = Optional
                .ofNullable(adsAppCollectPushUserCmModelScoreDfMapper.selectByExample(modelScoreDfExample))
                .orElse(Lists.newArrayList());
        // 客户模型分
        return modelScoreDfs.stream()
                .filter(modelScoreDf -> StringUtils.isNotBlank(modelScoreDf.getKey()))
                .filter(modelScoreDf -> StringUtils.isNotBlank(modelScoreDf.getValue()))
                .collect(Collectors.toMap(AdsAppCollectPushUserCmModelScoreDf::getKey, AdsAppCollectPushUserCmModelScoreDf::getValue, (oldValue, newValue) -> newValue));
    }

    private Map<String, String> listCustomerBackUpModelScore(CaseInfoBo caseInfoBo){
        AdsAppCollectPushBackUpUserCmModelScoreDfExample example = new AdsAppCollectPushBackUpUserCmModelScoreDfExample();
        example.createCriteria().andBatchNoEqualTo(caseInfoBo.getBatchNo()).andUidEqualTo(caseInfoBo.getUid());
        List<AdsAppCollectPushBackUpUserCmModelScoreDf> modelScoreDfs = Optional.ofNullable(adsAppCollectPushBackUpUserCmModelScoreDfMapper.selectByExample(example))
                .orElse(Lists.newArrayList());
        // 客户模型分
        return modelScoreDfs.stream()
                .filter(modelScoreDf -> StringUtils.isNotBlank(modelScoreDf.getKey()))
                .filter(modelScoreDf -> StringUtils.isNotBlank(modelScoreDf.getValue()))
                .collect(Collectors.toMap(AdsAppCollectPushBackUpUserCmModelScoreDf::getKey, AdsAppCollectPushBackUpUserCmModelScoreDf::getValue, (oldValue, newValue) -> newValue));

    }


    /**
     * 从ares贷后系统获取分案变量
     *
     * @param caseInfoBo
     * @return
     */
    private Map<String, String> getCaseDecisionParamsFromAres(CaseInfoBo caseInfoBo) {
        Map<String, String> params = Maps.newHashMap();
        PlcCaseInfo caseInfo = Optional.ofNullable(plcCaseInfoMapper.getCaseInfo(caseInfoBo.getCustomerNo())).orElse(new PlcCaseInfo());
        PlcCaseInfoRecord plcCaseInfoRecord = Optional.ofNullable(plcCaseInfoRecordMapper.getCaseExpireDate(caseInfoBo.getCustomerNo())).orElse(new PlcCaseInfoRecord());
        List<String> tagList = plcCaseInfoMapper.getTagList(caseInfoBo.getCustomerNo());
        String customerLabel = CollectionUtils.isNotEmpty(tagList) ? StringUtils.join(tagList, ",") : "";
        params.put("stpRemark", StringUtils.isNotBlank(caseInfo.getStopCollectionStatus()) ? caseInfo.getStopCollectionStatus() : "");
        params.put("stpDate", caseInfo.getStopExpireDate() != null ? DateUtils.convert2Str(caseInfo.getStopExpireDate(), DateUtils.YMDHMS2) : "");
        params.put("currRuleCode", StringUtils.isNotBlank(caseInfo.getRuleCode()) ? caseInfo.getRuleCode() : "");
        params.put("osRemark", caseInfo.getOutsourceId() != null ? "Y" : "N");
        params.put("bidingDate", plcCaseInfoRecord.getCaseExpireDate() != null ? DateUtils.convert2Str(plcCaseInfoRecord.getCaseExpireDate(), DateUtils.YMD2) : "");
        params.put("currOsHand", StringUtils.isNotBlank(plcCaseInfoRecord.getHandLevel()) ? plcCaseInfoRecord.getHandLevel() : "");
        params.put("currStrategyCode", Optional.ofNullable(plcCaseResultInfoMapper.getCurrentStrategyCode(caseInfoBo.getCustomerNo())).orElse(""));
        params.put("cusLabel", customerLabel);
        return params;
    }

    private Map<String, Object> queryAmqOutCaseInfo(CaseInfoBo caseInfoBo){
        //Map<String, Object> stringObjectMap = collectionFeignClient.queryAmqOutCaseInfo(caseInfoBo.getUid());
        Map<String, Object> params = Maps.newHashMap();
        params.put("out_hnd_cnt_amq",-9999);
        params.put("out_end_dte_amq","");
        params.put("out_unt_nam_amq","");
        return params;
    }

}
