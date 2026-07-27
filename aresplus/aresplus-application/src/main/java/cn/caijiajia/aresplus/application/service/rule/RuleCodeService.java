package cn.caijiajia.aresplus.application.service.rule;

import cn.caijiajia.aresplus.application.converter.AssistRuleCodeConverter;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.rule.RuleCodeRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.ConstantConfigService;
import cn.caijiajia.aresplus.application.service.user.UserService;
import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeAddReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeGetReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeListReq;
import cn.caijiajia.aresplus.dto.req.rule.AssistRuleCodeUpdateReq;
import cn.caijiajia.aresplus.dto.req.system.ConstantRequest;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.dto.resp.rule.RuleCodeResponse;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeListVo;
import cn.caijiajia.aresplus.dto.vo.rule.AssistRuleCodeVo;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAssistRuleCodeMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAssistRuleCode;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRuleCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.aresplus.dto.common.Constants.PERSONNEL_TYPE;
/**
 * 规则代码服务类，提供与规则代码相关的操作和服务
 */
@Service
@Slf4j
public class RuleCodeService {

    @Resource
    private RuleCodeRepository ruleCodeRepository;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private AssistRuleCodeConverter assistRuleCodeConverter;

    @Resource
    private ConstantConfigRepository constantConfigRepository;

    @Resource
    private PlcAssistRuleCodeMapper plcAssistRuleCodeMapper;

    @Resource
    private UserRepository userRepository;

    /**
     * 获取所有规则代码
     *
     * @return 包含所有规则代码的列表
     */
    public List<RuleCodeResponse> getAllRuleCodes() {
        List<RuleCodeResponse> ruleCodeResponseList = ruleCodeRepository.getAllEnableRule();
        return ruleCodeResponseList;
    }


    /**
     * 根据类型获取规则代码列表
     * 本方法用于根据给定的类型参数，检索并返回一组规则代码这些规则代码适用于特定的业务类型
     *
     * @param type 类型标识符，用于区分不同的规则集合使用字符串类型，以便于灵活地定义和扩展规则类型
     * @return 返回一个List，其中包含RuleCodeResponse对象的集合每个RuleCodeResponse对象代表根据给定类型筛选出的一个规则代码
     */
    public List<RuleCodeResponse> getRuleCodesByType(String type) {
        List<RuleCodeResponse> ruleCodeResponseList = ruleCodeRepository.getRuleByType(type);
        return ruleCodeResponseList;
    }

    /**
     * 新增协催规则码
     *
     * @param req           req
     */
    public void addAssistRuleCode(AssistRuleCodeAddReq req) {
        //1.加redis锁
        String lockKey = RedisLockKey.ADD_OR_UPDATE_ASSIST_RULE_CODE.getCode() + req.getRuleCode();
        distributedLock.lock(lockKey);

        try {
            //2.判断是否有重复ruleCode和ruleName是否有重复
            checkRuleCodeOrName(req.getRuleCode(), req.getRuleName(), null);
            //3.新增
            PlcAssistRuleCode plcAssistRuleCode = assistRuleCodeConverter.addReqtoPlcAssistRuleCode(req);
            String userName = req.getUserModel().getUserName();
            String tenantCode = req.getUserModel().getSelectTenantCode();
            Date today = new Date();
            plcAssistRuleCode.setCreatedBy(userName);
            plcAssistRuleCode.setUpdatedBy(userName);
            plcAssistRuleCode.setTenantCode(tenantCode);
            plcAssistRuleCode.setCreatedAt(today);
            plcAssistRuleCode.setUpdatedAt(today);
            plcAssistRuleCodeMapper.insert(plcAssistRuleCode);
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("新增协催规则码失败。req:{}", JSONObject.toJSONString(req), e);
            throw new CjjClientException(ErrorResponseConstant.ASSIST_RULE_CODE_ADD_FAIL_CODE, ErrorResponseConstant.ASSIST_RULE_CODE_ADD_FAIL_MSG);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 更新协催规则码
     *
     * @param req           req
     */
    public void updateAssistRuleCode(AssistRuleCodeUpdateReq req) {
        //1.加redis锁
        String lockKey = RedisLockKey.ADD_OR_UPDATE_ASSIST_RULE_CODE.getCode() + req.getRuleCode();
        distributedLock.lock(lockKey);

        try {
            // 2.判断是否有重复ruleCode和ruleName是否有重复
            checkRuleCodeOrName(req.getRuleCode(), req.getRuleName(), req.getId());
            // 3.更新
            PlcAssistRuleCode plcAssistRuleCode = assistRuleCodeConverter.updateReqToPlcAssistRuleCode(req);
            String userName = req.getUserModel().getUserName();
            plcAssistRuleCode.setUpdatedBy(userName);
            plcAssistRuleCodeMapper.updateByPrimaryKeySelective(plcAssistRuleCode);
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("更新协催规则码失败。req:{}", JSONObject.toJSONString(req), e);
            throw new CjjClientException(ErrorResponseConstant.ASSIST_RULE_CODE_UPDATE_FAIL_CODE, ErrorResponseConstant.ASSIST_RULE_CODE_UPDATE_FAIL_MSG);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    /**
     * 协催规则码详情
     * @param req           AssistRuleCodeGetReq
     * @return AssistRuleCodeVo
     */
    public AssistRuleCodeVo getAssistRuleCode(AssistRuleCodeGetReq req) {
        PlcAssistRuleCode plcAssistRuleCode = plcAssistRuleCodeMapper.selectByPrimaryKey(req.getId());
        if(Objects.isNull(plcAssistRuleCode)){
            return new AssistRuleCodeVo();
        }
        AssistRuleCodeVo assistRuleCodeVo = assistRuleCodeConverter.assistRuleCodeToAssistRuleCodeVo(plcAssistRuleCode);
        //再填充人员类型
        String userType = plcAssistRuleCode.getUserType();
        if(StringUtils.isNotEmpty(userType)){
            Map<String, String> stringStringMap = constantConfigRepository.queryConstantByParamCacheMap(PERSONNEL_TYPE);
            //判断是否有数据，有的话取第一个
            List<DictDTO> dictList = new ArrayList<>();
            if(MapUtils.isNotEmpty(stringStringMap)){
                ArrayList<String> userTypeList = Lists.newArrayList(userType.split(","));
                stringStringMap.forEach((code, name)->{
                    if(userTypeList.contains(code)){
                        DictDTO dictDTO = new DictDTO();
                        dictDTO.setCode(code);
                        dictDTO.setName(name);
                        dictList.add(dictDTO);
                    }
                });
            }
            assistRuleCodeVo.setUserTypes(dictList);
        }
        return assistRuleCodeVo;
    }

    /**
     * 协催规则码列表查询
     * @param req           AssistRuleCodeListReq
     * @return PageResponse<AssistRuleCodeListVo>
     */
    public PageResponse<AssistRuleCodeListVo> listAssistRuleCode(AssistRuleCodeListReq req) {
        String ruleCode = req.getRuleCode();
        String ruleName = req.getRuleName();
        String status = req.getStatus();
        String selectTenantCode = req.getSelectTenantCode();

        Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize());
        List<PlcAssistRuleCode> plcAssistRuleCodeList = plcAssistRuleCodeMapper.selectByPage(ruleCode, ruleName, status, selectTenantCode);
        if(CollectionUtils.isEmpty(plcAssistRuleCodeList)){
            return PageResponse.of(new ArrayList<>(), page.getTotal(), page.getPageSize());
        } else {
            List<AssistRuleCodeListVo> assistRuleCodeListVoList = assistRuleCodeConverter.assistRuleCodeToAssistRuleCodeListVoList(plcAssistRuleCodeList);
            PageResponse<AssistRuleCodeListVo> assistRuleCodeListVoPageResponse = PageResponse.of(assistRuleCodeListVoList, page.getTotal(), page.getPageSize());
            //然后对返回的list进行操作人名称转换
            Set<String> userNames = assistRuleCodeListVoList.stream().map(AssistRuleCodeListVo::getUpdatedBy).collect(Collectors.toSet());
            Map<String, String> userNameMap = userRepository.getRealNameMapByUserName(new ArrayList<>(userNames));
            //替换真实姓名
            assistRuleCodeListVoList.forEach(assistRuleCodeListVo -> {
                String userName = assistRuleCodeListVo.getUpdatedBy();
                if(StringUtils.isNotEmpty(userName)){
                    assistRuleCodeListVo.setUpdatedBy(userNameMap.get(userName));
                }
            });
            return assistRuleCodeListVoPageResponse;
        }
    }

    /**
     * 校验规则码和规则名是否重复
     *
     * @param ruleCode      ruleCode
     * @param ruleName      ruleName
     * @param id            id
     */
    private void checkRuleCodeOrName(String ruleCode, String ruleName, Long id) {
        //id如果为空就是新增，如果有就是修改，修改的时候要剔除自己

        List<PlcAssistRuleCode> codeList = plcAssistRuleCodeMapper.isExistRuleCodeOrRuleName(ruleCode, ruleName, id);
        if(CollectionUtils.isNotEmpty(codeList)){

            PlcAssistRuleCode plcAssistRuleCode = codeList.get(0);
            String targetRuleCode = plcAssistRuleCode.getRuleCode();
            String targetRuleName = plcAssistRuleCode.getRuleName();

            StringBuilder errorMsg = new StringBuilder();


            if(ruleCode.equals(targetRuleCode)){
                log.warn("新增或更新协催规则码失败，ruleCode重复。ruleCode:{}", ruleCode);
                errorMsg.append(ErrorResponseConstant.ASSIST_RULE_CODE_EXIST_MSG);
            }
            if (ruleName.equals(targetRuleName)){
                log.warn("新增或更新协催规则码失败，ruleName重复。ruleName:{}", ruleName);
                errorMsg.append(ErrorResponseConstant.ASSIST_RULE_NAME_EXIST_MSG);
            }

            if(errorMsg.length() > 0){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, errorMsg.toString());
            }
        }
    }
}
