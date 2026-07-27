package cn.fintecher.fplms.service.service;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.FeatureSourceEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PortraitFeatureConf;
import cn.fintecher.fplms.entity.domain.QPortraitFeatureConf;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.FeatureTypeResponse;
import cn.fintecher.fplms.service.model.response.PortraitConfResponse;
import cn.fintecher.fplms.service.model.response.QueryPortraitResponse;
import cn.fintecher.fplms.service.repository.CaseInfoExtRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PortraitFeatureConfRepository;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.fintecher.fplms.service.service.magic.MagicService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author wdy
 * @date 2022-09-08
 */
@Service("portraitFeatureConfService")
public class PortraitFeatureConfService {

    private static final Logger logger = LoggerFactory.getLogger(PortraitFeatureConfService.class);

    @Autowired
    private PortraitFeatureConfRepository portraitFeatureConfRepository;
    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Autowired
    private MagicService magicService;
    @Resource
    private FeaturehubService featurehubService;
    @Autowired
    private Configs configs;
    @Autowired
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private CaseInfoExtRepository caseInfoExtRepository;

    public void addPortraitFeatureConf(PortraitFeatureConfAddRequest confAddRequest, UserModel userModel){
        // 查询
        BooleanBuilder builder = new BooleanBuilder();
        // 特征代码
        builder.and(QPortraitFeatureConf.portraitFeatureConf.featureKey.eq(confAddRequest.getFeatureKey()));
        // 特征来源
        builder.and(QPortraitFeatureConf.portraitFeatureConf.featureSource.eq(confAddRequest.getFeatureSource()));
        // 租户
        builder.and(QPortraitFeatureConf.portraitFeatureConf.tenantCode.eq(userModel.getSelectTenantCode()));
        Optional<PortraitFeatureConf> featureConf = portraitFeatureConfRepository.findOne(builder);
        if(featureConf.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.PORTRAIT_FEATURE_ERROR_CODE,"特征代码不能重复");
        }
        PortraitFeatureConf portraitFeatureConf=new PortraitFeatureConf();
        BeanUtils.copyProperties(confAddRequest,portraitFeatureConf);
        portraitFeatureConf.setUpdatedBy(userModel.getRealName());
        portraitFeatureConf.setCreatedAt(new Date());
        portraitFeatureConf.setUpdatedAt(new Date());
        portraitFeatureConf.setCreatedBy(userModel.getRealName());
        // 租户
        portraitFeatureConf.setTenantCode(userModel.getSelectTenantCode());
        try {
            portraitFeatureConfRepository.save(portraitFeatureConf);
        }catch (Exception e){
            logger.error("添加客户画像异常",e);
        }
    }

    public void updatePortraitFeatureConf(PortraitFeatureConfUpdateRequest confUpdateRequest, UserModel userModel){
        // 校验
        BooleanBuilder builder = new BooleanBuilder();
        // 非本Id
        builder.and(QPortraitFeatureConf.portraitFeatureConf.id.ne(confUpdateRequest.getId()));
        // 特征代码
        builder.and(QPortraitFeatureConf.portraitFeatureConf.featureKey.eq(confUpdateRequest.getFeatureKey()));
        // 特征来源
        builder.and(QPortraitFeatureConf.portraitFeatureConf.featureSource.eq(confUpdateRequest.getFeatureSource()));
        // 租户
        builder.and(QPortraitFeatureConf.portraitFeatureConf.tenantCode.eq(userModel.getSelectTenantCode()));
        long count = portraitFeatureConfRepository.count(builder);
        if (count > 0) {
            throw new CjjClientException(ErrorResponseConstant.PORTRAIT_FEATURE_ERROR_CODE, "特征代码不能重复");
        }
        Optional<PortraitFeatureConf> portraitFeatureConf = portraitFeatureConfRepository.findById(confUpdateRequest.getId());
        if(portraitFeatureConf.isPresent()){
            PortraitFeatureConf conf = portraitFeatureConf.get();
            BeanUtils.copyProperties(confUpdateRequest,conf);
            conf.setUpdatedAt(new Date());
            conf.setUpdatedBy(userModel.getRealName());
            // 租户
            conf.setTenantCode(userModel.getSelectTenantCode());
            try {
                portraitFeatureConfRepository.saveAndFlush(conf);
            }catch (Exception e){
                logger.error("修改客户画像异常",e);
            }
        }
    }

    public QueryPortraitResponse queryPortraitById(Long id) {
        Optional<PortraitFeatureConf> portraitFeatureConf = portraitFeatureConfRepository.findById(id);
        if(portraitFeatureConf.isPresent()){
            QueryPortraitResponse queryPortraitResponse =new QueryPortraitResponse();
            BeanUtils.copyProperties(portraitFeatureConf.get(),queryPortraitResponse);
            queryPortraitResponse.setFeatureTypeName(queryParamName(portraitFeatureConf.get().getFeatureType()));
            return queryPortraitResponse;
        }
        return null;
    }

    public Page<QueryPortraitResponse> portraitFeatureConfList(PortraitFeatureConfQueryRequest request, Pageable pageable, UserModel userModel) {
        BooleanBuilder booleanBuilder = request.generateQueryBuilder(userModel);
        List<Sort.Order> orders = new ArrayList<>();
        if(pageable.getSort().isSorted()){
            String[] split = pageable.getSort().toString().split(": ");
            orders.add(new Sort.Order("DESC".equalsIgnoreCase(split[1])?Sort.Direction.DESC:Sort.Direction.ASC, split[0]));
        }else{
            orders.add(new Sort.Order(Sort.Direction.DESC,"updatedAt"));
        }
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(orders));
        Page<PortraitFeatureConf> confRepositoryAll = portraitFeatureConfRepository.findAll(booleanBuilder, pageable);
        List<PortraitFeatureConf> content = confRepositoryAll.getContent();
        List<QueryPortraitResponse> portraitResponseList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(content)){
            content.forEach(conf->{
                QueryPortraitResponse portraitResponse =new QueryPortraitResponse();
                BeanUtils.copyProperties(conf,portraitResponse);
                portraitResponse.setFeatureType(queryParamName(portraitResponse.getFeatureType()));
                portraitResponseList.add(portraitResponse);
            });
        }
        return new PageImpl<>(portraitResponseList, confRepositoryAll.getPageable(), confRepositoryAll.getTotalElements());
    }

    /**
     * 查询客户画像特征
     *
     * @param uid        uid
     * @param tenantCode 租户Code
     * @return List<PortraitConfResponse>
     */
    public List<PortraitConfResponse> queryPortraitList(String uid, String tenantCode){
        BooleanBuilder builder = new BooleanBuilder();
        QPortraitFeatureConf featureConf = QPortraitFeatureConf.portraitFeatureConf;
        builder.and(featureConf.status.eq("ENABLE"));
        builder.and(featureConf.featureScene.eq("cusProfileType"));
        // 租户Code
        builder.and(featureConf.tenantCode.eq(tenantCode));
        Sort createdAt = Sort.by(Sort.Direction.ASC, "createdAt");
        Iterable<PortraitFeatureConf> all = portraitFeatureConfRepository.findAll(builder, createdAt);
        List<PortraitFeatureConf> portraitFeatureConfList = IterableUtils.toList(all);
        if(CollectionUtils.isEmpty(portraitFeatureConfList)){
            return Lists.newArrayList();
        }
        // 查询客户唯一标识
        String channelCustNo = caseInfoExtRepository.selectChannelCustNoByUid(uid);
        // 优先取客户唯一标识，其次取客户号
        uid = StringUtils.isBlank(channelCustNo) ? uid : channelCustNo;
        Map<String,String> paramMapMagic=new HashMap<>(10);
        Map<String,String> paramMapFeatureHub=new HashMap<>(10);
        Map<String,String> paramMapSystem=new HashMap<>(10);
        Map<String,String> resMap=new HashMap<>(10);
        Map<String,String> paramMap=new HashMap<>(10);
        portraitFeatureConfList.forEach(conf->{
            if(conf.getFeatureSource().equals(FeatureSourceEnum.SYSTEM.name())){
                paramMapSystem.put(conf.getFeatureKey(),conf.getFeatureSource());
            }else if(conf.getFeatureSource().equals(FeatureSourceEnum.MAGIC.name())){
                paramMapMagic.put(conf.getFeatureKey(),conf.getFeatureSource());
            }else {
                paramMapFeatureHub.put(conf.getFeatureKey(),conf.getFeatureSource());
            }
        });
        //系统标签
        if(paramMapSystem.size()>0){
            List<String> keys = new ArrayList<>(paramMapSystem.keySet());
            resMap.putAll(queryValueListByUid(uid, keys));
            paramMap.putAll(paramMapSystem);
        }
        //魔方
        if(paramMapMagic.size()>0){
            // 查询魔方数据
            List<String> keys = new ArrayList<>(paramMapMagic.keySet());
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            resMap.putAll(magicService.getValue(uid, keys, params));
            paramMap.putAll(paramMapMagic);
        }
        //特征
        if(paramMapFeatureHub.size()>0){
            // 查询特征数据
            List<String> keys = new ArrayList<>(paramMapFeatureHub.keySet());
            FeatureValueReq featureValueReq = new FeatureValueReq();
            featureValueReq.setFeatureList(StringUtils.join(keys, ","));
            featureValueReq.setIdentifier(uid);
            featureValueReq.setIdType("UID");
            resMap.putAll(featurehubService.getValue(featureValueReq));
            paramMap.putAll(paramMapFeatureHub);
        }
        List<PortraitConfResponse> confResponseList = responseList(portraitFeatureConfList,resMap,paramMap);
        return confResponseList.stream().filter(res -> CollectionUtils.isNotEmpty(res.getLabs())).collect(Collectors.toList());
    }

    public List<PortraitConfResponse> responseList(List<PortraitFeatureConf> portraitFeatureConfList,Map<String,String> resMap,Map<String,String> paramMap) {
        List<PortraitConfResponse> responseList = new ArrayList<>();
        Map<String, List<PortraitFeatureConf>> listMap = portraitFeatureConfList.stream().collect(Collectors.groupingBy(PortraitFeatureConf::getFeatureType));
        for (Map.Entry<String, List<PortraitFeatureConf>> featureType : listMap.entrySet()) {
            PortraitConfResponse confResponse = new PortraitConfResponse();
            List<PortraitConfResponse.Lab> labs  = new ArrayList<>();
            featureType.getValue().forEach(feature -> {
                //匹配成功
                confResponse.setFeatureType(queryParamName(featureType.getKey()));
                if (feature.getFeatureSource().equals(paramMap.get(feature.getFeatureKey())) && resMap.containsKey(feature.getFeatureKey())) {
                    if (StringUtils.isNotEmpty(resMap.get(feature.getFeatureKey())) && resMap.get(feature.getFeatureKey()) != null) {
                        PortraitConfResponse.Lab lab = new PortraitConfResponse.Lab();
                        lab.setFeatureName(feature.getFeatureName());
                        lab.setFeatureValue(resMap.get(feature.getFeatureKey()));
                        labs.add(lab);
                    }
                }
            });
            confResponse.setLabs(labs);
            responseList.add(confResponse);
        }
        return responseList;
    }

    public Map<String,String> queryValueListByUid(String uid,List<String> keys){
        Map<String, String> resMap = Maps.newHashMap();
        QueryValueListReq req =new QueryValueListReq();
        req.setKeys(keys);
        req.setUid(uid);
         try {
             resMap= collectionFeignClient.queryValueListByUid(req);
         }catch (Exception e){
            logger.error("调用系统标签异常",e);
        }
        return resMap;
    }

    public List<FeatureTypeResponse> queryFeatureTypeList(){
        List<ConstantConfig> constantConfigList = constantConfigRepository.findByParentParamCode(configs.getGetFeatureTypeParam());
        if(CollectionUtils.isEmpty(constantConfigList)){
            return Lists.newArrayList();
        }
        List<FeatureTypeResponse> responseList =new ArrayList<>();
        constantConfigList.forEach(config->{
            FeatureTypeResponse response =new FeatureTypeResponse();
            response.setFeatureType(config.getParamCode());
            response.setFeatureTypeName(config.getParamName());
            responseList.add(response);
        });
        return responseList;
    }

    public void updateStatus(FeatureUpdateStatusReq req, UserModel userModel){
        Optional<PortraitFeatureConf> portraitFeatureConf = portraitFeatureConfRepository.findById(req.getId());
        if(portraitFeatureConf.isPresent()){
            PortraitFeatureConf conf = portraitFeatureConf.get();
            conf.setStatus(req.getStatus());
            conf.setUpdatedAt(new Date());
            conf.setUpdatedBy(userModel.getRealName());
            try {
                portraitFeatureConfRepository.saveAndFlush(conf);
            }catch (Exception e){
                logger.error("修改客户画像异常",e);
            }
        }
    }

    public String queryParamName(String paramCode){
        return constantConfigRepository.findParamNameByCode(paramCode);
    }
}
