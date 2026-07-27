package cn.fintecher.fplms.service.service.auth;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.SearchType;
import cn.caijiajia.aresplus.dto.req.caseinfo.*;
import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseAddResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseCheckResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.BlackCaseDelResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.cache.api.CacheManager;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.enums.RuleCategory;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.DataAuthType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.constant.RedisKeyConstant;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.utils.ThreadLocalUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 案件鉴权
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CaseAuthService {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private CacheManager cjjCacheManager;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    /**
     * 个人是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     */
    public void authPersonal(RuleCategory ruleCategory, String caseNumber, UserModel userModel) {
        // 是否有权限
        boolean isAuth;
        switch (ruleCategory) {
            case TEL:
                // 电催
                isAuth = this.authTelPersonal(caseNumber, userModel);
                break;
            case OUTER:
                // 委外
                isAuth = this.authOuterPersonal(caseNumber, userModel);
                break;
            case MEDIATION:
                // 调解
                isAuth = this.authMedPersonal(caseNumber, userModel);
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        // 有无案件权限
        if (!isAuth) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }
    }

    /**
     * 电催-个人是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     * @return boolean true-是 false-否
     */
    public boolean authTelPersonal(String caseNumber, UserModel userModel) {
        // 构建req
        TelPersonalCasePoolRequestBase req = new TelPersonalCasePoolRequestBase();
        req.setCaseNumber(caseNumber);
        req.setPage(0);
        req.setSize(1);
        // 构建登录用户信息
        req.setUserModel(this.assmebleBaseUserModel(userModel));
        // 查询
        PageInfo<?> response = aresPlusFeignClient.queryPersonalCaseInfo(req);
        // 判断是否查询到数据
        return response != null && CollectionUtils.isNotEmpty(response.getList());
    }

    /**
     * 委外-个人是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     * @return boolean true-是 false-否
     */
    public boolean authOuterPersonal(String caseNumber, UserModel userModel) {
        // 构建req
        BaseOutSourceCasePoolRequest req = new BaseOutSourceCasePoolRequest();
        req.setCaseNumber(caseNumber);
        req.setPage(0);
        req.setSize(1);
        // 构建登录用户信息
        req.setUserModel(this.assmebleBaseUserModel(userModel));
        // 查询
        PageInfo<?> response = aresPlusFeignClient.queryPersonalCaseInfo(req);
        // 判断是否查询到数据
        return response != null && CollectionUtils.isNotEmpty(response.getList());
    }

    /**
     * 调解-个人是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     * @return boolean true-是 false-否
     */
    public boolean authMedPersonal(String caseNumber, UserModel userModel) {
        // 构建req
        MedPersonalCasePoolReq req = new MedPersonalCasePoolReq();
        req.setCaseNumber(caseNumber);
        req.setPage(0);
        req.setSize(1);
        // 查询
        PageResponse<?> response = caseInfoFeignClient.queryMedPersonalCasePool(req, userModel.getToken());
        // 判断是否查询到数据
        boolean isAuth = response != null && CollectionUtils.isNotEmpty(response.getContent());
        if (isAuth) {
            return true;
        }
        // 历史案件
        req.setSearchType(SearchType.HISTORY_CASE.getCode());
        // 查询
        response = caseInfoFeignClient.queryMedPersonalCasePool(req, userModel.getToken());
        // 判断是否查询到数据
        return response != null && CollectionUtils.isNotEmpty(response.getContent());
    }

    /**
     * 团队是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     */
    public void authTeam(RuleCategory ruleCategory, String caseNumber, UserModel userModel) {
        // 是否有权限
        boolean isAuth;
        switch (ruleCategory) {
            case TEL:
                // 电催
                isAuth = this.authTelTeam(caseNumber, userModel);
                break;
            case OUTER:
                // 委外
                isAuth = this.authOuterTeam(caseNumber, userModel);
                break;
            case MEDIATION:
                // 调解
                isAuth = this.authMedTeam(caseNumber, userModel);
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
        }
        // 有无案件权限
        if (!isAuth) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }
    }

    /**
     * 电催-团队是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     * @return boolean true-是 false-否
     */
    public boolean authTelTeam(String caseNumber, UserModel userModel) {
        // 构建req
        TelTeamCasePoolRequestBase req = new TelTeamCasePoolRequestBase();
        req.setCaseNumber(caseNumber);
        req.setPage(0);
        req.setSize(1);
        // 构建登录用户信息
        req.setUserModel(this.assmebleBaseUserModel(userModel));
        // 查询
        PageInfo<?> response = aresPlusFeignClient.queryTeamCaseInfo(req);
        // 判断是否查询到数据
        return response != null && CollectionUtils.isNotEmpty(response.getList());
    }

    /**
     * 委外-团队是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     * @return boolean true-是 false-否
     */
    public boolean authOuterTeam(String caseNumber, UserModel userModel) {
        // 构建req
        BaseOutSourceCasePoolRequest req = new BaseOutSourceCasePoolRequest();
        req.setCaseNumber(caseNumber);
        req.setPage(0);
        req.setSize(1);
        // 构建登录用户信息
        req.setUserModel(this.assmebleBaseUserModel(userModel));
        // 查询
        PageInfo<?> response = aresPlusFeignClient.queryTeamCaseInfo(req);
        // 判断是否查询到数据
        return response != null && CollectionUtils.isNotEmpty(response.getList());
    }

    /**
     * 调解-团队是否有权限
     *
     * @param caseNumber 客户号
     * @param userModel  登录用户
     * @return boolean true-是 false-否
     */
    public boolean authMedTeam(String caseNumber, UserModel userModel) {
        // 构建req
        MedTeamCasePoolReq req = new MedTeamCasePoolReq();
        req.setCaseNumber(caseNumber);
        req.setPage(0);
        req.setSize(1);
        // 查询
        PageResponse<?> response = caseInfoFeignClient.queryMedTeamCasePool(req, userModel.getToken());
        // 判断是否查询到数据
        boolean isAuth = response != null && CollectionUtils.isNotEmpty(response.getContent());
        if (isAuth) {
            return true;
        }
        // 历史案件
        req.setSearchType(SearchType.HISTORY_CASE.getCode());
        // 查询
        response = caseInfoFeignClient.queryMedTeamCasePool(req, userModel.getToken());
        // 判断是否查询到数据
        return response != null && CollectionUtils.isNotEmpty(response.getContent());
    }

    /**
     * 新增案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseAddResp>
     */
    public CommonResult<BlackCaseAddResp> addBlackCase(BlackCaseAddReq req) {
        CommonResult<BlackCaseAddResp> commonResult = caseInfoFeignClient.addBlackCase(req);
        // 驱逐缓存
        cjjCacheManager.evict(RedisKeyConstant.BLACK_CASE_KEY, req.getCaseNumber());
        return commonResult;
    }

    /**
     * 删除案件黑名单
     *
     * @param req req
     * @return CommonResult<BlackCaseDelResp>
     */
    public CommonResult<BlackCaseDelResp> delBlackCase(BlackCaseDelReq req) {
        CommonResult<BlackCaseDelResp> commonResult = caseInfoFeignClient.delBlackCase(req);
        // 驱逐缓存
        cjjCacheManager.evict(RedisKeyConstant.BLACK_CASE_KEY, req.getCaseNumber());
        return commonResult;
    }

    /**
     * 检查案件黑名单
     *
     * @param caseNumber 客户号
     * @return boolean true-是 false-否
     */
    public boolean checkBlackCase(String caseNumber) {
        // 从缓存里获取
        Boolean result = (Boolean) cjjCacheManager.get(RedisKeyConstant.BLACK_CASE_KEY, caseNumber);
        if (result != null) {
            return result;
        }
        // 从数据库里获取
        result = this.checkBlackCaseDb(caseNumber);
        // 设置缓存
        cjjCacheManager.set(RedisKeyConstant.BLACK_CASE_KEY, caseNumber, result);
        return result;
    }

    /**
     * 检查案件黑名单
     *
     * @param caseNumber 客户号
     * @return boolean true-是 false-否
     */
    public boolean checkBlackCaseDb(String caseNumber) {
        BlackCaseCheckReq req = new BlackCaseCheckReq();
        req.setCaseNumber(caseNumber);
        CommonResult<BlackCaseCheckResp> result;
        try {
            result = ThreadLocalUtil.wrapperTimeOut(() -> caseInfoFeignClient.checkBlackCase(req), 1000);
        } catch (Exception e) {
            return false;
        }
        if (result == null) {
            return false;
        }
        BlackCaseCheckResp resp = result.getData();
        if (resp == null) {
            return false;
        }
        return CommonFlag.YES.getCodeStringValue().equals(resp.getBlackCaseFlag());
    }

    /**
     * 查询案件停催状态
     * TY-停催可访问(只读)；TN-停催不可访问；NT-正常可访问
     *
     * @param caseNumber 案件号
     * @param dataAuth 数据权限类型
     * @return String 停催状态标识
     */
    public String checkStopCollectionCaseCache(String caseNumber, String dataAuth) {
        String finalDataAuth = StringUtils.isBlank(dataAuth) ? DataAuthType.SELF.name() : dataAuth;
        // 获取结果
        String redisKey = RedisKeyConstant.STOP_COLLECTION_STATUS_KEY + caseNumber + ":" + finalDataAuth;
        Object resp = jacksonObjectRedisTemplate.opsForValue().get(redisKey);
        log.debug("checkStopCollectionCaseCache的key为{},缓存数据为:{}", redisKey, resp);
        if (resp instanceof String) {
            return (String) resp;
        }

        // 默认正常可访问
        String finalResult = "NT";
        // 查询数据库停催状态
        String result = caseInfoRepository.getStopCollectionStatusByCaseNumber(caseNumber);
        // 停催状态为YES停催中，继续判断数据权限范围
        if ("YES".equals(result)) {
            if (DataAuthType.ALL.name().equals(finalDataAuth)) {
                finalResult = "NT";
            } else if (DataAuthType.DEPARTMENT.name().equals(finalDataAuth)) {
                finalResult = "TY";
            } else {
                finalResult = "TN";
            }
        }
        // 写入缓存 固定5分钟
        jacksonObjectRedisTemplate.opsForValue().set(redisKey, finalResult,5, TimeUnit.MINUTES);
        return finalResult;
    }

    /**
     * 组装BaseUserModel
     *
     * @param userModel userModel
     */
    private BaseUserModel assmebleBaseUserModel(UserModel userModel) {
        BaseUserModel baseUserModel = new BaseUserModel();
        baseUserModel.setUserId(userModel.getUserId());
        baseUserModel.setIsAdmin(userModel.getIsAdmin());
        baseUserModel.setDataAuthDeptIds(userModel.getDataAuthDeptIds());
        baseUserModel.setSelectTenantCode(userModel.getSelectTenantCode());
        baseUserModel.setDeptId(userModel.getDeptId());
        baseUserModel.setDeptAllUserId(userModel.getDeptAllUserId());
        return baseUserModel;
    }

}
