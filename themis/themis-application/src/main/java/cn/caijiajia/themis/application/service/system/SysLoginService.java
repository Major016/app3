package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.ResourceType;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeCheckReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeUrlGetReq;
import cn.caijiajia.aresplus.dto.req.login.*;
import cn.caijiajia.aresplus.dto.req.valid.ValidCodeReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.face.FaceAgreementGetResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeCheckResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeResultResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeUrlGetResp;
import cn.caijiajia.aresplus.dto.resp.login.LoginCheckResp;
import cn.caijiajia.aresplus.dto.resp.login.PasswordTemporaryGetResp;
import cn.caijiajia.aresplus.dto.resp.login.SysLoginValidResp;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.system.SysLoginConverter;
import cn.caijiajia.themis.application.converter.system.SysResourceConverter;
import cn.caijiajia.themis.application.converter.system.SysUserConverter;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysLoginManger;
import cn.caijiajia.themis.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.themis.application.service.aop.HttpClientApiKey;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.ExceptionUtil;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.enums.UserStatus;
import cn.caijiajia.themis.domain.system.SysResourceBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.system.SysFaceLoginReq;
import cn.caijiajia.themis.dto.req.system.SysLoginReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.system.SysLoginResourceResp;
import cn.caijiajia.themis.dto.resp.system.SysLoginResp;
import cn.caijiajia.themis.dto.resp.system.SysResourceResp;
import cn.caijiajia.themis.dto.resp.system.SysUserResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * SysLoginService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SysLoginService {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysLoginManger sysLoginManger;
    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private SysUserConverter sysUserConverter;
    @Resource
    private SysResourceConverter sysResourceConverter;
    @Resource
    private SysLoginConverter sysLoginConverter;

    /**
     * 登录预校验
     *
     * @param req req
     * @return CommonResult<LoginCheckResp>
     */
    public CommonResult<LoginCheckResp> loginCheck(LoginCheckReq req) {
        // 调用
        return systemBasisFeignClient.loginCheck(req);
    }

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return CommonResult<FaceRecognizeCheckResp>
     */
    public CommonResult<FaceRecognizeCheckResp> faceRecognizeCheck(FaceRecognizeCheckReq req) {
        return systemBasisFeignClient.faceRecognizeCheckV2(req);
    }

    /**
     * 查询人脸授权协议
     *
     * @return FaceAgreementGetResp
     */
    public FaceAgreementGetResp getFaceRecognizeAgreement() {
        return systemBasisFeignClient.getFaceRecognizeAgreement();
    }

    /**
     * 获取人脸识别发起Url
     *
     * @param req req
     * @return FaceRecognizeUrlGetResp
     */
    public FaceRecognizeUrlGetResp getFaceRecognizeUrl(FaceRecognizeUrlGetReq req) {
        // 场景
        req.setScene(FaceScene.LOGIN.getCode());
        // 系统
        req.setSystem(FaceSystem.THEMIS.getCode());
        return systemBasisFeignClient.getFaceRecognizeUrl(req);
    }

    /**
     * 登录
     *
     * @param req req
     * @return CommonResp<LoginResponse>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.GET_USER_BO)
    public CommonResp<SysLoginResp> login(SysLoginReq req) {
        // 校验登陆
        SysUserBO sysUserBO = this.checkBeforeLogin(req);
        Long userId = sysUserBO.getUserId();
        // 组装数据
        sysUserService.assembleUserInfo(sysUserBO);
        // 生成Token
        String token = sysLoginManger.generateAndCacheLoginToken(sysUserBO);
        // 登录之后
        this.doAfterLoginSuc(sysUserBO, req.getLoginWay());
        // 返回
        return CommonResp.ok(SysLoginResp.builder()
                .token(token)
                .userId(userId)
                .build());
    }

    /**
     * 登录成功之后
     *
     * @param sysUserBO 用户
     * @param loginWay  登录方式
     */
    private void doAfterLoginSuc(SysUserBO sysUserBO, String loginWay) {
        // 添加登陆日志
        operationLogManger.addOperationLog(LogOperation.LOGIN_SUC, sysUserBO.getRealName());
        Long userId = sysUserBO.getUserId();
        // 账号密码临时登录机会更新
        this.updatePasswdLoginTemporary(userId, loginWay);
    }

    /**
     * 登出
     *
     * @return CommonResp<?>
     */
    public CommonResp<?> logout() {
        // 获取用户信息
        SysUserBO sysUserBO = UserContext.get();
        if (sysUserBO == null) {
            // 未登录
            log.info("sysUserBO is null");
            return CommonResp.ok();
        }
        // 删除登陆信息缓存
        sysLoginManger.deleteLoginUserCache(sysUserBO);
        // 清除上下文
        UserContext.remove();
        // 添加登出日志
        operationLogManger.addOperationLog(LogOperation.LOGOUT_SUC, sysUserBO.getRealName());
        return CommonResp.ok();
    }

    /**
     * 获取登录用户的资源
     *
     * @return CommonResp<LoginResourceResp>
     */
    public CommonResp<SysLoginResourceResp> getResourceByLoginUser() {
        SysLoginResourceResp loginResourceResp = new SysLoginResourceResp();
        // 获取用户信息
        SysUserBO sysUserBO = UserContext.get();
        // 获取资源
        List<SysResourceBO> sysResourceBOList = sysUserBO.getResources();
        if (CollectionUtils.isEmpty(sysResourceBOList)) {
            // 默认
            loginResourceResp.setMenuResourceResponses(Collections.emptyList());
            loginResourceResp.setControlResourceResponses(Collections.emptyList());
            return CommonResp.ok(loginResourceResp);
        }
        // 分类
        List<SysResourceResp> menuResourceResponses = new ArrayList<>();
        List<SysResourceResp> controlResourceResponses = new ArrayList<>();
        sysResourceBOList.forEach(sysResourceBO -> {
            // 按类型分类
            if (ResourceType.CONTROL.name().equals(sysResourceBO.getType())) {
                controlResourceResponses.add(sysResourceConverter.sysResourceBo2SysResourceResp(sysResourceBO));
            } else {
                menuResourceResponses.add(sysResourceConverter.sysResourceBo2SysResourceResp(sysResourceBO));
            }
        });
        // 返回
        loginResourceResp.setMenuResourceResponses(menuResourceResponses);
        loginResourceResp.setControlResourceResponses(controlResourceResponses);
        return CommonResp.ok(loginResourceResp);
    }

    /**
     * 获取登录用户信息
     *
     * @return CommonResp<UserResponse>
     */
    public CommonResp<SysUserResp> getLoginUser() {
        SysUserBO sysUserBO = UserContext.get();
        // 返回
        return CommonResp.ok(sysUserConverter.sysUserBo2SysUserResp(sysUserBO));
    }

    /**
     * 当前用户是否具有权限
     *
     * @param resourceId 资源Id
     * @return boolean true 是 false 否
     */
    public boolean isCurrentUserAuth(long resourceId) {
        // 获取用户
        SysUserBO sysUserBO = UserContext.get();
        if (sysUserBO == null) {
            return false;
        }
        // 获取用户资源
        List<SysResourceBO> sysResourceBOList = sysUserBO.getResources();
        if (CollectionUtils.isEmpty(sysResourceBOList)) {
            return false;
        }
        // 判断资源是否授权
        return sysResourceBOList.stream().anyMatch(resourceBO -> resourceBO.getId().equals(resourceId));
    }

    /**
     * 登录校验
     *
     * @param req req
     * @return SysUserBO
     */
    private SysUserBO checkBeforeLogin(SysLoginReq req) {
        String loginWay = req.getLoginWay();
        // 是否人脸登录
        if (LoginWay.FACE.getCode().equals(loginWay)) {
            // 人脸
            return this.checkForFaceLogin(req);
        }
        // 账密登录
        return this.checkForPasswordLogin(req);
    }

    /**
     * 登录校验-人脸
     *
     * @param req req
     * @return SysUserBO
     */
    private SysUserBO checkForFaceLogin(SysLoginReq req) {
        // 参数必填
        SysFaceLoginReq sysFaceLoginReq = req.getFaceLogin();
        if (sysFaceLoginReq == null || StringUtils.isBlank(sysFaceLoginReq.getOrderNo())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸请求信息必传，请检查后重试！");
        }
        // 组装请求
        FaceRecognizeResultReq faceRecognizeResultReq = sysLoginConverter.toFaceRecognizeResultReq(sysFaceLoginReq);
        // 获取人脸识别结果
        FaceRecognizeResultResp faceRecognizeResultResp = systemBasisFeignClient.getFaceRecognizeResult(faceRecognizeResultReq);
        if (faceRecognizeResultResp == null || faceRecognizeResultResp.getId() == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取人脸识别结果失败，请检查后重试！");
        }
        // 用户Id
        Long userId = faceRecognizeResultResp.getUserId();
        // 用户名
        String userName = faceRecognizeResultResp.getUserName();
        // 是否认证成功
        String result = faceRecognizeResultResp.getResult();
        if (!CommonTaskResult.SUCCESS.getCode().equals(result)) {
            // 尝试发放人脸登录连续失败场景下的临时账号密码登录机会
            PasswordTemporaryAddReq passwordTemporaryAddReq = new PasswordTemporaryAddReq();
            passwordTemporaryAddReq.setUserId(userId);
            passwordTemporaryAddReq.setUserName(userName);
            systemBasisFeignClient.addPasswdLoginTemporary(passwordTemporaryAddReq);
            // 提示用户
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸比对不通过！");
        }
        // 查询用户
        UserVO userVO = sysUserService.getUserByUserName(userName);
        if (userVO == null) {
            log.error("userName cannot find user,userName:{}", userName);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "人脸比对不通过！");
        }
        // 登录校验-通用
        this.commonCheckBeforeLogin(userVO);
        // 转化
        return sysUserConverter.userVO2SysUserBO(userVO);
    }

    /**
     * 登录校验-账密
     *
     * @param req req
     * @return SysUserBO
     */
    private SysUserBO checkForPasswordLogin(SysLoginReq req) {
        String userName = req.getUserName();
        String password = req.getPassword();
        if (StringUtils.isBlank(userName) || StringUtils.isBlank(password)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户名或密码必传，请检查后重试！");
        }
        // 验证验证码
        this.validCode(req);
        // 验证密码
        UserVO userVO = sysUserService.getUserByUserName(userName);
        if (userVO == null) {
            // 不存在的账号
            this.addAndGetPasswdAttemptCount(userName);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "您输入的账号或密码不正确，请重试！");
        }
        // 是否支持此登录方式
        Long userId = userVO.getId();
        int passwdLoginTemporaryTimes = this.getTodayPasswdLoginTemporaryTimes(userId);
        String loginWay = userVO.getLoginWay();
        if (!LoginWay.FACE_OR_PASSWORD.getCode().equals(loginWay) && passwdLoginTemporaryTimes == 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "用户名错误或不支持密码登录！");
        }
        // 验证密码
        String passwordMd5 = EnAndDecryptionManager.md5Encrypt(req.getPassword());
        String passwordDb = userVO.getPassword();
        if (!passwordDb.equals(passwordMd5)) {
            // 密码不正确，增加密码尝试次数
            this.addAndGetPasswdAttemptCount(userName);
            // 判断是否需要验证码
            if (this.isNeedValidCode(userName)) {
                throw new CjjClientException(ResponseCode.PASSWORD_WRONG_TOO_MANY_ERROR.getCode(), "您输入的账号或密码不正确，请重试！");
            } else {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "您输入的账号或密码不正确，请重试！");
            }
        }
        // 登录校验-通用
        this.commonCheckBeforeLogin(userVO);
        // 登录校验成功，删除密码尝试次数
        CompletableFuture.runAsync(() -> {
            aresPlusFeignClient.deletePasswdAttemptCount(PasswdAttemptValidReq.builder().userName(userName).build());
        });
        // 转化
        return sysUserConverter.userVO2SysUserBO(userVO);
    }

    /**
     * 登录校验-通用
     *
     * @param userVO userVO
     */
    private void commonCheckBeforeLogin(UserVO userVO) {
        // 用户离职校验
        String userStatus = userVO.getUserStatus();
        if (UserStatus.DIMISSION.getCode().equals(userStatus)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "您的账号已注销，禁止登录！");
        }
    }

    /**
     * 验证验证码
     *
     * @param req req
     */
    private void validCode(SysLoginReq req) {
        String userName = req.getUserName();
        String codeId = req.getCodeId();
        String code = req.getCode();
        boolean isCodeInclude = StringUtils.isNotBlank(codeId) && StringUtils.isNotBlank(code);
        // 页面已经进入验证码模式 || 是否需验证码
        if (isCodeInclude || this.isNeedValidCode(userName)) {
            // 验证验证码
            if (StringUtils.isBlank(codeId) || StringUtils.isBlank(code)) {
                throw new CjjClientException(ResponseCode.PASSWORD_WRONG_TOO_MANY_ERROR.getCode(), ResponseCode.PASSWORD_WRONG_TOO_MANY_ERROR.getMsg());
            }
            ValidCodeReq validCodeReq = new ValidCodeReq();
            validCodeReq.setCodeId(codeId);
            validCodeReq.setCode(code);
            CommonResult<?> commonResult = null;
            try {
                // 验证验证码
                commonResult = aresPlusFeignClient.validCode(validCodeReq);
            } catch (Exception e) {
                ExceptionUtil.dealTimeOutException(e);
            }
            if (commonResult != null && !commonResult.isSuccess()) {
                throw new CjjClientException(ResponseCode.PASSWORD_WRONG_TOO_MANY_ERROR.getCode(), "您输入的验证码不正确，请重试！");
            }
        }
    }

    /**
     * 登录密码尝试次数累加
     *
     * @param userName 用户名
     */
    private void addAndGetPasswdAttemptCount(String userName) {
        try {
            // 累加
            aresPlusFeignClient.addAndGetPasswdAttemptCount(PasswdAttemptValidReq.builder().userName(userName).build());
        } catch (Exception e) {
            ExceptionUtil.dealTimeOutException(e);
        }
    }

    /**
     * 是否需要验证码
     *
     * @param userName userName
     * @return boolean true 是 false 否
     */
    private boolean isNeedValidCode(String userName) {
        try {
            // 验证
            SysLoginValidResp resp = aresPlusFeignClient.validPasswdAttemptCount(PasswdAttemptValidReq.builder().userName(userName).build());
            if (resp == null) {
                return false;
            }
            Boolean isNeedValidCode = resp.getIsNeedValidCode();
            if (isNeedValidCode == null) {
                return false;
            }
            return isNeedValidCode;
        } catch (Exception e) {
            ExceptionUtil.dealTimeOutException(e);
            return false;
        }
    }

    /**
     * 生成验证码
     *
     * @return ValidCodeGenerateResp
     */
    public ValidCodeGenerateResp generateValidCode() {
        // 调用
        return aresPlusFeignClient.generateValidCode();
    }

    /**
     * 获取账号密码临时登录机会次数
     *
     * @param userId 用户Id
     * @return int
     */
    private int getTodayPasswdLoginTemporaryTimes(Long userId) {
        PasswordTemporaryGetReq req = new PasswordTemporaryGetReq();
        req.setUserId(userId);
        PasswordTemporaryGetResp resp = systemBasisFeignClient.getTodayPasswdLoginTemporaryTimes(req);
        if (resp == null) {
            return 0;
        }
        if (resp.getCount() == null) {
            return 0;
        }
        return resp.getCount();
    }

    /**
     * 账号密码临时登录机会更新
     *
     * @param userId   用户Id
     * @param loginWay 登录方式
     */
    private void updatePasswdLoginTemporary(Long userId, String loginWay) {
        try {
            // 账号密码临时登录机会取消
            PasswordTemporaryUpdateReq req = new PasswordTemporaryUpdateReq();
            req.setUserId(userId);
            req.setUsedStatus(LoginWay.FACE_OR_PASSWORD.getCode().equals(loginWay) ? UsedStatus.USED.getCode() : UsedStatus.CANCEL.getCode());
            systemBasisFeignClient.updatePasswdLoginTemporary(req);
        } catch (Exception e) {
            log.error("updatePasswdLoginTemporary error,userId:{}", userId, e);
        }
    }

}
