package cn.caijiajia.collection.service;

import cn.caijiajia.collection.bo.BatchNoTableEnum;
import cn.caijiajia.collection.common.req.QueryValueListReq;
import cn.caijiajia.collection.common.bo.UserContactBO;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.req.ProductAdjustInfoReq;
import cn.caijiajia.collection.common.resp.BScore;
import cn.caijiajia.collection.common.resp.UserContactResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.*;
import cn.caijiajia.collection.datahub.mapper.*;
import cn.caijiajia.collection.delegator.RealRiskFeignDelegator;
import cn.caijiajia.collection.domain.RiskBscoreCard;
import cn.caijiajia.collection.domain.RiskBscoreCardExample;
import cn.caijiajia.collection.dto.BehaviorScoreInfoResp;
import cn.caijiajia.collection.mapper.RiskBscoreCardMapper;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.innersso.vo.User;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.riskutil.table.CommonMapperService;
import cn.caijiajia.riskutil.table.constant.ConditionType;
import cn.caijiajia.riskutil.table.constant.SqlField;
import cn.caijiajia.riskutil.util.BeanFactoryUtils;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by roderickWang on 9/11/17.
 */
@Component
@Slf4j
public class DataHubService {

    @Autowired
    private RiskCustomBehaviorScoreCardMapper riskCustomBehaviorScoreCardMapper;

    @Autowired
    private RiskProductAdjustInfoMapper riskProductAdjustInfoMapper;

    @Autowired
    private CommonMapperService commonMapperService;

    @Autowired
    private BeanFactoryUtils beanFactoryUtils;

    @Autowired
    private RiskPreLoanLabelMapper riskPreLoanLabelMapper;

    @Autowired
    private Configs configs;
    @Autowired
    private UserContactDataHistoryMid0119Mapper userContactDataHistoryMid0119Mapper;

    @Autowired
    private CommenH2mRiskInputMapper commenH2mRiskInputMapper;

    @Autowired
    private ContactListMapper contactListMapper;
    @Autowired
    private RiskBscoreCardMapper riskBscoreCardMapper;

    @Autowired
    private RiskCustomOfflineScoreMapper riskCustomOfflineScoreMapper;

    @Autowired
    private RealRiskFeignDelegator realRiskFeignDelegator;
    @Autowired
    private AdsAppCollectPushAresLabelDfMapper adsAppCollectPushAresLabelDfMapper;

    public UserContactResp getUserContactByUid(String uid) {
        UserContactDataHistoryMid0119Example example = new UserContactDataHistoryMid0119Example();
        example.createCriteria().andUidEqualTo(uid);
        List<UserContactDataHistoryMid0119> userContactDataHistoryMid0119s = userContactDataHistoryMid0119Mapper.selectByExample(example);
        List<UserContactBO> userContactBOList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(userContactDataHistoryMid0119s)) {
            for (UserContactDataHistoryMid0119 userContactDataHistoryMid0119 : userContactDataHistoryMid0119s) {
                Integer type = null;
                try {
                    type = Integer.parseInt(userContactDataHistoryMid0119.getType());
                } catch (NumberFormatException e) {
                }
                UserContactBO userContactBO = UserContactBO.builder().
                        name(userContactDataHistoryMid0119.getName())
                        .code(userContactDataHistoryMid0119.getCode())
                        .mobile(userContactDataHistoryMid0119.getMobile())
                        .uid(userContactDataHistoryMid0119.getUid())
                        .type(type)
                        .createdAt(userContactDataHistoryMid0119.getCreatedAt())
                        .updatedAt(userContactDataHistoryMid0119.getUpdatedAt())
                        .build();
                userContactBOList.add(userContactBO);

            }
        }
        return UserContactResp.builder().userContactBOList(userContactBOList).build();
    }


    public BScore getBScore(String uid) {
        BScore bScore = new BScore();

        if (configs.getBscoreQueryType().equals("1")) {
            bScore = queryBscoreFromDatahub(uid);
        } else if (configs.getBscoreQueryType().equals("2")) {
            bScore = queryBscoreFromCollection(uid);
        } else {
            bScore = queryBscoreFromCollection(uid);
            if (null == bScore || StringUtils.isEmpty(bScore.getBscGrp())) {
                bScore = queryBscoreFromDatahub(uid);
            }
        }
        bScore.setBscVar(bScore.getBscVar() == null ? "" : bScore.getBscVar());
        bScore.setBscDay(bScore.getBscDay() == null ? "" : bScore.getBscDay());
        bScore.setBscGrp(bScore.getBscGrp() == null ? "" : bScore.getBscGrp());
        bScore.setCusFlg(bScore.getCusFlg() == null ? "" : bScore.getCusFlg());
        bScore.setDay(bScore.getDay() == null ? "" : bScore.getDay());
        return bScore;
    }

    private BScore queryBscoreFromCollection(String uid) {
        BScore bScore = new BScore();
        RiskBscoreCardExample example = new RiskBscoreCardExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause("updated_at desc");
        List<RiskBscoreCard> riskBscoreCardList = riskBscoreCardMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(riskBscoreCardList)) {
            bScore.setBscGrp(String.valueOf(riskBscoreCardList.get(0).getBscGrp()));
            bScore.setCusFlg(riskBscoreCardList.get(0).getCusFlg());
            bScore.setDay(riskBscoreCardList.get(0).getDay());
            bScore.setBscDay(riskBscoreCardList.get(0).getDay());
            bScore.setBscVar(riskBscoreCardList.get(0).getBscVal());
        }

        return bScore;
    }

    private BScore queryBscoreFromDatahub(String uid) {
        BScore bScore = new BScore();
        RiskCustomBehaviorScoreCardExample example = new RiskCustomBehaviorScoreCardExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause("etl_upd_tim desc");
        List<RiskCustomBehaviorScoreCard> riskCustomBehaviorScoreCards = riskCustomBehaviorScoreCardMapper.selectByExample(example);
        if (riskCustomBehaviorScoreCards.size() > 0) {
            bScore.setBscGrp(String.valueOf(riskCustomBehaviorScoreCards.get(0).getBscGrp()));
            bScore.setCusFlg(riskCustomBehaviorScoreCards.get(0).getCusFlg());
            bScore.setDay(riskCustomBehaviorScoreCards.get(0).getDay());
            bScore.setBscDay(riskCustomBehaviorScoreCards.get(0).getDay());
            bScore.setBscVar(riskCustomBehaviorScoreCards.get(0).getBscVal());
        }
        return bScore;
    }

    public List<RiskProductAdjustInfo> getAdjustInfo(String batchNo, Integer cursor) {
        RiskProductAdjustInfoExample example = new RiskProductAdjustInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andEtlIdGreaterThan(cursor);
        PageHelper.startPage(1, configs.getPageSize());
        return riskProductAdjustInfoMapper.selectByExample(example);
    }

    public Integer getLastAdjustCursor(ProductAdjustInfoReq productAdjustInfoReq) {
        RiskProductAdjustInfoExample example = new RiskProductAdjustInfoExample();
        example.setOrderByClause("etl_id desc");
        example.createCriteria().andUidEqualTo(productAdjustInfoReq.getUid())
                .andAccountNoEqualTo(productAdjustInfoReq.getAccountNo())
                .andBatchNoEqualTo(productAdjustInfoReq.getBatchNo())
                .andProductIdEqualTo(productAdjustInfoReq.getProductId().toString())
                .andGroupIdEqualTo(productAdjustInfoReq.getGroupId().toString());
        List<RiskProductAdjustInfo> riskProductAdjustInfos = riskProductAdjustInfoMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(riskProductAdjustInfos)) {
            return riskProductAdjustInfos.get(0).getEtlId();
        }
        return 0;
    }

    public List<String> getDailyBatchNos(Date date, BatchNoTableEnum tableEnum) {
        try {
            return (List<String>) MethodUtils.invokeExactMethod(
                    beanFactoryUtils.getBean(tableEnum.getMapperClazz()),
                    "getDailyBatchNos", date, DateUtils.addDays(date, 1));
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstants.METHOD_NOT_IMPLEMENTATION_CODE,
                    ErrorResponseConstants.METHOD_NOT_IMPLEMENTATION_MSG, e);
        }
    }

    public Integer getBatchNoCount(String batchNo, BatchNoTableEnum tableEnum) {
        return commonMapperService.count(tableEnum.getMapperClazz(),
                tableEnum.getExampleClazz(),
                SqlField.builder().conditionType(ConditionType.EQUAL)
                        .key("batch_no")
                        .value(batchNo).build());
    }

    public List getBatchNoData(BatchNoTableEnum tableEnum, String batchNo, Integer etlId, Integer limit) {

        return commonMapperService.getList(tableEnum.getMapperClazz(), tableEnum.getExampleClazz(),
                SqlField.builder().conditionType(ConditionType.EQUAL)
                        .key("batch_no")
                        .value(batchNo).build(),
                SqlField.builder().conditionType(ConditionType.GREATER_THAN)
                        .key("etl_id")
                        .value(etlId).build(),
                SqlField.builder().conditionType(ConditionType.SORT)
                        .key("etl_id")
                        .value("ASC limit " + limit).build());
    }

    public String getPreLoanLabel(String uid) {
        if (configs.getPreLoanLabelFlag() == 0) {
            return "";
        }

        RiskPreLoanLabelExample example = new RiskPreLoanLabelExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause("updated_at DESC");
        List<RiskPreLoanLabel> riskPreLoanLabels = riskPreLoanLabelMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(riskPreLoanLabels)) {
            return riskPreLoanLabels.get(0).getLabel();
        }
        return null;
    }

    public Map<String, String> getLabelScore(String uid) {
        CommenH2mRiskInputExample example = new CommenH2mRiskInputExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause("etl_upd_tim desc");
        List<CommenH2mRiskInput> commenH2mRiskInputs = commenH2mRiskInputMapper.selectByExample(example);
        Map<String, String> rtn = new HashMap<>();
        if (commenH2mRiskInputs.size() > 0) {
            for (CommenH2mRiskInput input : commenH2mRiskInputs) {
                if (!rtn.containsKey(input.getKey())) {
                    rtn.put(input.getKey(), input.getValue());
                }
            }
        }
        if (!rtn.containsKey("risk_l2h") || StringUtils.isBlank(rtn.get("risk_l2h"))) {
            rtn.put("risk_l2h", "NULL");
        }
        return rtn;
    }

    public List<ContactList> getContactListByCustNo(String customerNo) {
        List<String> replaceStrRegs = configs.getReplaceStrRegs();
        List<ContactList> resultList = Lists.newArrayList();
        if (!StringUtils.isBlank(customerNo)) {
            ContactListExample contactListExample = new ContactListExample();
            contactListExample.createCriteria().andCustomerNoEqualTo(customerNo);
            List<ContactList> resultListDb = contactListMapper.selectByExample(contactListExample);

            //由于为空造成前端不显示，在此做姓名默认值
            for (ContactList contact : resultListDb) {
                if (StringUtils.isEmpty(contact.getContactName())) {
                    contact.setContactName("姓名不明");
                } else {
                    //常勇：由于乱码造成的;,/等特殊符号影响到页面异常，这里进行转换
                    if (replaceStrRegs.size() > 0) {
                        contact.setContactName(CommonUtils.replaceStr(contact.getContactName(), replaceStrRegs));
                    }
                }
                if (StringUtils.isEmpty(contact.getContactMobile())) {
                    contact.setContactMobile("");
                }
                resultList.add(contact);
            }

        }
        return resultList;
    }

    public Map<String, Object> getRiskBscoreCard(String uid) {
        Map<String, Object> map = Maps.newHashMap();
        if (null != configs.getUserBehaviorScoreInfo() && 1 == configs.getUserBehaviorScoreInfo()) {
            BehaviorScoreInfoResp userBehaviorScoreInfo = realRiskFeignDelegator.getUserBehaviorScoreInfo(uid);
            if (null != userBehaviorScoreInfo) {
                SimpleDateFormat time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String dateTime = time.format(userBehaviorScoreInfo.getDay());
                map.put("bScoreBscGrp", userBehaviorScoreInfo.getLevel());
                map.put("bScoreusFlg", "");
                map.put("bscDay", dateTime);
                return map;
            }
        }
        RiskBscoreCardExample example = new RiskBscoreCardExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause("updated_at desc");
        List<RiskBscoreCard> riskBscoreCardList = riskBscoreCardMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(riskBscoreCardList)) {
            map.put("bscGrp", String.valueOf(riskBscoreCardList.get(0).getBscGrp()));
            map.put("cusFlg", riskBscoreCardList.get(0).getCusFlg());
            map.put("bscDay", riskBscoreCardList.get(0).getDay());
            map.put("bscVal", riskBscoreCardList.get(0).getBscVal());
        } else {
            map.put("bScoreBscGrp", "");
            map.put("bScoreusFlg", "");
            map.put("bscDay", "");
            map.put("bscGrp", "");
            map.put("cusFlg", "");
            map.put("bscVal", "");
        }
        return map;
    }

    public List<RiskCustomBehaviorScoreCard> queryBscoreBatchFromDatahub(Integer etlId, String size) {

        RiskCustomBehaviorScoreCardExample example = new RiskCustomBehaviorScoreCardExample();
        example.createCriteria().andEtlIdGreaterThan(etlId);
        example.setOrderByClause("etl_id asc limit " + size);
        List<RiskCustomBehaviorScoreCard> riskCustomBehaviorScoreCards = riskCustomBehaviorScoreCardMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(riskCustomBehaviorScoreCards)) {
            return riskCustomBehaviorScoreCards;
        } else {
            return null;
        }
    }


    public Map<String, Object> getCustomOfflineScoreResult(String uid) {
        Map<String, Object> map = Maps.newHashMap();
        RiskCustomOfflineScoreExample example = new RiskCustomOfflineScoreExample();
        example.createCriteria().andUidEqualTo(uid);
        List<RiskCustomOfflineScore> lists = riskCustomOfflineScoreMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(lists)) {
            RiskCustomOfflineScore riskCustomOfflineScore = lists.get(0);
            map.put("batchNo", riskCustomOfflineScore.getBatchNo() == null ? "" : riskCustomOfflineScore.getBatchNo());
            map.put("offineGrade", riskCustomOfflineScore.getOffineGrade() == null ? "" : riskCustomOfflineScore.getOffineGrade());
            map.put("offineGradeTime", formatDate(riskCustomOfflineScore.getOffineGradeTime()));
        } else {
            map.put("batchNo", "");
            map.put("offineGrade", "");
            map.put("offineGradeTime", "");
        }
        return map;
    }

    private String formatDate(Date date) {
        if (date != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.format(date);
        }
        return "";
    }

    public Map<String, String> queryValueListByUid(QueryValueListReq req) {
        AdsAppCollectPushAresLabelDfExample example =new AdsAppCollectPushAresLabelDfExample();
        example.createCriteria().andUidEqualTo(req.getUid());
        List<AdsAppCollectPushAresLabelDf> pushAresLabelDfList = adsAppCollectPushAresLabelDfMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(pushAresLabelDfList)){
            return Maps.newHashMap();
        }
        Map<String, String> resMap =new HashMap<>();
        Map<String, String> stringMap=pushAresLabelDfList.stream().collect(Collectors.toMap(AdsAppCollectPushAresLabelDf::getKey,AdsAppCollectPushAresLabelDf::getValue,(oldKey, newKey) -> oldKey));
        req.getKeys().forEach(key->{
            if(stringMap.containsKey(key)){
                resMap.put(key,stringMap.get(key));
            }
        });
        return resMap;
    }
}
