package cn.caijiajia.aresplus.application.repository.personmgm;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.dto.model.RuleConfigModel;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.personmgm.RuleConfigReq;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleConfigResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonManagementRuleConfigDetailMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonManagementRuleConfigLogMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonManagementRuleConfigMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.PERSON_REQ_REPEAT_ERROR_CODE;
import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.PERSON_REQ_REPEAT_ERROR_MSG;

/**
 * PersonMgmRuleConfigRepository
 *
 * @author shijianpeng
 */
@Repository
public class PersonMgmRuleConfigRepository {
    /**
     * 缓存
     */
    private final static Cache<String, String> localCache = Caffeine.newBuilder()
            // cache的初始容量
            .initialCapacity(5)
            // cache最大缓存数
            .maximumSize(10)
            // 设置写缓存后n秒钟过期
            .expireAfterWrite(30, TimeUnit.SECONDS)
            // 设置读写缓存后n秒钟过期,实际很少用到,类似于expireAfterWrite
            //.expireAfterAccess(17, TimeUnit.SECONDS)
            .build();

    @Resource
    private Configs configs;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private PersonManagementRuleConfigMapper personManagementRuleConfigMapper;

    @Resource
    private PersonManagementRuleConfigDetailMapper personManagementRuleConfigDetailMapper;

    @Resource
    private PersonManagementRuleConfigLogMapper personManagementRuleConfigLogMapper;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    private final String PERSON_MGM_SUM = "personMgrSum";

    private final String SCHEDULE_MGM_SUM = "schedMgrSum";

    /**
     * 保存规则配置信息
     *
     * @param configReq 包含规则配置请求数据的对象。该对象应包含需要保存的规则配置的所有必要信息。
     *                  通过该参数，函数能够接收来自外部的规则配置请求，并据此更新或创建新的规则配置。
     *
     * 注：该方法没有返回值，因为它仅负责保存配置，并不返回任何结果。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRuleConfig(RuleConfigReq configReq){
        queryRuleConfigIfExist(configReq);

        PersonManagementRuleConfig ruleConfig = modelMapper.map(configReq, PersonManagementRuleConfig.class);
        ruleConfig.setId(null);
        personManagementRuleConfigMapper.save(ruleConfig);

        Long ruleConfigId = ruleConfig.getId();
        packageItemDetails(configReq, ruleConfigId);

        PersonManagementRuleConfigExample example = new PersonManagementRuleConfigExample();
        example.createCriteria().andIdEqualTo(ruleConfigId);
        List<RuleConfigResponse> responses = queryRawRuleConfigByParam(example);
        saveRuleConifLog(null, responses.get(0), "ADD");

    }

    /**
     * 查询规则配置是否存在。
     *
     * @param configReq 包含规则配置查询条件的请求对象。该对象应包含用于查询规则配置的所有必要信息。
     *                  例如，规则ID、规则名称等。
     *
     * 该方法不返回任何结果，而是通过直接的业务逻辑处理查询结果，例如，通过日志记录查询结果或者影响业务流程。
     */
    public void queryRuleConfigIfExist(RuleConfigReq configReq){
        String ruleName = configReq.getRuleName();

        Condition<PersonManagementRuleConfig> queryCondition = new Condition<>(PersonManagementRuleConfig.class);
        queryCondition.and().andEqual(PersonManagementRuleConfig::getRuleName, ruleName);

        long count = personManagementRuleConfigMapper.countByCondition(queryCondition);
        if(count > 0){
            throw new CjjClientException(PERSON_REQ_REPEAT_ERROR_CODE, PERSON_REQ_REPEAT_ERROR_MSG);
        }
    }


    private void packageItemDetails(RuleConfigReq configReq, Long ruleConfigId) {
        Map<String, Map<String, Object>> allRuleConfig = getAllRuleConfig();

        List<PersonManagementRuleConfigDetail> ruleConfigDetails = configReq.getItemDetails().stream().filter(item -> (Boolean) item.get("status")).map(item -> {
            String itemCode = (String) item.get("itemCode");
            String itemGroup = null != allRuleConfig ? (String) allRuleConfig.get(itemCode).get("itemGroup") : null;
            Integer priority = null != allRuleConfig ? (Integer) allRuleConfig.get(itemCode).get("priority") : null;
            String itemName = null != allRuleConfig ? (String) allRuleConfig.get(itemCode).get("itemName") : null;
            String mode = null != allRuleConfig ? (String) item.get("configMode") : null;


            PersonManagementRuleConfigDetail personManagementRuleConfigDetail = new PersonManagementRuleConfigDetail();
            personManagementRuleConfigDetail.setRuleConfigId(ruleConfigId);
            personManagementRuleConfigDetail.setConfigValue(null != item.get("configValue") ? JSON.toJSONString(item.get("configValue"), SerializerFeature.WriteMapNullValue) : null);
            personManagementRuleConfigDetail.setItemCode(itemCode);
            personManagementRuleConfigDetail.setItemGroup(itemGroup);
            personManagementRuleConfigDetail.setItemName(itemName);
            personManagementRuleConfigDetail.setPriority(priority);

            if(null != mode){
                personManagementRuleConfigDetail.setConfigMode(mode);
            }else{
                personManagementRuleConfigDetail.setConfigMode("predefined");
            }

            return personManagementRuleConfigDetail;
        }).collect(Collectors.toList());

        personManagementRuleConfigDetailMapper.saveAll(ruleConfigDetails);
    }

    /**
     * 保存规则配置日志。
     * 该方法用于记录规则配置的变更日志，包括旧的规则配置、新的规则配置以及操作类型。
     *
     * @param oldRuleConfig 旧的规则配置内容，类型为String。
     * @param newRuleConfig 新的规则配置对象，类型为RuleConfigModel。
     * @param operateType 操作类型，表明是增加了规则配置、更新了规则配置还是删除了规则配置，类型为String。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveRuleConifLog(String oldRuleConfig, RuleConfigModel newRuleConfig, String operateType) {
        PersonManagementRuleConfigLog personManagementRuleConfigLog = new PersonManagementRuleConfigLog();
        personManagementRuleConfigLog.setRuleConfigId(newRuleConfig.getId());
        personManagementRuleConfigLog.setOperateType(operateType);
        personManagementRuleConfigLog.setContextPrevious(oldRuleConfig);
        personManagementRuleConfigLog.setContextPost(JSON.toJSONString(newRuleConfig, SerializerFeature.WriteMapNullValue));
        personManagementRuleConfigLog.setOperateBy(newRuleConfig.getUpdatedBy());

        personManagementRuleConfigLogMapper.save(personManagementRuleConfigLog);
    }

    /**
     * 根据参数查询规则配置信息
     *
     * @param example 包含查询条件的示例对象，用于构建查询规则配置的条件
     * @return 返回符合条件的规则配置信息列表
     */
    public List<RuleConfigResponse> queryRuleConfigByParam(PersonManagementRuleConfigExample example){
        /**
         * 预加载所有配置信息
         */
        Map<String, Map<String, Object>> conplusConfigDetail = preSetConfigDetail();
        String jsonString = JSON.toJSONString(conplusConfigDetail);
        localCache.put("ruleConfigs", jsonString);
        String localCacheConfigDetails = localCache.getIfPresent("ruleConfigs");
        final Map<String, Map<String, Object>> finalConfigDetail = JSON.parseObject(localCacheConfigDetails, new TypeToken<Map<String, Map<String, Object>>>() {
        }.getType());

        /**
         * 查询前需要把英文code 映射为中文
         */
        List<PersonManagementRuleConfig> personManagementRuleConfigs = personManagementRuleConfigMapper.selectByExample(example);
        List<ConstantConfig> personMgrSum = new ArrayList<>();
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, PERSON_MGM_SUM, 1));
        personMgrSum.addAll(constantConfigRepository.queryConstantByParam(null, null, SCHEDULE_MGM_SUM, 1));
        List<ConstantConfig> subersonMgrSum = constantConfigRepository.queryConstantInParentParam(personMgrSum);

        Map<String, String> personMap = personMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));
        Map<String, String> subPersonMap = subersonMgrSum.stream().collect(Collectors.toMap(ConstantConfig::getParamCode, ConstantConfig::getParamName));

        personManagementRuleConfigs.stream().forEach(item->{
            String secondCategory = personMap.get(item.getBpmSecondCategory());
            String thirdCategory = subPersonMap.get(item.getBpmThirdCategory());

            item.setBpmSecondCategory(null != secondCategory ? secondCategory : item.getBpmSecondCategory());
            item.setBpmThirdCategory(null != thirdCategory ? thirdCategory : item.getBpmThirdCategory());
        });


        List<RuleConfigResponse> ruleConfigResponses = personManagementRuleConfigs.stream().map(item -> {
            RuleConfigResponse ruleConfigResponse = modelMapper.map(item, RuleConfigResponse.class);

            Long id = item.getId();
            Condition<PersonManagementRuleConfigDetail> graphCondition = new Condition<>(PersonManagementRuleConfigDetail.class);
            graphCondition.and().andEqual(PersonManagementRuleConfigDetail::getRuleConfigId, id);
            List<PersonManagementRuleConfigDetail> configDetails = personManagementRuleConfigDetailMapper.findAllByCondition(graphCondition);

            Map<String, PersonManagementRuleConfigDetail> ruleConfigDetailMap = configDetails.stream().collect(Collectors.toMap(PersonManagementRuleConfigDetail::getItemCode, element -> element));

            Map<String, Map<String, Object>> preSetConfigDetail = preSetConfigDetail();
            if(CollectionUtils.isEmpty(preSetConfigDetail)){
                throw new CjjClientException(500, "本地缓存为空!");
            }

            /**
             * 规则执行项明细预处理，前端需要所有的执行项都返回
             */
            preSetConfigDetail = preSetConfigDetail.entrySet().stream().map(element -> {
                String key = element.getKey();
                Map<String, Object> value = element.getValue();

                value.put("ruleConfigId", id);
                value.put("status", false);

                PersonManagementRuleConfigDetail detail = ruleConfigDetailMap.get(key);


                if (ruleConfigDetailMap.containsKey(key)) {
                    String configValue = detail.getConfigValue();
                    JSONObject jsonObject = JSON.parseObject(configValue);
                    jsonObject.putIfAbsent("value", "");

                    value.put("status", true);
                    value.put("configMode", detail.getConfigMode());
                    // value.put("id", detail.getId());
                    value.put("configValue", jsonObject);
                }
                return element;
            }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            /**
             * 处理排班的格式，需要只保留一个status 为 true的
             */
            preSetConfigDetail = preSetConfigDetail.entrySet().stream().filter(element->{
                Map<String, Object> value = element.getValue();
                String itemGroup = value.get("itemGroup").toString();
                Boolean status = (Boolean) value.get("status");

                if(itemGroup.equals("SCHEDULE") && !status){
                    return false;
                }
                return true;
            }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            /**
             * 判断是否存在未选择排班的情况，即上述 SCHEDULE 的 status 全为false
             */
            AtomicReference<Boolean> scheduleExistFlag = new AtomicReference<>(false);
            configDetails.stream().forEach(element ->{
                String itemGroup = element.getItemGroup();

                if(itemGroup.equals("SCHEDULE")){
                    scheduleExistFlag.set(true);
                }
            });

            if(!scheduleExistFlag.get()){
                Map<String, Object> scheduleSingleShift = preSetConfigDetail().get("SCHEDULE_SINGLE_SHIFT");
                scheduleSingleShift.put("ruleConfigId", id);
                scheduleSingleShift.put("status", false);
                preSetConfigDetail.put("SCHEDULE_SINGLE_SHIFT", scheduleSingleShift);

            }

            /**
             * 排序操作
             */
            Collection<Map<String, Object>> values = preSetConfigDetail.values();

            List<Map<String, Object>> mapList = values.stream().sorted(Comparator.comparingInt(o -> Integer.parseInt(o.get("index").toString()))).collect(Collectors.toList());

            ruleConfigResponse.setItemDetails(mapList);
            return ruleConfigResponse;
        }).collect(Collectors.toList());

        localCache.invalidateAll();

        return ruleConfigResponses;
    }

    /**
     * 根据参数查询原始规则配置信息
     *
     * @param example 查询条件实例，包含需要的筛选条件和排序规则
     * @return 返回符合条件的规则配置信息列表
     */
    public List<RuleConfigResponse> queryRawRuleConfigByParam(PersonManagementRuleConfigExample example){
        /**
         * 预加载所有配置信息
         */
        Map<String, Map<String, Object>> conplusConfigDetail = preSetConfigDetail();
        String jsonString = JSON.toJSONString(conplusConfigDetail);
        localCache.put("ruleConfigs", jsonString);
        String localCacheConfigDetails = localCache.getIfPresent("ruleConfigs");

        /**
         * 查询前需要把英文code 映射为中文
         */
        List<PersonManagementRuleConfig> personManagementRuleConfigs = personManagementRuleConfigMapper.selectByExample(example);

        List<RuleConfigResponse> ruleConfigResponses = personManagementRuleConfigs.stream().map(item -> {
            RuleConfigResponse ruleConfigResponse = modelMapper.map(item, RuleConfigResponse.class);

            Long id = item.getId();
            Condition<PersonManagementRuleConfigDetail> graphCondition = new Condition<>(PersonManagementRuleConfigDetail.class);
            graphCondition.and().andEqual(PersonManagementRuleConfigDetail::getRuleConfigId, id);
            List<PersonManagementRuleConfigDetail> configDetails = personManagementRuleConfigDetailMapper.findAllByCondition(graphCondition);

            Map<String, PersonManagementRuleConfigDetail> ruleConfigDetailMap = configDetails.stream().collect(Collectors.toMap(PersonManagementRuleConfigDetail::getItemCode, element -> element));

            Map<String, Map<String, Object>> preSetConfigDetail = JSON.parseObject(localCacheConfigDetails, new TypeToken<Map<String, Map<String, Object>>>() {
            }.getType());
            if(CollectionUtils.isEmpty(preSetConfigDetail)){
                throw new CjjClientException(500, "本地缓存为空!");
            }

            /**
             * 规则执行项明细预处理，前端需要所有的执行项都返回
             */
            preSetConfigDetail = preSetConfigDetail.entrySet().stream().map(element -> {
                String key = element.getKey();
                Map<String, Object> value = element.getValue();

                value.put("ruleConfigId", id);
                value.put("status", false);

                PersonManagementRuleConfigDetail detail = ruleConfigDetailMap.get(key);


                if (ruleConfigDetailMap.containsKey(key)) {
                    String configValue = detail.getConfigValue();
                    JSONObject jsonObject = JSON.parseObject(configValue);
                    jsonObject.putIfAbsent("value", "");

                    value.put("status", true);
                    value.put("configMode", detail.getConfigMode());
                    // value.put("id", detail.getId());
                    value.put("configValue", jsonObject);
                }
                return element;
            }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            /**
             * 处理排班的格式，需要只保留一个status 为 true的
             */
            preSetConfigDetail = preSetConfigDetail.entrySet().stream().filter(element->{
                Map<String, Object> value = element.getValue();
                String itemGroup = value.get("itemGroup").toString();
                Boolean status = (Boolean) value.get("status");

                if(itemGroup.equals("SCHEDULE") && !status){
                    return false;
                }
                return true;
            }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            /**
             * 判断是否存在未选择排班的情况，即上述 SCHEDULE 的 status 全为false
             */
            AtomicReference<Boolean> scheduleExistFlag = new AtomicReference<>(false);
            configDetails.stream().forEach(element ->{
                String itemGroup = element.getItemGroup();

                if(itemGroup.equals("SCHEDULE")){
                    scheduleExistFlag.set(true);
                }
            });

            if(!scheduleExistFlag.get()){
                Map<String, Object> scheduleSingleShift = preSetConfigDetail().get("SCHEDULE_SINGLE_SHIFT");
                scheduleSingleShift.put("ruleConfigId", id);
                scheduleSingleShift.put("status", false);
                preSetConfigDetail.put("SCHEDULE_SINGLE_SHIFT", scheduleSingleShift);

            }

            /**
             * 排序操作
             */
            Collection<Map<String, Object>> values = preSetConfigDetail.values();

            List<Map<String, Object>> mapList = values.stream().sorted(Comparator.comparingInt(o -> Integer.parseInt(o.get("index").toString()))).collect(Collectors.toList());

            ruleConfigResponse.setItemDetails(mapList);
            return ruleConfigResponse;
        }).collect(Collectors.toList());

        localCache.invalidateAll();

        return ruleConfigResponses;
    }
    /**
     * 批量停止规则配置的函数。
     *
     * @param ruleConfiglist 包含需要停止的规则配置ID的列表。每个ID代表一个需要停止的规则配置。
     * @param userModel 当前操作的用户模型，用于权限验证和日志记录。
     * @return 返回一个布尔值，表示操作是否成功。成功返回true，失败返回false。
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean batchStopRuleConfig(List<Long> ruleConfiglist, UserModel userModel){
        Condition<PersonManagementRuleConfig> queryCondition = new Condition<>(PersonManagementRuleConfig.class);
        queryCondition.and().andIn(PersonManagementRuleConfig::getId, ruleConfiglist);
        long count = personManagementRuleConfigMapper.countByCondition(queryCondition);
        if(count != ruleConfiglist.size()){
            // TODO 存在不存在数据库的规则配置，提示报错
        }
        PersonManagementRuleConfig ruleConfig = new PersonManagementRuleConfig();
        ruleConfig.setStatus("CLOSE");
        ruleConfig.setUpdatedBy(userModel.getUserName());
        ruleConfig.setUpdatedAt(new Date());
        int update = personManagementRuleConfigMapper.update(ruleConfig, queryCondition);

        return update == ruleConfiglist.size();
    }

    /**
     * 获取所有规则配置的信息。
     *
     * @return 返回一个包含所有规则配置的Map。其中，键是规则的唯一标识符，值是另一个Map，
     *         该Map的键是配置项的名称，值是配置项的值（Object类型）。
     */
    public Map<String, Map<String, Object>> getAllRuleConfig(){
        Map<String, Map<String, Object>> ruleConfigMap = configs.getRuleConfigMap();
        return ruleConfigMap;
    }

    /**
     * 更新规则配置。
     * 该方法用于根据传入的请求信息更新相关的规则配置。
     *
     * @param req 包含规则配置更新信息的请求对象。此对象应包含需要更新的规则的所有必要信息。
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRuleConfig(RuleConfigReq req) {
        if(!checkIfNameSame(req)){
            queryRuleConfigIfExist(req);
        }
        /**
         * 需要查询之前的内容，便于日志记录
         */
        Condition<PersonManagementRuleConfigLog> logCondition = new Condition<>(PersonManagementRuleConfigLog.class);
        logCondition.and().andEqual(PersonManagementRuleConfigLog::getRuleConfigId, req.getId());
        List<PersonManagementRuleConfigLog> logByCondition = personManagementRuleConfigLogMapper.findAllByConditionHints(logCondition,
                new Hints<>().addSort("id", Direction.DESC).limit(1));

        PersonManagementRuleConfig ruleConfig = modelMapper.map(req, PersonManagementRuleConfig.class);
        personManagementRuleConfigMapper.updateByPrimaryKeySelective(ruleConfig);
        Long ruleConfigId = ruleConfig.getId();


        Condition<PersonManagementRuleConfigDetail> queryCondition = new Condition<>(PersonManagementRuleConfigDetail.class);
        queryCondition.and().andEqual(PersonManagementRuleConfigDetail::getRuleConfigId, ruleConfigId);
        personManagementRuleConfigDetailMapper.delete(queryCondition);

        packageItemDetails(req, ruleConfigId);

        PersonManagementRuleConfigExample example = new PersonManagementRuleConfigExample();
        example.createCriteria().andIdEqualTo(req.getId());
        List<RuleConfigResponse> responses = queryRawRuleConfigByParam(example);

        String contextPost = logByCondition.get(0).getContextPost();
        saveRuleConifLog(contextPost , responses.get(0), "UPDATE");
    }

    /**
     * 检查规则配置请求中的名称是否相同。
     *
     * @param req 规则配置请求对象，包含需要检查的名称信息。
     * @return 返回一个布尔值，如果名称相同则返回true，否则返回false。
     */
    private Boolean checkIfNameSame(RuleConfigReq req) {
        Condition<PersonManagementRuleConfig> queryCondition = new Condition<>(PersonManagementRuleConfig.class);
        queryCondition.and().andEqual(PersonManagementRuleConfig::getId, req.getId());

        PersonManagementRuleConfig one = personManagementRuleConfigMapper.findOne(queryCondition);

        String ruleName = one.getRuleName();

        return ruleName.equals(req.getRuleName());
    }

    public Map<String, Map<String, Object>> preSetConfigDetail(){
        Map<String, Map<String, Object>> configMap = configs.getRuleConfigMap();

        return configMap;
    }

    /**
     * 根据规则配置ID查询规则配置详情列表。
     *
     * @param configId 规则配置的ID，用于指定查询的规则配置。
     * @return 返回一个PersonManagementRuleConfigDetail类型的列表，包含了指定规则配置的详细信息。
     */
    public List<PersonManagementRuleConfigDetail> queryRuleConfigById(Long configId){
        Condition<PersonManagementRuleConfigDetail> queryCondition = new Condition<>(PersonManagementRuleConfigDetail.class);
        queryCondition.and().andEqual(PersonManagementRuleConfigDetail::getRuleConfigId, configId);

        List<PersonManagementRuleConfigDetail> ruleConfigDetails
                = personManagementRuleConfigDetailMapper.findAllByCondition(queryCondition);

        return ruleConfigDetails;
    }
}
