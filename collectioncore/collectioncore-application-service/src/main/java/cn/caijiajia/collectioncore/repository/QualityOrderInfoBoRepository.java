package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.vo.QualityOrderInfoItem;
import cn.caijiajia.collectioncore.common.req.QualityFinalPageReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoReq;
import cn.caijiajia.collectioncore.common.req.QualityOrderReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamReq;
import cn.caijiajia.collectioncore.common.req.QueryRecordsUrlReq;
import cn.caijiajia.collectioncore.common.resp.QualityOrderFlowRecordResp;
import cn.caijiajia.collectioncore.common.resp.QualityOrderInfoQueryResp;
import cn.caijiajia.collectioncore.common.resp.QualityStaffNameResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.LiableStaffNameVo;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyDto;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalItemVo;
import cn.caijiajia.collectioncore.common.vo.QualityItemCodeInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityItemDefineInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityItemDefineVo;
import cn.caijiajia.collectioncore.common.vo.QualityOrderFlowRecordVo;
import cn.caijiajia.collectioncore.common.vo.QualityOrderInfoQueryVo;
import cn.caijiajia.collectioncore.common.vo.QualityOrderInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityOrderSelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualitySelfParamVo;
import cn.caijiajia.collectioncore.common.vo.QualityStaffNameVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.TenantInfoConfig;
import cn.caijiajia.collectioncore.domain.enums.QualityBpmStatusEnum;
import cn.caijiajia.collectioncore.domain.enums.QualityOrderStatus;
import cn.caijiajia.collectioncore.domain.enums.QualitySelfParamType;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityIllegalItemDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemBindSelfParamMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityItemDefineInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderFlowRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderIllegalItemRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualityOrderSelfParamRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.QualitySelfParamDefineMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderFlowRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderIllegalItemRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderSelfParamRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.service.feign.AresFeignClient;
import cn.caijiajia.collectioncore.util.StringConvertUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.innersso.feignclient.InnerssoVoFeignClient;
import cn.caijiajia.innersso.vo.User;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author wdy
 * @description: 质检单定义仓储
 * @date 2022-02-17
 */
@Slf4j
@Repository
public class QualityOrderInfoBoRepository {

    @Resource
    private QualityOrderInfoMapper orderInfoMapper;
    @Resource
    private QualityIllegalItemDefineMapper qualityIllegalItemDefineMapper;
    @Resource
    private QualityItemDefineInfoMapper itemDefineInfoMapper;
    @Resource
    private QualityItemBindSelfParamMapper selfParamMapper;
    @Resource
    private QualitySelfParamDefineMapper selfParamDefineMapper;
    @Resource
    private QualityOrderSelfParamRecordMapper recordMapper;
    @Resource
    private QualityOrderFlowRecordMapper flowRecordMapper;
    @Autowired
    private InnerssoVoFeignClient innerssoVoFeignClient;
    @Autowired
    private AresFeignClient aresFeignClient;
    @Autowired
    private OssService ossService;
    @Autowired
    private WorkPhoneCallRecordBoRepository callRecordBoRepository;
    @Autowired
    private QualityOrderIllegalItemRecordMapper itemRecordMapper;
    @Autowired
    private OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    @Autowired
    private QualityIllegalClassifyBoRepository qualityIllegalClassifyBoRepository;

    @Value("${ares.collection.record.file.bucketName}")
    private String aresBucketName;

    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Autowired
    private Configs configs;


    /**
     * 根据业务场景查询下拉内容
     *
     * @param qualityOrderReq
     * @return
     */
    public QualityOrderInfoQueryVo responsibleList(QualityOrderReq qualityOrderReq) {
        //查询当前登录人有权限的业务场景下的责任人
        QualityOrderInfoQueryVo orderInfoQueryVo = new QualityOrderInfoQueryVo();
        if (CollectionUtils.isNotEmpty(qualityOrderReq.getBizSceneCode())) {
            //返回业务场景下的质检项
            Condition<QualityItemDefineInfo> condition = new Condition<>(QualityItemDefineInfo.class);
            condition.and().andIn(QualityItemDefineInfo::getTenant, qualityOrderReq.getBizSceneCode())
                    .andEqual(QualityItemDefineInfo::getEnabledStatus, 1);
            List<QualityItemDefineInfo> defineInfos = itemDefineInfoMapper.findAllByCondition(condition);
            if (CollectionUtils.isNotEmpty(defineInfos)) {
                List<QualityItemDefineVo> itemDefineVoList = defineInfos.stream().map(info -> {
                    QualityItemDefineVo itemDefineVo = new QualityItemDefineVo();
                    itemDefineVo.setQualityItemCode(info.getQualityItemCode());
                    itemDefineVo.setQualityItemName(info.getQualityItemName());
                    itemDefineVo.setUnionPageCode(info.getUnionPageCode());
                    return itemDefineVo;
                }).collect(Collectors.toList());
                orderInfoQueryVo.setItemDefines(itemDefineVoList);
            } else {
                orderInfoQueryVo.setItemDefines(new ArrayList<>());
            }
        }
        return orderInfoQueryVo;
    }

    /**
     * 质检单综合查询
     *
     * @param queryReq
     * @return
     */
    public PageBean<QualityOrderInfoQueryResp> qualityOrderInfoList(QualityOrderInfoQueryReq queryReq) {
        PageHelper.startPage(queryReq.getPageNum(), queryReq.getPageSize());
        if (CollectionUtils.isNotEmpty(queryReq.getBpmStaffNames())) {
            if (queryReq.getBpmStaffNames().size() == 1) {
                queryReq.setNewBpmStaffNames(queryReq.getBpmStaffNames().get(0));
            } else {
                StringBuilder valBud = new StringBuilder();
                queryReq.getBpmStaffNames().forEach(val -> {
                    valBud.append(val).append("|");
                });
                valBud.deleteCharAt(valBud.lastIndexOf("|"));
                queryReq.setNewBpmStaffNames(valBud.toString());
            }
        }
        Page<QualityOrderInfoQueryResp> orderInfoList = (Page<QualityOrderInfoQueryResp>) orderInfoMapper.selectByConditions(queryReq);
        if (CollectionUtils.isEmpty(orderInfoList)) {
            return new PageBean<>();
        }
        //处理完成的展示为/
        orderInfoList.getResult().stream().forEach(info -> {
            if (QualityOrderStatus.FINISHED.name().equals(info.getQualityOrderStatus())) {
                info.setBpmStaffNames("/");
            }
        });
        //业务场景编码名称
//        List<String> sceneList = orderInfoList.getResult().stream().map(QualityOrderInfoQueryResp::getBizSceneCode).collect(Collectors.toList());
//        Set<String> resourceCodeSet = new HashSet<>();
//        resourceCodeSet.addAll(sceneList);
//        Map<String, ResourceDto> resourceDtoMap = getBizSceneName(resourceCodeSet);
        Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
        //false为不掩码角色可以看到当前处理人和创建人明文信息 否则为****展示
        if (Boolean.FALSE.equals(queryReq.getIsMask())) {
            PageBean<QualityOrderInfoQueryResp> resultPage = new PageBean<>();
            //转换并返回
            orderInfoList.getResult().stream().forEach(info -> {
                String namePath = info.getBizSceneCode();
                if (tenantInfoConfigMap.get(info.getBizSceneCode()) != null) {
                    namePath = tenantInfoConfigMap.get(info.getBizSceneCode()).getTenantName();
                }
                info.setBizSceneNamePath(namePath);
            });
            resultPage.setList(orderInfoList);
            resultPage.setTotal(orderInfoList.getTotal());
            return resultPage;
        } else {
            //进行掩码处理及转换
            orderInfoList.getResult().stream().forEach(info -> {
                String namePath = info.getBizSceneCode();
                if (tenantInfoConfigMap.get(info.getBizSceneCode()) != null) {
                    namePath = tenantInfoConfigMap.get(info.getBizSceneCode()).getTenantName();
                }
                info.setBizSceneNamePath(namePath);
                info.setCreatedBy(replaceString(info.getCreatedBy()));
                info.setUpdatedBy(replaceString(info.getUpdatedBy()));
                info.setBpmStaffNames(replaceString(info.getBpmStaffNames()));
            });
            PageBean<QualityOrderInfoQueryResp> resultPage = new PageBean<>();
            resultPage.setList(orderInfoList);
            resultPage.setTotal(orderInfoList.getTotal());
            return resultPage;
        }
    }

    /**
     * 掩码处理
     *
     * @param str
     * @return
     */
    public String replaceString(String str) {
        if (StringUtils.isEmpty(str)) {
            return "";
        }
        StringBuilder newStr = new StringBuilder();
        String repeat = StringUtils.repeat("*", str.length());
        newStr.append(repeat);
        return newStr.toString();
    }

    /**
     * 根据质检项编码查询自定义参数洗信息
     *
     * @param qualityItemCode
     * @return
     */
    public List<QualitySelfParamVo> queryItemBindSelfParam(String qualityItemCode) {
        //查询自定义参数信息
        List<QualitySelfParamDefine> paramDefineList = selfParamMapper.getQualityItemCode(qualityItemCode);
        if (CollectionUtils.isEmpty(paramDefineList)) {
            return new ArrayList<>();
        }
        List<QualitySelfParamVo> selfParamNames = new ArrayList<>();
        for (QualitySelfParamDefine paramDefine : paramDefineList) {
            QualitySelfParamVo qualitySelfParamVo = new QualitySelfParamVo();
            qualitySelfParamVo.setSelfParamType(paramDefine.getSelfParamType());
            qualitySelfParamVo.setSelfParamCode(paramDefine.getSelfParamCode());
            qualitySelfParamVo.setSelfParamName(paramDefine.getSelfParamName());
            if ("ENUMERATION".equals(paramDefine.getSelfParamType()) && StringUtils.isNotBlank(paramDefine.getSelfParamValues())) {
                List<QualitySelfParamVo.SelfParamValues> selfParamValues = JSON.parseArray(paramDefine.getSelfParamValues(), QualitySelfParamVo.SelfParamValues.class);
                List<QualitySelfParamVo.SelfParamValues> filterSelfParamValues = selfParamValues.stream().filter(item -> "true".equals(item.getEnabled())).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(filterSelfParamValues)) {
                    qualitySelfParamVo.setParamValuesList(filterSelfParamValues);
                }
            }
            selfParamNames.add(qualitySelfParamVo);
        }
        return selfParamNames;
    }

    /**
     * 质检单保存
     *
     * @param orderInfo，paramReqList
     * @return
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public List<QualityItemDefineInfoVo.IllegalItem> saveQualityOrderInfo(QualityOrderInfo orderInfo, List<String> illegalItems, List<QualitySelfParamReq> paramReqList) {
        //质检项有关联系统页面
        orderInfo.setCreatedBy(ParameterThreadLocal.getName());
        orderInfo.setUpdatedBy(ParameterThreadLocal.getName());
        orderInfo.setQualityOrderStatus(QualityOrderStatus.INIT.name());
        //初始违规项
        List<QualityItemDefineInfoVo.IllegalItem> itemList = getItemBindIllegalList(illegalItems);
        List<QualityOrderIllegalItemRecord> itemRecordList = illegalItems.stream().map(illegalItemCode -> {
            QualityOrderIllegalItemRecord illegalItemRecord = new QualityOrderIllegalItemRecord();
            illegalItemRecord.setIllegalItemCode(illegalItemCode);
            illegalItemRecord.setQualityOrderNo(orderInfo.getQualityOrderNo());
            illegalItemRecord.setCreatedBy(ParameterThreadLocal.getName());
            illegalItemRecord.setUpdatedBy(ParameterThreadLocal.getName());
            illegalItemRecord.setQualityItemFlag(QualityOrderStatus.INIT.name());
            return illegalItemRecord;
        }).collect(Collectors.toList());
        try {
            int insertRows = orderInfoMapper.save(orderInfo);
            log.info("插入质检单绑定的违规项 itemRecordList:{}", JSON.toJSONString(itemRecordList));
            itemRecordMapper.saveAll(itemRecordList);
            //插入成功并且有自定义参数
            if (insertRows > 0 && CollectionUtils.isNotEmpty(paramReqList)) {
                //插入质检单绑定自定义参数记录
                List<QualityOrderSelfParamRecord> paramRecords = paramReqList.stream().map(param -> {
                    QualityOrderSelfParamRecord selfParamRecord = new QualityOrderSelfParamRecord();
                    selfParamRecord.setCreatedBy(ParameterThreadLocal.getName());
                    selfParamRecord.setUpdatedBy(ParameterThreadLocal.getName());
                    selfParamRecord.setQualityOrderNo(orderInfo.getQualityOrderNo());
                    selfParamRecord.setSelfParamCode(param.getSelfParamCode());
                    selfParamRecord.setSelfParamInputValue(StringUtils.join(param.getSelfParamInputValue(), ","));
                    return selfParamRecord;
                }).collect(Collectors.toList());
                recordMapper.saveAll(paramRecords);
            }
        } catch (Exception e) {
            log.error("质检单添加异常 e:{}", e);
            throw new CjjClientException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "质检单添加异常");
        }
        return itemList;
    }


    /**
     * 当前处理人
     *
     * @param
     * @return
     */
    public QualityStaffNameResp getStaffNameList() {
        QualityStaffNameResp resp = new QualityStaffNameResp();
        //责任人
        List<QualityOrderInfo> orderInfoList = orderInfoMapper.findAll();
        if (CollectionUtils.isEmpty(orderInfoList)) {
            return resp;
        }
        List<LiableStaffNameVo> liableStaffNames = orderInfoList.stream().map(order -> {
            LiableStaffNameVo liableStaffNameVo = new LiableStaffNameVo();
            liableStaffNameVo.setLiableStaffName(order.getLiableStaffName());
            return liableStaffNameVo;
        }).distinct().collect(Collectors.toList());
        resp.setLiableStaffNames(liableStaffNames);

        List<String> qualityOrderNoList = orderInfoList.stream().map(QualityOrderInfo::getQualityOrderNo).collect(Collectors.toList());
        Condition<QualityOrderFlowRecord> condition = new Condition<>(QualityOrderFlowRecord.class);
        condition.and().andIn(QualityOrderFlowRecord::getQualityOrderNo, qualityOrderNoList);

        List<QualityOrderFlowRecord> orderFlowRecordList = flowRecordMapper.findAllByCondition(condition);
        if (CollectionUtils.isNotEmpty(orderFlowRecordList)) {
            List<QualityStaffNameVo> staffNameVoList = new ArrayList<>();
            for (QualityOrderFlowRecord record : orderFlowRecordList) {
                if (StringUtils.isEmpty(record.getBpmStaffNames())) {
                    continue;
                }
                String[] staffNames = record.getBpmStaffNames().split(",");
                for (String name : staffNames) {
                    QualityStaffNameVo qualityStaffNameVo = new QualityStaffNameVo();
                    qualityStaffNameVo.setStaffName(name);
                    staffNameVoList.add(qualityStaffNameVo);
                }
            }
            List<QualityStaffNameVo> resList = staffNameVoList.stream().filter(info -> !"/".equals(info.getStaffName())).distinct().collect(Collectors.toList());
            resp.setQualityStaffNameVos(resList);
        }
        return resp;
    }


    /**
     * 查询o系统所有用户
     *
     * @param
     * @return
     */
    public List<User> getLiableStaffNameList() {
        try {
            log.info("调用innsersso查询所有用户开始");
            List<User> userList = innerssoVoFeignClient.listEmployee();
            if (CollectionUtils.isEmpty(userList)) {
                return null;
            }
            return userList;
        } catch (Exception e) {
            log.error("调用innsersso查询所有用户接口异常e:{}", e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "调用innsersso查询所有用户接口接口异常");
        }
    }

    /**
     * 质检单详情
     *
     * @param orderInfoReq
     * @return
     */
    public QualityOrderInfoVo getQualityOrderInfo(QualityOrderInfoReq orderInfoReq) {
        QualityOrderInfoVo orderInfoVo = new QualityOrderInfoVo();
        Condition<QualityOrderInfo> condition = new Condition<>(QualityOrderInfo.class);
        condition.and().andEqual(QualityOrderInfo::getQualityOrderNo, orderInfoReq.getQualityOrderNo());
        List<QualityOrderInfo> orderInfoList = orderInfoMapper.findAllByCondition(condition);

        if (CollectionUtils.isEmpty(orderInfoList)) {
            return null;
        }
        QualityOrderInfo orderInfo = orderInfoList.get(0);
        BeanUtils.copyProperties(orderInfo, orderInfoVo);
        orderInfoVo.setRemark(StringConvertUtil.encryptRemark(orderInfo.getRemark()));
        //不需要掩码
        if (Boolean.FALSE.equals(orderInfoReq.getIsMask())) {
            orderInfoVo.setCreatedBy(orderInfo.getCreatedBy());
        } else {
            orderInfoVo.setCreatedBy(replaceString(orderInfo.getCreatedBy()));
        }
        orderInfoVo.setIsIllegalResult(orderInfo.getBpmIllegalResult());
        //质检项名称
        Condition<QualityItemDefineInfo> infoCondition = new Condition<>(QualityItemDefineInfo.class);
        infoCondition.and().andEqual(QualityItemDefineInfo::getQualityItemCode, orderInfo.getQualityItemCode());
        QualityItemDefineInfo defineInfo = itemDefineInfoMapper.findOne(infoCondition);
        if (Objects.nonNull(defineInfo)) {
            orderInfoVo.setQualityItemName(defineInfo.getQualityItemName());
            //业务场景编码名称
            Set<String> resourceCodeSet = new HashSet<>();
            resourceCodeSet.add(orderInfo.getTenant());
//            Map<String, ResourceDto> resourceDtoMap = getBizSceneName(resourceCodeSet);
            Map<String, TenantInfoConfig> tenantInfoConfigMap = configs.getTenantInfoConfigMap();
            String namePath = orderInfo.getTenant();
            if (tenantInfoConfigMap.get(orderInfo.getTenant()) != null) {
                namePath = tenantInfoConfigMap.get(orderInfo.getTenant()).getTenantName();
            }
            orderInfoVo.setBizSceneNamePath(namePath);
        }

        //初始化违规项信息
        PageBean<QualityItemCodeInfoVo> resultPage = resultPage(orderInfoReq.getPageNum(), orderInfoReq.getPageSize(), orderInfoReq.getQualityOrderNo(), QualityOrderStatus.INIT.name());
        orderInfoVo.setResultPage(resultPage);
        //审核信息
        Condition<QualityOrderFlowRecord> recordCondition = new Condition<>(QualityOrderFlowRecord.class);
        recordCondition.and().andEqual(QualityOrderFlowRecord::getQualityOrderNo, orderInfo.getQualityOrderNo());
        QualityOrderFlowRecord flowRecord = flowRecordMapper.findOne(recordCondition);
        if (Objects.nonNull(flowRecord)) {
            QualityOrderFlowRecordVo orderFlowRecordVo = new QualityOrderFlowRecordVo();
            BeanUtils.copyProperties(flowRecord, orderFlowRecordVo);
            orderInfoVo.setOrderFlowRecordVo(orderFlowRecordVo);
            if (QualityOrderStatus.PROCESSING.name().equals(orderInfo.getQualityOrderStatus())) {
                if (StringUtils.isNotEmpty(flowRecord.getBpmApproveStatus()) && QualityBpmStatusEnum.APPROVING.name().equals(flowRecord.getBpmApproveStatus())) {
                    if (Boolean.FALSE.equals(orderInfoReq.getIsMask())) {
                        orderFlowRecordVo.setBpmStaffNames(flowRecord.getBpmStaffNames());
                    } else {
                        orderFlowRecordVo.setBpmStaffNames(replaceString(flowRecord.getBpmStaffNames()));
                    }
                    orderFlowRecordVo.setQualityOrderStatus(orderInfo.getQualityOrderStatus());
                }
            } else {
                orderFlowRecordVo.setBpmStaffNames("/");
                orderFlowRecordVo.setQualityOrderStatus(orderInfo.getQualityOrderStatus());
            }

        }
        //自定义信息
        List<QualityOrderSelfParamVo> selfParamList = orderInfoMapper.getSelfParamList(orderInfo.getQualityOrderNo());
        if (CollectionUtils.isNotEmpty(selfParamList)) {
            //获取枚举name
            for (QualityOrderSelfParamVo qualityOrderSelfParamVo : selfParamList) {
                if (!QualitySelfParamType.ENUMERATION.name().equals(qualityOrderSelfParamVo.getSelfParamType())) {
                    continue;
                }
                List<String> enumNames = getEnumName(qualityOrderSelfParamVo);
                qualityOrderSelfParamVo.setEnumName(StringUtils.join(enumNames, ","));
            }
            orderInfoVo.setSelfParamList(selfParamList);
        } else {
            orderInfoVo.setSelfParamList(new ArrayList<>());
        }
        return orderInfoVo;
    }



    public PageBean<QualityItemCodeInfoVo> resultPage(Integer pageNum, Integer pageSize, String qualityOrderNo, String qualityItemFlag) {
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;
        PageHelper.startPage(pageNum, pageSize);
        Page<QualityItemCodeInfoVo> codeInfoVoList = (Page<QualityItemCodeInfoVo>) orderInfoMapper.selectByQualityItemCode(qualityOrderNo, qualityItemFlag);
        PageBean<QualityItemCodeInfoVo> resultPage = new PageBean<>();
        if (CollectionUtils.isEmpty(codeInfoVoList.getResult())) {
            resultPage.setList(new ArrayList<>());
        } else {
            Map<String, String> classifyNamePath = getClassifyNamePath();
            codeInfoVoList.stream().filter(info -> StringUtils.isNotBlank(info.getClassifyCode())).forEach(info -> {
                if (!classifyNamePath.isEmpty() && StringUtils.isNotBlank(classifyNamePath.get(info.getClassifyCode()))) {
                    info.setClassifyName(classifyNamePath.get(info.getClassifyCode()));
                }
            });
            resultPage.setList(codeInfoVoList.getResult());
        }
        resultPage.setTotal(codeInfoVoList.getTotal());
        return resultPage;
    }

    public void getCallRecordFile(String callId, HttpServletResponse response) {
        //ares获取录音地址
        try {
            QueryRecordsUrlReq req = new QueryRecordsUrlReq();
            List<String> callIds = new ArrayList<>();
            callIds.add(callId);
            req.setCallIds(callIds);
            log.info("调用ares调用录音地址接口入参req:{}", JSON.toJSONString(req));
            JSONObject jsonObject = aresFeignClient.queryRecordsUrl(req);
            log.info("调用ares调用录音地址接口出参resp:{}", jsonObject);
            //ares查到数据
            if (jsonObject != null) {
                if (jsonObject.getString("code").equals("200")) {
                    JSONArray jsonArray = jsonObject.getJSONArray("data");
                    if (jsonArray != null) {
                        JSONObject data = jsonArray.getJSONObject(0);
                        String recordFileUrl = data.getString("recordFileUrl");
                        //ares下载录音
                        callRecordResponse(aresBucketName, recordFileUrl, response);
                    }
                }
            }
            //collectioncore查询地址
            WorkPhoneCallRecord callRecord = callRecordBoRepository.getWorkPhoneCallRecordByCallId(callId);
            if (Objects.nonNull(callRecord) && StringUtils.isNotEmpty(callRecord.getRecordFileUrl())) {
                //collectioncore下载录音
                callRecordResponse(bucketName, callRecord.getRecordFileUrl(), response);
            }
        } catch (Exception e) {
            log.error("调用ares调用录音地址接口异常e:{}", e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "调用ares调用录音地址接口异常");
        }
    }

    /**
     * 流方式下载录音
     *
     * @param bucketName，recordFileUrl
     * @return
     */
    public void callRecordResponse(String bucketName, String recordFileUrl, HttpServletResponse response) {
        log.info("流方式下载录音文件地址 :{}", recordFileUrl);
        InputStream inputStream = ossService.downloadFile(bucketName, recordFileUrl);
        try {
            OutputStream out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("audio/wav; charset=utf-8");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 根据订单号查询审核流水
     *
     * @param qualityOrderNo
     * @return
     */
    public QualityOrderFlowRecordResp getOrderFlowRecord(String qualityOrderNo) {
        Condition<QualityOrderFlowRecord> condition = new Condition<>(QualityOrderFlowRecord.class);
        condition.and().andEqual(QualityOrderFlowRecord::getQualityOrderNo, qualityOrderNo);
        QualityOrderFlowRecord flowRecord = flowRecordMapper.findOne(condition);
        if (Objects.isNull(flowRecord)) {
            return null;
        }
        QualityOrderFlowRecordResp recordResp = new QualityOrderFlowRecordResp();
        BeanUtils.copyProperties(flowRecord, recordResp);
        return recordResp;
    }
    /**
     * 根据订单号查询绑定的自定义参数
     *
     * @param orderNo
     * @return
     */
    public List<QualityOrderSelfParamVo> getBindSelfParamByOrderNo(String orderNo) {
        return orderInfoMapper.getSelfParamList(orderNo);
    }

    /**
     * 补偿更新状态
     */
    public void qualityUpdateStatus() {
        //查询还在处理中的工单信息
        List<QualityOrderInfoItem> qualityOrderInfoItems = orderInfoMapper.selectByOrderStatus(QualityOrderStatus.PROCESSING.name());
        if (CollectionUtils.isEmpty(qualityOrderInfoItems)) {
            log.info("没有需要修改的信息");
            return;
        }
        log.info("qualityOrderInfoItems:{}",JSON.toJSONString(qualityOrderInfoItems));
        //按照质检BPM类型分组(如投诉类质检：bpm_qc_tcomplaint 行为类质检：bpm_qc_behavior 语音类质检：bpm_qc_voice)
        Map<String, List<QualityOrderInfoItem>> qualityOrderInfoMap = qualityOrderInfoItems.stream()
                .filter(item -> StringUtils.isNotBlank(item.getBpmProcessKey())).collect(Collectors.groupingBy(QualityOrderInfoItem::getBpmProcessKey, Collectors.toList()));
        log.info("qualityOrderInfoMap:{}", JSON.toJSONString(qualityOrderInfoMap));
        //遍历qualityOrderInfoMap
        for (Map.Entry<String, List<QualityOrderInfoItem>> entry : qualityOrderInfoMap.entrySet()) {
            log.info("key:{},value:{}", entry.getKey(), JSON.toJSONString(entry.getValue()));
            //查询bpm状态
            HashMap<String, String> param = new HashMap<>();
            param.put("processKey", entry.getKey());
            //将qualityOrderInfoItems1按照每个集合50个元素进行切分
            List<List<QualityOrderInfoItem>> partitions = Lists.partition(entry.getValue(), 50);
            for (List<QualityOrderInfoItem> qualityOrderInfoItems50 : partitions) {
                param.put("processInstIds", qualityOrderInfoItems50.stream().map(QualityOrderInfoItem::getProcessInstId).collect(Collectors.joining(",")));
                String res = null;
                try {
                    log.info("查询bpm状态，conmand:shuhegroup.process.qc.approveinfo; param:{}", JSON.toJSONString(param));
                    res = oaplusAwsbpmFeignClient.getString("shuhegroup.process.qc.approveinfo", param);
                    log.info("查询bpm状态返回结果:{}", res);
                } catch (Exception e) {
                    log.warn("shuhegroup.process.qc.approveinfo exception;param,{}", JSON.toJSONString(param), e);
                }
                if (StringUtils.isBlank(res)) {
                    continue;
                }
                //遍历orders
                JSONObject.parseArray(res, JSONObject.class).forEach(order -> {
                    boolean isEnd = "1".equals(order.getString("ISEND"));
                    String qualityOrderNo = order.getString("ZJDLSH");
                    String userIds = order.getString("userIds");
                    this.updateOrderStatus(qualityOrderNo, isEnd);
                    this.updateHandlers(qualityOrderNo, isEnd, StringUtils.isNotBlank(userIds) ? Arrays.asList(userIds.split(" ")) : Collections.emptyList());
                    this.updateIllegalItem(order.getString("WGX_KX_CODE"), qualityOrderNo);
                });
            }
        }
    }
    /**
     * 更新订单状态
     * 根据质检单号和处理状态来更新订单的信息
     *
     * @param qualityOrderNo 质检单号，用于标识和查询对应的订单信息
     * @param bpmIsDone      表示流程是否已完成，用于决定订单的状态更新为完成还是处理中
     */
    public void updateOrderStatus(String qualityOrderNo, boolean bpmIsDone) {
        // 更新质检单状态
        QualityOrderInfo qualityOrderInfo = new QualityOrderInfo();
        qualityOrderInfo.setQualityOrderNo(qualityOrderNo);
        // 根据bpmIsDone的值决定质量订单状态是完成还是处理中
        qualityOrderInfo.setQualityOrderStatus(bpmIsDone ? QualityOrderStatus.FINISHED.name() : QualityOrderStatus.PROCESSING.name());
        // 创建条件对象，用于指定更新操作的条件
        Condition<QualityOrderInfo> qualityOrderInfoCondition = new Condition<>(QualityOrderInfo.class);
        qualityOrderInfoCondition.and().andEqual(QualityOrderInfo::getQualityOrderNo, qualityOrderNo);
        // 执行更新操作
        orderInfoMapper.update(qualityOrderInfo, qualityOrderInfoCondition);
    }

    /**
     * 更新处理者信息
     * 根据质量订单号更新BPM流程记录中的处理者ID和名称
     * 如果BPM流程已完成，则将处理者信息设置为默认值并更新流程状态
     * 否则，根据提供的用户ID获取用户名称，并更新流程记录中的处理者信息
     *
     * @param qualityOrderNo 质量订单号，用于查找对应的流程记录
     * @param bpmIsDone      BPM流程是否已完成的标志
     * @param userIds        参与BPM流程的用户ID列表
     */
    public void updateHandlers(String qualityOrderNo, boolean bpmIsDone, List<String> userIds) {
        //更新BPM流程信息
        Condition<QualityOrderFlowRecord> condition = new Condition<>(QualityOrderFlowRecord.class);
        condition.and().andEqual(QualityOrderFlowRecord::getQualityOrderNo, qualityOrderNo);
        QualityOrderFlowRecord flowRecord = flowRecordMapper.findOne(condition);
        if (Objects.isNull(flowRecord)) {
            return;
        }
        if (bpmIsDone) {
            flowRecord.setBpmStaffIds("/");
            flowRecord.setBpmStaffNames("/");
            flowRecord.setBpmApproveStatus("APPROVED");
            flowRecordMapper.updateByPrimaryKey(flowRecord);
            return;
        }
        if (CollectionUtils.isNotEmpty(userIds)) {
            List<String> bpmStaffNames = new ArrayList<>();
            userIds.forEach(userId -> {
                try {
                    User user = innerssoVoFeignClient.showUser(userId);
                    bpmStaffNames.add(user.getCommonName());
                } catch (Exception e) {
                    log.warn("查询用户姓名异常e:{}", e.getMessage());
                }
            });
            if (CollectionUtils.isNotEmpty(bpmStaffNames)) {
                flowRecord.setBpmStaffIds(org.apache.commons.lang.StringUtils.join(userIds, ","));
                flowRecord.setBpmStaffNames(org.apache.commons.lang.StringUtils.join(bpmStaffNames, ","));
                flowRecord.setUpdatedAt(new Date());
                log.info("更新质检单流水信息flowRecord:{}", JSON.toJSONString(flowRecord));
                flowRecordMapper.updateByPrimaryKey(flowRecord);
            }
        }
    }

    /**
     * 根据订单号查询违规项
     *
     * @param orderNo
     * @return
     */
    public List<QualityIllegalItemVo> getBindIllegalItemsByOrderNo(String orderNo) {
        return itemRecordMapper.selectByQualityOrderNo(orderNo);
    }

    /**
     * 获取待重试的质检单列表
     *
     * @param baseDate
     * @param nums
     * @return
     */
    public List<QualityOrderInfo> getInitOrdersByOrderStatus(Date baseDate, int nums) {
        return orderInfoMapper.selectLimitByOrderStatus(QualityOrderStatus.INIT.name(), baseDate, nums);
    }

    public String getQualityDetailUrl(String qualityOrderNo) {
        Condition<QualityOrderFlowRecord> condition = new Condition<>(QualityOrderFlowRecord.class);
        condition.and().andEqual(QualityOrderFlowRecord::getQualityOrderNo, qualityOrderNo);
        QualityOrderFlowRecord flowRecord = flowRecordMapper.findOne(condition);
        if (Objects.isNull(flowRecord)) {
            return null;
        }
        return flowRecord.getBpmInstanceNo();
    }

    public List<String> getEnumName(QualityOrderSelfParamVo selfParamVo) {
        Condition<QualitySelfParamDefine> condition = new Condition<>(QualitySelfParamDefine.class);
        condition.and().andEqual(QualitySelfParamDefine::getSelfParamCode, selfParamVo.getSelfParamCode());
        QualitySelfParamDefine paramDefine = selfParamDefineMapper.findOne(condition);
        if (Objects.isNull(paramDefine)) {
            return null;
        }
        List<QualitySelfParamVo.SelfParamValues> selfParamValues = JSON.parseArray(paramDefine.getSelfParamValues(), QualitySelfParamVo.SelfParamValues.class);
        if (CollectionUtils.isEmpty(selfParamValues)) {
            return null;
        }
        if (StringUtils.isEmpty(selfParamVo.getSelfParamValues())) {
            return null;
        }
        List<String> codeList = Arrays.asList(selfParamVo.getSelfParamValues().split(","));
        List<String> enumNameList = new ArrayList<>();
        codeList.stream().forEach(code -> {
            selfParamValues.stream().forEach(param -> {
                if (code.equals(param.getEnumCode())) {
                    enumNameList.add(param.getEnumName());
                }
            });
        });
        return enumNameList;
    }

    public String getBpmTodoUrl(String processInstIds) {
        try {
            HashMap<String, String> param = new HashMap<>();
            param.put("processInstIds", processInstIds);
            param.put("uid", ParameterThreadLocal.getUid());
            String bpmUrl = oaplusAwsbpmFeignClient.getString("shuhegroup.task.todo.url", param);
            JSONArray jsonArray = JSON.parseArray(bpmUrl);
            if (!CollectionUtils.isEmpty(jsonArray) && Objects.nonNull(jsonArray.getJSONObject(0)) && StringUtils.isNotEmpty(jsonArray.getJSONObject(0).getString("url"))) {
                return jsonArray.getJSONObject(0).getString("url");
            }
            return null;
        } catch (Exception e) {
            log.error("查询bpm跳转地址异常e:{}", e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "查询bpm跳转地址异常");
        }
    }

    public String getProcessInstIdUrl(String processInstId) {
        try {
            HashMap<String, String> param = new HashMap<>();
            param.put("processInstId", processInstId);
            param.put("uid", ParameterThreadLocal.getUid());
            String processInstIdUrl = oaplusAwsbpmFeignClient.getString("shuhegroup.processInstId.url", param);
            JSONObject bpmObject = JSONObject.parseObject(processInstIdUrl);
            if (Objects.isNull(bpmObject) && StringUtils.isEmpty(bpmObject.getString("url"))) {
                return null;
            }
            return bpmObject.getString("url");
        } catch (Exception e) {
            log.error("查看进入bpm跳转地址异常e:{}", e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "查看进入bpm跳转地址异常");
        }
    }

    public PageBean<QualityItemCodeInfoVo> getFinalResultPage(QualityFinalPageReq req) {
        Condition<QualityOrderInfo> condition = new Condition<>(QualityOrderInfo.class);
        condition.and().andEqual(QualityOrderInfo::getQualityOrderNo, req.getQualityOrderNo());
        List<QualityOrderInfo> orderInfoList = orderInfoMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(orderInfoList)) {
            PageBean<QualityItemCodeInfoVo> pageBean = new PageBean<>();
            pageBean.setList(new ArrayList<>());
            return pageBean;
        }
        //最终违规项 处理完成 违规时才有
        if ("是".equals(orderInfoList.get(0).getBpmIllegalResult()) && QualityOrderStatus.FINISHED.name().equals(orderInfoList.get(0).getQualityOrderStatus())) {
            PageBean<QualityItemCodeInfoVo> finalResultPage = resultPage(req.getPageNum(), req.getPageSize(), req.getQualityOrderNo(), "FINAL");
            return finalResultPage;
        }
        PageBean<QualityItemCodeInfoVo> pageBean = new PageBean<>();
        pageBean.setList(new ArrayList<>());
        return pageBean;
    }
    /**
     * 更新违规项信息
     * 当违规项code为空时，直接返回，不进行任何操作
     * 首先，根据质检单号和违规项标志查询现有的违规项记录，如果存在，则删除这些记录
     * 然后，将新的违规项code拆分成多个代码，并为每个代码创建一个新的违规项记录
     * 最后，尝试保存所有新的违规项记录如果保存失败，则记录错误日志并抛出异常
     *
     * @param illegalItemCode 违规项代码，多个代码之间用逗号分隔
     * @param qualityOrderNo 质检单号
     */
    public void updateIllegalItem(String illegalItemCode, String qualityOrderNo) {
        log.info("违规项code:{},质检单号:{}", illegalItemCode, qualityOrderNo);
        if (StringUtils.isBlank(illegalItemCode)) {
            return;
        }
        Condition<QualityOrderIllegalItemRecord> condition = new Condition<>(QualityOrderIllegalItemRecord.class);
        condition.and().andEqual(QualityOrderIllegalItemRecord::getQualityOrderNo, qualityOrderNo)
                .andEqual(QualityOrderIllegalItemRecord::getQualityItemFlag, "FINAL");
        List<QualityOrderIllegalItemRecord> itemRecords = itemRecordMapper.findAllByCondition(condition);
        //不为空的话删除
        if (!org.springframework.util.CollectionUtils.isEmpty(itemRecords)) {
            List<Long> ids = itemRecords.stream().map(QualityOrderIllegalItemRecord::getId).collect(Collectors.toList());
            log.info("删除违规项信息列表ids:{}", ids);
            itemRecordMapper.deleteByPrimaryKeys(ids);
        }
        String[] codes = illegalItemCode.split(",");
        List<QualityOrderIllegalItemRecord> itemRecordList = new ArrayList<>();
        for (String s : codes) {
            QualityOrderIllegalItemRecord itemRecord = new QualityOrderIllegalItemRecord();
            itemRecord.setCreatedBy(ParameterThreadLocal.getName());
            itemRecord.setUpdatedBy(ParameterThreadLocal.getName());
            itemRecord.setQualityOrderNo(qualityOrderNo);
            itemRecord.setIllegalItemCode(s);
            itemRecord.setQualityItemFlag("FINAL");
            itemRecordList.add(itemRecord);
        }
        try {
            log.info("job绑定的违规项 itemRecordList:{}", JSON.toJSONString(itemRecordList));
            itemRecordMapper.saveAll(itemRecordList);
        } catch (Exception e) {
            log.error("质检单绑定的违规项添加失败 e:{}", e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.QUALITY_ITEM_DEFINE_INFO_ERROR, "质检单绑定的违规项添加失败");
        }
    }

    public List<QualityIllegalItemVo> getIllegalItemDefineList(String classifyCode) {
        // 获取所有分类
        List<QualityIllegalClassifyVo> classifyAllList = qualityIllegalClassifyBoRepository.getClassifyDefineList();
        if (CollectionUtils.isEmpty(classifyAllList)) {
            return new ArrayList<>();
        }
        List<String> classifyCodes = new ArrayList<>();
        classifyCodes.add(classifyCode);
        Set<String> classifyCodeSets = new HashSet<>();
        classifyCodes.stream().forEach(parentCode -> classifyCodeSets.addAll(qualityIllegalClassifyBoRepository.findChildrenClassifyCode(parentCode, classifyAllList)));
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(classifyCodeSets)) {
            return null;
        }
        List<String> classifyCodeList = classifyCodeSets.stream().collect(Collectors.toList());
        //查询业务场景下的违规项
        Condition<QualityIllegalItemDefine> defineCondition = new Condition<>(QualityIllegalItemDefine.class);
        defineCondition.and().andIn(QualityIllegalItemDefine::getClassifyCode, classifyCodeList).
                andEqual(QualityIllegalItemDefine::getDelFlag, 0);
        List<QualityIllegalItemDefine> itemDefineList = qualityIllegalItemDefineMapper.findAllByCondition(defineCondition);
        if (CollectionUtils.isNotEmpty(itemDefineList)) {
            List<QualityIllegalItemVo> itemCodeVoList = itemDefineList.stream().map(item -> {
                QualityIllegalItemVo itemCodeVo = new QualityIllegalItemVo();
                itemCodeVo.setIllegalItemCode(item.getIllegalItemCode());
                itemCodeVo.setIllegalItemName(item.getIllegalItemName());
                return itemCodeVo;
            }).collect(Collectors.toList());
            return itemCodeVoList;
        } else {
            return new ArrayList<>();
        }
    }

    public Map<String, String> getClassifyNamePath() {
        // 获取违规分类名称
        Map<String, String> classifyMap = new HashMap<>();
        List<QualityIllegalClassifyDto> classifyDefineList = qualityIllegalClassifyBoRepository.getAllClassifyDtoTree();
        classifyDefineList.stream().forEach(classifyDef -> {
            classifyMap.put(classifyDef.getClassifyCode(), classifyDef.getClassifyNamePath());
        });
        return classifyMap;
    }


    public List<QualityItemDefineInfoVo.IllegalItem> getItemBindIllegalList(List<String> itemReqList) {
        Condition<QualityIllegalItemDefine> condition = new Condition<>(QualityIllegalItemDefine.class);
        condition.and().andIn(QualityIllegalItemDefine::getIllegalItemCode, itemReqList);
        List<QualityIllegalItemDefine> illegalItemDefineList = qualityIllegalItemDefineMapper.findAllByConditionHints(condition, new Hints().addSort("id", Direction.ASC));
        if (CollectionUtils.isEmpty(illegalItemDefineList)) {
            return new ArrayList<>();
        }
        return illegalItemDefineList.stream().map(illegalItem ->
                new QualityItemDefineInfoVo.IllegalItem(illegalItem.getIllegalItemCode(), illegalItem.getIllegalItemName(), illegalItem.getIllegalLevel())).collect(Collectors.toList());
    }
}
