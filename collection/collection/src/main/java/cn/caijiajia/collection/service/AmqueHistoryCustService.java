package cn.caijiajia.collection.service;

import cn.caijiajia.collection.amque.domain.TSysCode;
import cn.caijiajia.collection.amque.domain.TSysCodeExample;
import cn.caijiajia.collection.amque.mapper.*;
import cn.caijiajia.collection.ares.domain.PlcConstantConfig;
import cn.caijiajia.collection.ares.domain.PlcConstantConfigExample;
import cn.caijiajia.collection.ares.mapper.PlcConstantConfigMapper;
import cn.caijiajia.collection.common.bo.amque.*;
import cn.caijiajia.collection.common.req.amque.AmqueHistoryCustReq;
import cn.caijiajia.collection.common.resp.amque.*;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.dto.QueryCollectionHistoryCustDetailReq;
import cn.caijiajia.collection.dto.QueryCustLoanDetailReq;
import cn.caijiajia.collection.dto.QueryCustPhoneDetailReq;
import cn.caijiajia.collection.dto.QueryHistoryCustDetailReq;
import cn.caijiajia.collection.feign.InfoconverterFeignClient;
import cn.caijiajia.collection.util.DesensitizedUtils;
import cn.caijiajia.infoconverter.common.resp.PhoneHomeResp;
import cn.caijiajia.personas.common.resp.ContactQueryResp;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class AmqueHistoryCustService {

    public static final String SYS_CODE_FLAG = "amque_key_sys_code";

    @Autowired
    private TCustomerMapper amqueTCustomerMapper;
    @Autowired
    private TSysCodeMapper amqueTSysCodeMapper;

    @Autowired
    private Configs configs;

    @Resource(name = "amqueHistory")
    private RedisClient redisClient;

    @Autowired
    private TOutSourceCusMapper amqueTOutSourceCusMapper;

    @Autowired
    private TCustomerPhoneInfoMapper amqueTCustomerPhoneInfoMapper;

    @Autowired
    private TContactPhoneInfoMapper amqueTContactPhoneInfoMapper;

    @Autowired
    private PlcConstantConfigMapper plcConstantConfigMapper;

    @Autowired
    private InfoconverterFeignClient infoconverterFeignClient;


    public AmqueHistoryCustResp queryCustByReq(AmqueHistoryCustReq req) {
        log.info("客户信息req={}", req);
        Map<String,Object> params = new HashMap<>();
        params.put("uid",req.getUid());
        params.put("customerCode",req.getCustomerCode());
        params.put("name",req.getName());
        params.put("phoneNumber",req.getPhoneNumber());
        PageInfo<AmqueHistoryCustBo> pageInfo = PageHelper
                .startPage(req.getPageNum() + 1, req.getPageSize())
                .doSelectPageInfo(() -> amqueTCustomerMapper.queryBaseInfo(params));
        List<AmqueHistoryCustBo> infoList = pageInfo.getList();
        return AmqueHistoryCustResp.builder()
                .pageSize(pageInfo.getPageSize())
                .recordTotalCount(pageInfo.getTotal())
                .infoList(infoList)
                .build();

    }

    public AmqueHistoryCaseInfoResp queryHistoryCaseInfo(AmqueHistoryCustReq req) {
        Map<String,Object> params = new HashMap<>();
        params.put("customerCode",req.getCustomerCode());
        AmqueHistoryCaseInfoResp amqueHistoryCaseInfoResp = amqueTCustomerMapper.queryCaseInfo(params);
        if(amqueHistoryCaseInfoResp.getGender() != null){
            TSysCode genderCode = getSysCode(amqueHistoryCaseInfoResp.getGender());
            if(genderCode != null){
                amqueHistoryCaseInfoResp.setCustName(amqueHistoryCaseInfoResp.getCustName()+"|"+ genderCode.getContentLang1());
            }
        }
        if(amqueHistoryCaseInfoResp.getMarryCode() != null){
            TSysCode marryCode = getSysCode(amqueHistoryCaseInfoResp.getMarryCode());
            if(marryCode != null){
                amqueHistoryCaseInfoResp.setMarryStatus( marryCode.getContentLang1());
            }
        }
        if (StringUtils.isNotBlank(amqueHistoryCaseInfoResp.getBlockCode())) {//管制码中文映射
            PlcConstantConfigExample plcConstantConfigExample = new PlcConstantConfigExample();
            plcConstantConfigExample.createCriteria().andParentParamCodeEqualTo("khgzmzs");
            List<PlcConstantConfig> khgzmzs = plcConstantConfigMapper.selectByExample(plcConstantConfigExample);
            Map<String, String> roleCodeMap = khgzmzs.stream().collect(Collectors.toMap(PlcConstantConfig::getParamCode, PlcConstantConfig::getDescription));
            String blockCode = amqueHistoryCaseInfoResp.getBlockCode();
            String[] split = blockCode.split("\\|");
            StringJoiner joiner = new StringJoiner("\n");
            Arrays.stream(split).forEach(s -> joiner.add(s + ":" + (StringUtils.isNotBlank(roleCodeMap.get(s)) ? roleCodeMap.get(s) : "无")));
            amqueHistoryCaseInfoResp.setBlockName(joiner.toString());
        }
        return amqueHistoryCaseInfoResp;
    }

    public QueryOutHistoryCustDetailResp queryOutHistoryCustDetail(QueryHistoryCustDetailReq req) {
        PageInfo<QueryOutHistoryCustDetailBo> pageInfo = PageHelper
                .startPage(req.getPageNum() + 1, req.getPageSize())
                .doSelectPageInfo(() -> amqueTOutSourceCusMapper.queryOutHistoryCustDetail(req.getUid(),req.getStartDate(), req.getEndDate()));
        List<QueryOutHistoryCustDetailBo> infoList = pageInfo.getList();
        return QueryOutHistoryCustDetailResp.builder()
                .pageSize(pageInfo.getPageSize())
                .recordTotalCount(pageInfo.getTotal())
                .infoList(infoList)
                .build();
    }

    public QueryCollectionHistoryCustDetailResp queryCollectionHistoryCustDetail(QueryCollectionHistoryCustDetailReq req) {
        PageInfo<QueryCollectionHistoryCustDetailBo> pageInfo = PageHelper
                .startPage(req.getPageNum() + 1 , req.getPageSize())
                .doSelectPageInfo(() -> amqueTOutSourceCusMapper.queryCollectionHistoryCustDetail(req.getUid(),req.getStartDate(), req.getEndDate()));
        List<String> amquePersonContactSpecialSymbols = configs.getAmquePersonContactSpecialSymbols();
        List<QueryCollectionHistoryCustDetailBo> infoList = pageInfo.getList();
        infoList.forEach(info -> {
            info.setContactPersonName(DesensitizedUtils.encryptStr(info.getContactPersonName(), amquePersonContactSpecialSymbols));
            info.setRemark(DesensitizedUtils.encryptStr(info.getRemark(), amquePersonContactSpecialSymbols));
            if (StringUtils.isNotBlank(info.getCollectionCategory())) {
                TSysCode sysCode = getSysCode(Long.valueOf(info.getCollectionCategory()));
                if (sysCode != null) {
                    info.setCollectionCategory(sysCode.getContentLang1());
                }
            }
            if (StringUtils.isNotBlank(info.getCollectionActivitive())) {
                TSysCode sysCode = getSysCode(Long.valueOf(info.getCollectionActivitive()));
                if (sysCode != null) {
                    info.setCollectionActivitive(sysCode.getContentLang1());
                }
            }
        });
        return QueryCollectionHistoryCustDetailResp.builder()
                .pageSize(pageInfo.getPageSize())
                .recordTotalCount(pageInfo.getTotal())
                .infoList(infoList)
                .build();
    }

    /**
     * 查询客户通讯录
     * @param req req
     * @return List<QueryCustPhoneDetailBo>
     */
    public List<QueryCustPhoneDetailBo> queryCustPhoneDetail(QueryCustPhoneDetailReq req) {
        List<QueryCustPhoneDetailBo> queryCustPhoneDetailBos = amqueTOutSourceCusMapper.queryCustPhoneDetail(req.getUid());
        List<String> amquePersonContactSpecialSymbols = configs.getAmquePersonContactSpecialSymbols();
        List<String> aresMunicipality = configs.getAresMunicipality();

        for (QueryCustPhoneDetailBo queryCustPhoneDetailBo : queryCustPhoneDetailBos) {
            queryCustPhoneDetailBo.setPhoneHome(getPhoneHome(aresMunicipality, queryCustPhoneDetailBo.getPhoneNumber()));
            TSysCode sysCode = getSysCode(Long.valueOf(queryCustPhoneDetailBo.getPhoneCategory()));
            if (sysCode != null) {
                queryCustPhoneDetailBo.setPhoneCategory(sysCode.getContentLang1());
            }
            queryCustPhoneDetailBo.setName(DesensitizedUtils.encryptStr(queryCustPhoneDetailBo.getName(), amquePersonContactSpecialSymbols));
            queryCustPhoneDetailBo.setTagsAndStatus("");
            //---------------------------号码标签start---------------------------
//            ContactQueryResp contactQueryResp = personasFeignClient.tagsAndStatus("ares",req.getUid(),queryCustPhoneDetailBo.getPhoneNumber());
//            List<ContactQueryResp.Tag> tags = contactQueryResp.getTags();
//            List<ContactQueryResp.Tag> uidTags =  contactQueryResp.getUidTags();
//            List<ContactQueryResp.Tag> tagsTotal = new ArrayList<>();
//            tagsTotal.addAll(tags);
//            tagsTotal.addAll(uidTags);
//            StringBuilder tagsAndStatus = new StringBuilder();
//            if(ObjectUtil.isEmpty(tagsTotal)) {
//                queryCustPhoneDetailBo.setTagsAndStatus("");
//            }else {
//                Collections.sort(tagsTotal,new ComparatorTag());
//                for(int i=0;i<tagsTotal.size();i++){
//                    tagsAndStatus.append(tagsTotal.get(i).getTagKey()).append(",");
//                }
//                queryCustPhoneDetailBo.setTagsAndStatus(tagsAndStatus.substring(0,tagsAndStatus.length()-1));
//            }
        }
        return queryCustPhoneDetailBos;
    }
    private String getPhoneHome(List<String> aresMunicipality, String mobile){
        StringBuilder phoneHome = new StringBuilder();
        try {
            PhoneHomeResp phoneHomeResp = infoconverterFeignClient.getPhoneHomeByPhoneNo(mobile);
            if (Objects.nonNull(phoneHomeResp)) {
                phoneHome.append("(");
                if (aresMunicipality.contains(phoneHomeResp.getProvince())) {
                    phoneHome.append(phoneHomeResp.getProvince());
                }else {
                    phoneHome.append(phoneHomeResp.getProvince()).append("|").append(phoneHomeResp.getCity());
                }
                phoneHome.append(")");
            }
        }catch (Exception e){
            log.error("获取号码归属地异常", e);
        }
        return phoneHome.toString();
    }

    class ComparatorTag implements Comparator<ContactQueryResp.Tag> {
        public int compare(ContactQueryResp.Tag m1, ContactQueryResp.Tag m2) {
            //比较的字段,这里是按照自定义排序字段进行升序排列，如果要降序，对调两个比较参数即可。
            return m1.getLevel().compareTo(m2.getLevel());
        }
    }

    public QueryCustMarkDetailResp queryCustMarkDetail(QueryCollectionHistoryCustDetailReq req) {
        PageInfo<QueryCustMarkDetailBo> pageInfo = PageHelper
                .startPage(req.getPageNum() + 1, req.getPageSize())
                .doSelectPageInfo(() -> amqueTOutSourceCusMapper.queryCustMarkDetail(req.getUid()));
        List<QueryCustMarkDetailBo> infoList = pageInfo.getList();
        return QueryCustMarkDetailResp.builder()
                .pageSize(pageInfo.getPageSize())
                .recordTotalCount(pageInfo.getTotal())
                .infoList(infoList)
                .build();
    }

    public QueryCustLoanDetailResp queryCustLoanDetail(QueryCustLoanDetailReq req) {
        PageInfo<QueryCustLoanDetailBo> pageInfo = PageHelper
                .startPage(req.getPageNum() + 1 , req.getPageSize())
                .doSelectPageInfo(() -> amqueTOutSourceCusMapper.queryCustLoanDetail(req.getUid()));
        List<QueryCustLoanDetailBo> infoList = pageInfo.getList();
        return QueryCustLoanDetailResp.builder()
                .pageSize(pageInfo.getPageSize())
                .recordTotalCount(pageInfo.getTotal())
                .infoList(infoList)
                .build();
    }

    private TSysCode getSysCode(Long id){
        String value = redisClient.getRedisOps().opsForValue().get(SYS_CODE_FLAG + id);
        if( value == null){
            TSysCodeExample example = new TSysCodeExample();
            example.createCriteria().andIdEqualTo(id);
            List<TSysCode> amqueTSysCodes = amqueTSysCodeMapper.selectByExample(example);
            if(CollectionUtils.isNotEmpty(amqueTSysCodes)){
                redisClient.getRedisOps().opsForValue().set(SYS_CODE_FLAG+ id, JSONObject.toJSONString(amqueTSysCodes.get(0)),13L, TimeUnit.HOURS);
                return amqueTSysCodes.get(0);
            }else{
                return null;
            }
        }else{
            return JSONObject.parseObject(value,TSysCode.class);
        }

    }

    public QueryPhoneNumberResp queryPhoneNumber(Long id, String isSelf) {
        QueryPhoneNumberResp queryPhoneNumberResp = new QueryPhoneNumberResp();
        if(StringUtils.equals(isSelf, "1")){
            AmqueTCustomerPhoneInfoBo amqueTCustomerPhoneInfoBo = amqueTCustomerPhoneInfoMapper.queryPhoneNumber(id);
            if (Objects.nonNull(amqueTCustomerPhoneInfoBo)) {
                queryPhoneNumberResp.setPhoneNumber(amqueTCustomerPhoneInfoBo.getPhoneNumber());
                queryPhoneNumberResp.setName(amqueTCustomerPhoneInfoBo.getName());
                queryPhoneNumberResp.setRelationship(amqueTCustomerPhoneInfoBo.getRelationship());
                queryPhoneNumberResp.setPhoneType(amqueTCustomerPhoneInfoBo.getPhoneType());
            }
        }else {
            AmqueTContactPhoneInfoBo amqueTContactPhoneInfoBo = amqueTContactPhoneInfoMapper.queryPhoneNumber(id);
            if (Objects.nonNull(amqueTContactPhoneInfoBo)) {
                queryPhoneNumberResp.setPhoneNumber(amqueTContactPhoneInfoBo.getPhoneNumber());
                queryPhoneNumberResp.setName(amqueTContactPhoneInfoBo.getName());
                queryPhoneNumberResp.setRelationship(amqueTContactPhoneInfoBo.getRelationship());
                queryPhoneNumberResp.setPhoneType(amqueTContactPhoneInfoBo.getPhoneType());
            }
        }
        return queryPhoneNumberResp;
    }

    public QuerySocialRelationResp querySocialRelation(String customerCode, String phone) {
        QuerySocialRelationResp querySocialRelationResp = new QuerySocialRelationResp();
        QueryCustPhoneDetailBo queryCustPhoneDetailBo = amqueTCustomerPhoneInfoMapper.querySocialRelation(customerCode, phone);
        if (Objects.nonNull(queryCustPhoneDetailBo)) {
            querySocialRelationResp.setRelationship(queryCustPhoneDetailBo.getRelationship());
            querySocialRelationResp.setPhoneType(queryCustPhoneDetailBo.getPhoneCategory());
            querySocialRelationResp.setName(queryCustPhoneDetailBo.getName());
            querySocialRelationResp.setId(queryCustPhoneDetailBo.getId());
            querySocialRelationResp.setSelf(true);
        }else {
            queryCustPhoneDetailBo = amqueTContactPhoneInfoMapper.querySocialRelation(customerCode, phone);
            if (Objects.nonNull(queryCustPhoneDetailBo)) {
                querySocialRelationResp.setRelationship(queryCustPhoneDetailBo.getRelationship());
                querySocialRelationResp.setPhoneType(queryCustPhoneDetailBo.getPhoneCategory());
                querySocialRelationResp.setName(queryCustPhoneDetailBo.getName());
                querySocialRelationResp.setId(queryCustPhoneDetailBo.getId());
                querySocialRelationResp.setSelf(true);
            }
        }
        return querySocialRelationResp;
    }
}
