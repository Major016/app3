package cn.fintecher.fplms.service.service;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.listhub.common.req.BatchGetContentListByConditionReq;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcAlarmLog;
import cn.fintecher.fplms.entity.domain.PlcRedAlert;
import cn.fintecher.fplms.entity.domain.QPlcRedAlert;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.entity.managentment.QConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.FQZCodeConfig;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.PlcRedModel;
import cn.fintecher.fplms.service.model.request.AddRedAlertRequest;
import cn.fintecher.fplms.service.model.request.DelRedAlertRequest;
import cn.fintecher.fplms.service.model.request.ModelRedAlertRequest;
import cn.fintecher.fplms.service.model.response.RedAlertResponse;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PlcAlarmLogRepository;
import cn.fintecher.fplms.service.repository.PlcRedAlertRepository;
import cn.fintecher.fplms.service.utils.CheckVerifyUtils;
import cn.fintecher.fplms.service.utils.ObjectUtils;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @Author tzl
 * @Date 2021/6/23 14:24
 * @Desc
 */
@Slf4j
@Service
public class PlcRedAlertService {

    @Autowired
    private PlcRedAlertRepository plcRedAlertRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ConstantConfigRepository constantConfigRepository;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private Configs configs;

    @Autowired
    private ListhubApiFeignClient listhubApiFeignClient;

    @Autowired
    private PlcAlarmLogRepository plcAlarmLogRepository;
    /**
     * 新增红警名单
     */
    public void saveRedAlert(AddRedAlertRequest request, UserModel userModel) {

          BooleanBuilder builder=new BooleanBuilder();
          QPlcRedAlert qPlcRedAlert=QPlcRedAlert.plcRedAlert;
          builder.and(qPlcRedAlert.contValue.eq(request.getContValue()));
          builder.and(qPlcRedAlert.unitName.eq(request.getUnitName()));
          builder.and(qPlcRedAlert.deleteStatus.eq("0"));
        Optional<PlcRedAlert> one = plcRedAlertRepository.findOne(builder);
        if (one.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "号码已存在");
        }

        //管理员增加
        PlcRedAlert plcRedAlert = new PlcRedAlert();
        if (!ObjectUtils.checkObjAllFieldsIsNull(request)) {
            if (CheckVerifyUtils.isChinaPhoneLegal(request.getContValue())){
                //电话号码
                plcRedAlert.setContValue(request.getContValue());
            }else {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "号码格式错误");
            }
            //单位名称
            plcRedAlert.setUnitName(request.getUnitName());
            //敏感类型
            plcRedAlert.setAgilityType(request.getAgilityType());
            //数据来源
            plcRedAlert.setFromSource(request.getFromSource());
            plcRedAlert.setDeleteStatus("0");
            //创建人id
            plcRedAlert.setCperatorId(userModel.getUserId());
            //创建人姓名
            plcRedAlert.setCreatedRealName(userModel.getUserName());
            //创建时间
            plcRedAlert.setCreatedAt(new Date());
            //修改人id
            plcRedAlert.setUpdatedId(userModel.getUserId());
            //修改人姓名
            plcRedAlert.setUpdatedRealName(userModel.getUserName());
            //修改时间
            plcRedAlert.setUpdatedAt(new Date());
            plcRedAlertRepository.save(plcRedAlert);
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "参数不能空");
        }
    }
    /**
     * 删除红警
     */
    public void delredAlert(DelRedAlertRequest request,UserModel userModel){
        String[] split = request.getIds().split(",");
        List<Long> list= new ArrayList<>();
        if(ObjectUtil.isNotEmpty(split)){
            Arrays.asList(split).forEach(e->list.add(Long.parseLong(e)));
            List<PlcRedAlert> plcRedAlerts= plcRedAlertRepository.findAllById(list);
            if(ObjectUtil.isNotEmpty(plcRedAlerts)){
                plcRedAlerts.forEach(plcRedAlert->{
                    plcRedAlert.setUpdatedId(userModel.getUserId());
                    plcRedAlert.setUpdatedAt(new Date());
                    plcRedAlert.setUpdatedRealName(userModel.getUserName());
                    plcRedAlert.setDeleteStatus("1");
                });
                plcRedAlertRepository.saveAll(plcRedAlerts);
            }
        }
    }

    @Async
    public void  addolad(List<PlcRedModel> plcRedModels ,UserModel userModel){
        List<PlcRedAlert> alerts = new ArrayList<>();

        for (PlcRedModel plcRedModel :plcRedModels) {
            PlcRedAlert plredModel = plcRedAlertRepository.findByContValueAndUnitNameAndDeleteStatus(plcRedModel.getContValue(), plcRedModel.getUnitName(),"0");
            if(null!=plredModel){
              plcRedModel.setId(plredModel.getId());
            }
            BooleanBuilder builder=new BooleanBuilder();
            QConstantConfig qConfig=QConstantConfig.constantConfig;
            //数据来源
            builder.and(qConfig.parentParamCode.eq("fromSource"));
            builder.and(qConfig.paramName.eq(plcRedModel.getFromSource()));
            builder.and(qConfig.paramStatus.eq(1));
            Optional<ConstantConfig> one = constantConfigRepository.findOne(builder);

            BooleanBuilder builder1=new BooleanBuilder();
            QConstantConfig qConfig1=QConstantConfig.constantConfig;
            //敏感类型
            builder1.and(qConfig1.parentParamCode.eq("agilityType"));
            builder1.and(qConfig1.paramName.eq(plcRedModel.getAgilityType()));
            builder1.and(qConfig1.paramStatus.eq(1));
            Optional<ConstantConfig> one1 = constantConfigRepository.findOne(builder1);
            //数据来源
            plcRedModel.setFromSource(one.isPresent()?one.get().getParamCode() : null);
            //敏感类型
            plcRedModel.setAgilityType(one1.isPresent()?one1.get().getParamCode() : null);


            if (Objects.nonNull(plcRedModel.getId())){
                PlcRedAlert redAlert = new PlcRedAlert();
                plredModel.setFromSource(plcRedModel.getFromSource());
                plredModel.setAgilityType(plcRedModel.getAgilityType());
                BeanUtils.copyProperties(plredModel, redAlert);
                //修改人id
                redAlert.setUpdatedId(userModel.getUserId());
                //修改人姓名
                redAlert.setUpdatedRealName(userModel.getUserName());
                //修改时间
                redAlert.setUpdatedAt(new Date());
                redAlert.setDeleteStatus("0");
                alerts.add(redAlert);
            }else {
                PlcRedAlert redAlert = new PlcRedAlert();
                BeanUtils.copyProperties(plcRedModel, redAlert);
                redAlert.setDeleteStatus("0");
                //创建人id
                redAlert.setCperatorId(userModel.getUserId());
                //创建人姓名
                redAlert.setCreatedRealName(userModel.getUserName());
                //创建时间
                redAlert.setCreatedAt(new Date());
                //修改人id
                redAlert.setUpdatedId(userModel.getUserId());
                //修改人姓名
                redAlert.setUpdatedRealName(userModel.getUserName());
                //修改时间
                redAlert.setUpdatedAt(new Date());

                alerts.add(redAlert);
            }
        }
        plcRedAlertRepository.saveAll(alerts);
    }

    /**
     * 修改红警名单
     */
    public void modelRedAlert(ModelRedAlertRequest request, UserModel userModel) {

        //管理员修改
        if (Objects.nonNull(request)) {
            Optional<PlcRedAlert> byId = plcRedAlertRepository.findById(request.getId());
            PlcRedAlert plcRedAlert = byId.get();
            if (Objects.nonNull(request.getUnitName())){
                //单位名称
                plcRedAlert.setUnitName(request.getUnitName());
            }
            if (Objects.nonNull(request.getAgilityType())){
                //敏感类型
                plcRedAlert.setAgilityType(request.getAgilityType());
            }
            if (Objects.nonNull(request.getFromSource())){
                //数据来源
                plcRedAlert.setFromSource(request.getFromSource());
            }
            //修改人id
            plcRedAlert.setUpdatedId(userModel.getUserId());
            //修改人姓名
            plcRedAlert.setUpdatedRealName(userModel.getUserName());
            //修改时间
            plcRedAlert.setUpdatedAt(new Date());
            plcRedAlertRepository.save(plcRedAlert);
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "参数不能空");
        }
    }


    /**
     * 红警名单查询
     *
     * @return
     */
    public Page<RedAlertResponse> listRedalert(String contValue,String unitName,String agilityType,String fromSource, Pageable pageable) {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QPlcRedAlert qPlcRedAlert = QPlcRedAlert.plcRedAlert;
        booleanBuilder.and(qPlcRedAlert.deleteStatus.eq("0"));
        if (Objects.nonNull(contValue)) {
            booleanBuilder.and(qPlcRedAlert.contValue.contains(contValue));
        }
        if (Objects.nonNull(unitName)) {
            booleanBuilder.and(qPlcRedAlert.unitName.contains(unitName));
        }
        if (Objects.nonNull(agilityType)) {
            booleanBuilder.and(qPlcRedAlert.agilityType.eq(agilityType));
        }
        if (Objects.nonNull(fromSource)) {
            booleanBuilder.and(qPlcRedAlert.fromSource.eq(fromSource));
        }
        // updatedAt
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC,"updatedAt"));

        Page<PlcRedAlert> all = plcRedAlertRepository.findAll(booleanBuilder, pageable);
        List<PlcRedAlert> content = all.getContent();

        Type type = new TypeToken<List<RedAlertResponse>>() {
        }.getType();
        List<RedAlertResponse> map = modelMapper.map(content, type);
        return new PageImpl<>(map, all.getPageable(), all.getTotalElements());

    }

    public boolean redAlertExists(String mobile){
        boolean exists = plcRedAlertRepository.exists(QPlcRedAlert.plcRedAlert.contValue.eq(mobile).
                and(QPlcRedAlert.plcRedAlert.deleteStatus.eq("0")));
        if(exists){
            return exists;
        }
        if(switchConfigs.getAresAntiFraudSwitch() == 1){
            //加密
            byte[] sha256 = DigestUtil.sha256(mobile);
            String encodeMobile = HexUtil.encodeHexStr(sha256);
            //获取配置名单code
            List<FQZCodeConfig> aresFQZCodeConfigs = configs.getAresFQZCodeConfig();
            List<FQZCodeConfig> fqzCodeConfigs = aresFQZCodeConfigs.stream().filter(FQZCodeConfig::getIsOpen).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(fqzCodeConfigs)) {
                return false;
            }
            BatchGetContentListByConditionReq conditionReq = new BatchGetContentListByConditionReq();
            List<BatchGetContentListByConditionReq.ConfigCodeList> configCodeList = Lists.newArrayList();
            for (FQZCodeConfig fqzCodeConfig : fqzCodeConfigs) {
                BatchGetContentListByConditionReq.ConfigCodeList codeList = conditionReq.new ConfigCodeList();
                BeanUtils.copyProperties(fqzCodeConfig, codeList);
                configCodeList.add(codeList);
            }
            conditionReq.setConfigCodeList(configCodeList);
            conditionReq.setContentList(Lists.newArrayList(encodeMobile));
            HttpClientThreadLocal.setConnectTimeout(1000);
            HttpClientThreadLocal.setReadTimeout(1000);
            try {
                Map<String, List<Map<String, String>>> stringListMap = listhubApiFeignClient.batchGetContentListByCondition(conditionReq);
                for (FQZCodeConfig fqzCodeConfig : fqzCodeConfigs) {
                    List<Map<String, String>> list = stringListMap.get(fqzCodeConfig.getConfigCode());
                    if (!CollectionUtils.isEmpty(list)) {
                        return true;
                    }
                }
            }catch (HttpClientException e){
                if(e.getErrorResponse()!=null&&e.getErrorResponse().getCode()==1010) { //熔断
                    log.error("invoke batchGetContentList error fuse", e);
                    saveAlarmLog("batchGetContentList", "FUSE");
                }else{
                    log.error("invoke batchGetContentList error", e);
                    saveAlarmLog("batchGetContentList","ERROR");
                }
            }catch (Exception e){
                log.error("invoke batchGetContentList error", e);
                saveAlarmLog("batchGetContentList","ERROR");
            }
        }
        return false;
    }


    public List<String> redAlertFindList(List<String> mobiles){
        List<PlcRedAlert> contValueIn = plcRedAlertRepository.findByDeleteStatusAndContValueIn("0", mobiles);
        List<String> redMobiles = contValueIn.stream().map(PlcRedAlert::getContValue).collect(Collectors.toList());
        if(switchConfigs.getAresAntiFraudSwitch() == 1) {
            mobiles.removeAll(redMobiles);
            Map<String, String> sha256Map = getSHA256Map(mobiles);
            //获取配置名单code
            List<FQZCodeConfig> aresFQZCodeConfigs = configs.getAresFQZCodeConfig();
            List<FQZCodeConfig> fqzCodeConfigs = aresFQZCodeConfigs.stream().filter(FQZCodeConfig::getIsOpen).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(fqzCodeConfigs)) {
                return redMobiles;
            }
            BatchGetContentListByConditionReq conditionReq = new BatchGetContentListByConditionReq();
            List<BatchGetContentListByConditionReq.ConfigCodeList> configCodeList = Lists.newArrayList();
            for (FQZCodeConfig fqzCodeConfig : fqzCodeConfigs) {
                BatchGetContentListByConditionReq.ConfigCodeList codeList = conditionReq.new ConfigCodeList();
                BeanUtils.copyProperties(fqzCodeConfig, codeList);
                configCodeList.add(codeList);
            }
            conditionReq.setConfigCodeList(configCodeList);
            conditionReq.setContentList(Lists.newArrayList(sha256Map.keySet()));
            HttpClientThreadLocal.setConnectTimeout(1000);
            HttpClientThreadLocal.setReadTimeout(1000);
            try {
                Map<String, List<Map<String, String>>> stringListMap = listhubApiFeignClient.batchGetContentListByCondition(conditionReq);
                for (FQZCodeConfig fqzCodeConfig : fqzCodeConfigs) {
                    List<Map<String, String>> list = stringListMap.get(fqzCodeConfig.getConfigCode());
                    if (!CollectionUtils.isEmpty(list)) {
                        list.forEach(v -> redMobiles.add(sha256Map.get(v.get("content"))));
                    }
                }
            }catch (HttpClientException e){
                if(e.getErrorResponse()!=null&&e.getErrorResponse().getCode()==1010) { //熔断
                    log.error("invoke batchGetContentList error fuse", e);
                    saveAlarmLog("batchGetContentList", "FUSE");
                }else{
                    log.error("invoke batchGetContentList error", e);
                    saveAlarmLog("batchGetContentList","ERROR");
                }
            }catch (Exception e){
                log.error("invoke batchGetContentList error", e);
                saveAlarmLog("batchGetContentList","ERROR");
            }
        }
        return redMobiles;
    }

    private Map<String, String> getSHA256Map(List<String> mobiles){
        HashMap<String, String> sha256Map = Maps.newHashMap();
        for (String mobile : mobiles) {
            byte[] sha256 = DigestUtil.sha256(mobile);
            sha256Map.put(HexUtil.encodeHexStr(sha256), mobile);
        }
        return sha256Map;
    }

    public void saveAlarmLog(String businessName,String alarmType){
        try{
            PlcAlarmLog plcAlarmLog = new PlcAlarmLog();
            plcAlarmLog.setAlarmType(alarmType);
            plcAlarmLog.setBusinessName(businessName);
            plcAlarmLog.setCreatedAt(new Date());
            plcAlarmLog.setUpdatedAt(new Date());
            plcAlarmLogRepository.save(plcAlarmLog);
        }catch (Exception e){
            log.warn("saveAlarmLog error",e);
        }
    }


}
