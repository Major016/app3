package cn.caijiajia.aresplus.application.service.login;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.login.PlcPasswordLoginTemporaryRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.config.LoginConfig;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.req.login.*;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeCheckResp;
import cn.caijiajia.aresplus.dto.resp.login.LoginCheckResp;
import cn.caijiajia.aresplus.dto.resp.login.PasswordTemporaryGetResp;
import cn.caijiajia.aresplus.dto.resp.login.SysLoginValidResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcFaceRecognizeRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcFaceRecognizeRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.collectionbase.enums.CommonTaskResult;
import cn.caijiajia.collectionbase.enums.FaceScene;
import cn.caijiajia.collectionbase.enums.LoginWay;
import cn.caijiajia.collectionbase.enums.PasswdLoginTemporaryReason;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * LoginService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LoginService {
    @Resource
    private Configs configs;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcFaceRecognizeRecordMapper plcFaceRecognizeRecordMapper;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private PlcPasswordLoginTemporaryRepository plcPasswordLoginTemporaryRepository;
    @Resource
    private FaceRecognizeService faceRecognizeService;

    /**
     * 登录预校验
     *
     * @param req req
     * @return CommonResult<LoginCheckResp>
     */
    public CommonResult<LoginCheckResp> loginCheck(LoginCheckReq req) {
        String userName = req.getUserName();
        PlcUser plcUser = plcUserMapper.findByUserName(userName);
        if (plcUser == null) {
            // 用户名不存在
            return CommonResultUtil.fail(ErrorResponseConstant.LOGIN_USER_NAME_ERROR_CODE, ErrorResponseConstant.LOGIN_USER_NAME_ERROR_MSG);
        }
        String loginWay = plcUser.getLoginWay();
        if (StringUtils.isBlank(loginWay)) {
            // 登录方式未配置
            return CommonResultUtil.fail(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.LOGIN_USER_NAME_ERROR_MSG);
        }
        Long userId = plcUser.getId();
        LoginCheckResp resp = new LoginCheckResp();
        // 登录方式
        resp.setLoginWay(loginWay);
        // 是否仅人脸
        if (LoginWay.FACE.getCode().equals(loginWay)) {
            // 仅人脸
            // 统计今日是否还有临时账号密码登录次数
            int count = plcPasswordLoginTemporaryRepository.getTodayPasswdLoginTemporaryTimes(userId);
            if (count > 0) {
                // 人脸或账号密码登录
                loginWay = LoginWay.FACE_OR_PASSWORD.getCode();
                resp.setLoginWay(loginWay);
            } else {
                // 人脸预校验相关数据
                CommonResult<FaceRecognizeCheckResp> commonResult = faceRecognizeService.faceRecognizeCheck(plcUser);
                if (commonResult.getData() == null) {
                    return CommonResultUtil.fail(commonResult.getCode(), commonResult.getMsg());
                }
                FaceRecognizeCheckResp faceRecognizeCheckResp = commonResult.getData();
                resp.setRealName(faceRecognizeCheckResp.getRealName());
                resp.setContractSign(faceRecognizeCheckResp.getContractSign());
                resp.setHasEffectiveFacePhoto(faceRecognizeCheckResp.getHasEffectiveFacePhoto());
            }
        }
        return CommonResultUtil.success(resp);
    }

    /**
     * 获取账号密码临时登录机会次数
     *
     * @param req req
     * @return PasswordTemporaryGetResp
     */
    public PasswordTemporaryGetResp getTodayPasswdLoginTemporaryTimes(PasswordTemporaryGetReq req) {
        Long userId = req.getUserId();
        // 统计今日是否还有临时账号密码登录次数
        int count = plcPasswordLoginTemporaryRepository.getTodayPasswdLoginTemporaryTimes(userId);
        // 返回
        PasswordTemporaryGetResp resp = new PasswordTemporaryGetResp();
        resp.setCount(count);
        return resp;
    }

    /**
     * 尝试发放人脸登录连续失败场景下的临时账号密码登录机会
     *
     * @param req req
     */
    public void tryAddPasswdLoginTemporary(PasswordTemporaryAddReq req) {
        Long userId = req.getUserId();
        String userName = req.getUserName();
        // 仅可使用人脸登录方式的场景下，可发放
        String loginWay = plcUserMapper.selectLoginWayByUserName(userName);
        if (!LoginWay.FACE.getCode().equals(loginWay)) {
            return;
        }
        // 临时密码登录-人脸登录连续失败次数配置
        int failTimes = systemParamRepository.getTemporaryPasswordFaceLoginFailCount();
        // 获取最近指定次数的登录场景人脸识别记录
        Date startTime = DateUtils.getTimeAtStartOfDay(new Date());
        List<PlcFaceRecognizeRecord> plcFaceRecognizeRecordList = plcFaceRecognizeRecordMapper.selectLimitSizeByUserIdAndScene(userId,
                FaceScene.LOGIN.getCode(), startTime, failTimes);
        // 最近指定次数的人脸登录识别记录，是否均失败（即识别失败且有人脸照片返回）
        boolean isAllFail = failTimes == plcFaceRecognizeRecordList.size() && plcFaceRecognizeRecordList.stream()
                .allMatch(plcFaceRecognizeRecord -> CommonTaskResult.FAIL.getCode().equals(plcFaceRecognizeRecord.getResult())
                        && StringUtils.isNotBlank(plcFaceRecognizeRecord.getReturnPhotoPath()));
        if (isAllFail) {
            log.info("send password login temporary,userId:{},userName:{}", userId, userName);
            plcPasswordLoginTemporaryRepository.addTodayPasswdLoginTemporary(userId, userName, PasswdLoginTemporaryReason.FACE_LOGIN_FAIL.getCode());
        }
    }

    /**
     * 账号密码临时登录机会取消
     *
     * @param req req
     */
    public void updatePasswdLoginTemporary(PasswordTemporaryUpdateReq req) {
        Long userId = req.getUserId();
        String usedStatus = req.getUsedStatus();
        int row = plcPasswordLoginTemporaryRepository.updatePasswdLoginTemporary(userId, usedStatus);
        log.info("cancel password login temporary,userId:{},row:{}", userId, row);
    }

    /**
     * 登录密码尝试次数验证
     *
     * @param req req
     * @return SysLoginValidResp
     */
    public SysLoginValidResp validPasswdAttemptCount(PasswdAttemptValidReq req) {
        String userName = req.getUserName();
        long passwdAttemptCount = this.getPasswdAttemptCount(userName);
        LoginConfig loginConfig = configs.getLoginConfig();
        boolean isOverPasswdAttemptCount = passwdAttemptCount >= loginConfig.getPasswdAttemptMaximum();
        return SysLoginValidResp.builder()
                .isNeedValidCode(isOverPasswdAttemptCount)
                .build();
    }

    /**
     * 累加用户登录密码失败次数
     *
     * @param req req
     * @return long
     */
    public long addAndGetPasswdAttemptCount(PasswdAttemptValidReq req) {
        String userName = req.getUserName();
        String key = RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getCode() + userName;
        Long value = jacksonObjectRedisTemplate.opsForValue().increment(key, 1L);
        jacksonObjectRedisTemplate.expire(key, RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getExpire(), RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getTimeUnit());
        return Optional.ofNullable(value).orElse(0L);
    }

    /**
     * 删除用户登录密码失败次数
     *
     * @param req req
     */
    public void deletePasswdAttemptCount(PasswdAttemptValidReq req) {
        String userName = req.getUserName();
        jacksonObjectRedisTemplate.delete(RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getCode() + userName);
    }

    /**
     * 累加用户登录密码失败次数
     *
     * @param userName userName
     * @return long
     */
    private long getPasswdAttemptCount(String userName) {
        String key = RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getCode() + userName;
        Object obj = jacksonObjectRedisTemplate.opsForValue().get(key);
        if (obj == null) {
            return 0;
        }
        jacksonObjectRedisTemplate.expire(key, RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getExpire(), RedisCacheKey.USER_NAME_PASSWD_WRONG_COUNT.getTimeUnit());
        return Long.parseLong(obj.toString());
    }

}
