package cn.fintecher.fplms.service.service.user;

import cn.caijiajia.aresplus.dto.enums.CallServiceType;
import cn.caijiajia.aresplus.dto.req.exam.ExamCheckAndGetReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.aresplus.dto.req.login.PasswdAttemptValidReq;
import cn.caijiajia.aresplus.dto.req.login.PasswordTemporaryAddReq;
import cn.caijiajia.aresplus.dto.req.login.PasswordTemporaryGetReq;
import cn.caijiajia.aresplus.dto.req.login.PasswordTemporaryUpdateReq;
import cn.caijiajia.aresplus.dto.req.valid.ValidCodeReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.exam.ExamCheckAndGetResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeResultResp;
import cn.caijiajia.aresplus.dto.resp.login.PasswordTemporaryGetResp;
import cn.caijiajia.aresplus.dto.resp.login.SysLoginValidResp;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.AresUserFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.callinfrastructure.common.dto.ResultDto;
import cn.caijiajia.callinfrastructure.common.enums.ResponseCodeEnum;
import cn.caijiajia.callinfrastructure.feignclient.DuyanFeignClient;
import cn.caijiajia.collectionbase.enums.AccountStatus;
import cn.caijiajia.collectionbase.enums.CommonTaskResult;
import cn.caijiajia.collectionbase.enums.LoginWay;
import cn.caijiajia.collectionbase.enums.UsedStatus;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.model.BaseEntity;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.model.response.LoginResp;
import cn.fintecher.fplms.common.utils.Md5;
import cn.fintecher.fplms.common.utils.SystemParamKey;
import cn.fintecher.fplms.entity.domain.PlcUserAgentInfo;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.entity.domain.QPlcUserAgentInfo;
import cn.fintecher.fplms.entity.domain.QPlcUserAgentRecord;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.dto.LoginDTO;
import cn.fintecher.fplms.service.model.request.LoginRequest;
import cn.fintecher.fplms.service.model.request.SysFaceLoginReq;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.service.enums.LoginStatus;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.fintecher.fplms.service.utils.ExceptionUtil;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * LoginService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LoginService {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private UserRepository userRepository;
    @Resource
    private UserPasswordLogRepository userPasswordLogRepository;
    @Resource
    private UserService userService;
    @Resource
    private SystemParamService systemParamService;
    @Resource
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;
    @Resource
    private Configs configs;
    @Resource
    private DepartmentService departmentService;
    @Resource
    private TenantService tenantService;
    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private MobileAccountRepository mobileAccountRepository;
    @Resource
    private PlcUserAgentInfoRepository plcUserAgentInfoRepository;
    @Resource
    private DuyanFeignClient duyanFeignClient;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private AresUserFeignClient aresUserFeignClient;

    @Resource
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Autowired
    private SwitchConfigs switchConfigs;
    /**
     * 登陆
     *
     * @param req    req
     * @param ipAddr ip地址
     * @return LoginResp
     */
    public LoginResp login(LoginRequest req, String ipAddr) {
        // 登陆校验
        LoginDTO loginDTO = this.checkBeforeLogin(req, ipAddr);
        User user = loginDTO.getUser();
        // 考试校验
        LoginResp loginResp = this.checkExam(user, req);
        if (loginResp != null) {
            return loginResp;
        }
        // 构造
        UserModel userModel = this.getUserModel(req, user);
        // 写入缓存
        String token = userModel.getToken();
        userService.saveToken(token, userModel, ipAddr);
        // 异步补充：机构相关信息后，再次写入缓存
        CompletableFuture.runAsync(() -> {
            StopWatch stopWatch = new StopWatch();
            log.info("async set userModel start,userId:{}", userModel.getUserId());
            stopWatch.start();
            // 机构信息
            this.getDeptAndUserIntoModel(userModel);
            userService.updateUserModelCache(userModel);
            // 登录之后
            this.doAfterLoginSuc(loginDTO);
            stopWatch.stop();
            log.info("async set userModel end,userId:{},time:{}", userModel.getUserId(), stopWatch.getTotalTimeMillis());
        });
        // 响应
        loginResp = new LoginResp();
        BeanUtils.copyProperties(userModel, loginResp);
        return loginResp;
    }

    /**
     * 考试校验
     *
     * @param user 用户
     * @param req  req
     * @return LoginResp
     */
    private LoginResp checkExam(User user, LoginRequest req) {
        Long userId = user.getId();
        String accountStatus = user.getAccountStatus();
        // 账号状态是否被锁定
        boolean isLocked = AccountStatus.LOCKED.getCode().equals(accountStatus);
        // 获取考试
        ExamCheckAndGetResp examCheckAndGetResp = this.getExamCheckAndGetResp(userId, isLocked);
        if (examCheckAndGetResp == null) {
            // 不存在待考任务
            // 账号是否锁定
            if (AccountStatus.LOCKED.getCode().equals(accountStatus)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.ACCOUNT_LOCK_ERROR_MSG);
            }
            return null;
        }
        String examToken = examCheckAndGetResp.getExamToken();
        if (StringUtils.isBlank(examToken)) {
            // 不存在待考任务
            // 账号是否锁定
            if (AccountStatus.LOCKED.getCode().equals(accountStatus)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.ACCOUNT_LOCK_ERROR_MSG);
            }
            return null;
        }
        String examName = examCheckAndGetResp.getExamName();
        String loginWay = req.getLoginWay();
        String skipExam = req.getSkipExam();
        // 是否存在待考任务
        if (StringUtils.isBlank(examToken)) {
            // 不存在待考任务
            // 账号是否锁定
            if (AccountStatus.LOCKED.getCode().equals(accountStatus)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.ACCOUNT_LOCK_ERROR_MSG);
            }
            return null;
        }
        // 存在待考任务
        // 是否跳过考试
        if (cn.caijiajia.collectionbase.enums.CommonFlag.YES.getCodeStringValue().equals(skipExam)
                && !AccountStatus.LOCKED.getCode().equals(accountStatus)) {
            // 账号非锁止时，允许跳过考试
            return null;
        }
        // 是否强制提示使用人脸登录
        boolean isForceUseFaceLoginWhenWaitExam = this.isForceUseFaceLoginWhenWaitExam();
        if (isForceUseFaceLoginWhenWaitExam && !LoginWay.FACE.getCode().equals(loginWay)) {
            throw new CjjClientException(ErrorResponseConstant.FORCE_USE_FACE_LOGIN_WHEN_WAIT_EXAM_CODE, ErrorResponseConstant.FORCE_USE_FACE_LOGIN_WHEN_WAIT_EXAM_MSG);
        }
        // 返回考试信息
        LoginResp loginResp = new LoginResp();
        loginResp.setAccountStatus(accountStatus);
        loginResp.setExamToken(examToken);
        loginResp.setExamName(examName);
        return loginResp;
    }

    /**
     * 检查并且获取考试
     *
     * @param userId   用户id
     * @param isLocked 是否锁住
     * @return ExamCheckAndGetResp
     */
    private ExamCheckAndGetResp getExamCheckAndGetResp(Long userId, boolean isLocked) {
        try {
            // 获取考试信息
            ExamCheckAndGetReq examCheckAndGetReq = new ExamCheckAndGetReq();
            examCheckAndGetReq.setUserId(userId);
            examCheckAndGetReq.setIsLocked(isLocked);
            CommonResult<ExamCheckAndGetResp> examCheckAndGetRespCommonResult = aresUserFeignClient.checkAndGetExam(examCheckAndGetReq);
            if (examCheckAndGetRespCommonResult == null) {
                return null;
            }
            return examCheckAndGetRespCommonResult.getData();
        } catch (Exception e) {
            log.error("checkAndGetExam:{}", userId, e);
            return null;
        }
    }

    /**
     * 是否强制使用人脸登录
     *
     * @return boolean
     */
    private boolean isForceUseFaceLoginWhenWaitExam() {
        String paramValue = systemParamRepository.getSystemParamByParamCode(cn.caijiajia.collectionbase.common.SystemParamKey.ACCOUNT_LOCK_FORCE_FACE_LOGIN);
        return cn.caijiajia.collectionbase.enums.CommonFlag.YES.getCodeStringValue().equals(paramValue);
    }

    /**
     * 登录成功之后
     *
     * @param loginDTO loginDTO
     */
    private void doAfterLoginSuc(LoginDTO loginDTO) {
        String loginWay = loginDTO.getLoginWay();
        User user = loginDTO.getUser();
        Long userId = user.getId();
        String userName = user.getUserName();
        RemarkTypeEnum remarkTypeEnum = loginDTO.getRemarkTypeEnum();
        Long faceRecognizeResultId = loginDTO.getFaceRecognizeResultId();
        String ipAddr = loginDTO.getIpAddr();
        // 是否人脸登录
        if (LoginWay.FACE.getCode().equals(loginWay)) {
            // 人脸
            // 记录日志
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.SUC.getCode(), "人脸比对id:" + faceRecognizeResultId, String.valueOf(faceRecognizeResultId));
            // 账号密码临时登录机会更新
            this.updatePasswdLoginTemporary(userId, UsedStatus.CANCEL.getCode());
            return;
        }
        // 账密登录
        // 记录日志
        userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.SUC.getCode(), "");
        // 账号密码临时登录机会更新
        this.updatePasswdLoginTemporary(userId, UsedStatus.USED.getCode());
    }

    /**
     * 获取登陆信息
     *
     * @param req  req
     * @param user 用户
     * @return UserModel
     */
    private UserModel getUserModel(LoginRequest req, User user) {
        UserModel userModel = userService.copyUserToModel(user);
        userModel.setUid(user.getUserUid());
        Set<Long> roleIds = user.getRoles().stream()
                .filter(role -> CommonState.ENABLED.equals(role.getRoleStatus()))
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        userModel.setRoleIds(roleIds);
        userModel.setIsOpenPaste(configs.getIsOpenPaste());
        userModel.setToken(UUID.randomUUID().toString());
        // 密码到期天数
        userModel.setPasswordOverdueDay(this.getPasswordOverdueDay(user, userModel.getCompanyCode()));
        // 话务
        this.setUserAgent(user, userModel);
        // 工作手机号 - 支持双卡双待
        MobileAccount mobileAccount = mobileAccountRepository.findmobileAccountByStaffUserName(userModel.getUserName());
        if (mobileAccount != null) {
            int currentSimSlot = WorkPhoneUtils.resolveCurrentSimSlot(mobileAccount.getCurrentSimSlot());
            userModel.setCurrentSimSlot(currentSimSlot);
            userModel.setSim1Phone(mobileAccount.getMobileNumber());
            userModel.setSim2Phone(mobileAccount.getMobileNumber2());
            String currentSimPhone = WorkPhoneUtils.getSimPhoneBySlot(mobileAccount, currentSimSlot);
            userModel.setCurrentSimPhone(currentSimPhone);
            userModel.setWorkPhoneNumber(currentSimPhone);
        } else {
            userModel.setWorkPhoneNumber(null);
            userModel.setCurrentSimSlot(null);
            userModel.setSim1Phone(null);
            userModel.setSim2Phone(null);
            userModel.setCurrentSimPhone(null);
        }
        // 租户
        tenantService.setTenant(req, userModel);
        // 坐席辅助
        userService.setCallAssistInfo(userModel);
        return userModel;
    }

    /**
     * 设置话务
     *
     * @param user      user
     * @param userModel userModel
     */
    private void setUserAgent(User user, UserModel userModel) {
        // 优先度言
        Optional<PlcUserAgentInfo> userAgentInfo = plcUserAgentInfoRepository.findOne(QPlcUserAgentInfo.plcUserAgentInfo.userId.eq(user.getId())
                .and(QPlcUserAgentInfo.plcUserAgentInfo.deleteStatus.eq(CommonFlag.NO.getCode())));
        if (userAgentInfo.isPresent()) {
            PlcUserAgentInfo plcUserAgentInfo = userAgentInfo.get();
            this.setDuYanAgentInfo(plcUserAgentInfo, userModel);
            return;
        }
        // 然后自研呼叫中心
        Optional<PlcHeccAccountLog> plcHeccAccountOptional = plcHeccAccountLogRepository.findOne(QPlcHeccAccountLog.plcHeccAccountLog.userId.eq(user.getId())
                .and(QPlcHeccAccountLog.plcHeccAccountLog.deleteStatus.eq(String.valueOf(CommonFlag.NO.getCode()))));
        if (plcHeccAccountOptional.isPresent()) {
            PlcHeccAccountLog plcHeccAccountLog = plcHeccAccountOptional.get();
            userModel.setAgentId(plcHeccAccountLog.getAgentId());
            userModel.setAgentExt(plcHeccAccountLog.getAgentExt());
            userModel.setAgentType(CallServiceType.HECC.getCode());
            return;
        }
        // 其次亿讯
        Optional<PlcUserAgentRecord> plcUserAgentRecordOptional = plcUserAgentRecordRepository.findOne(QPlcUserAgentRecord.plcUserAgentRecord.userId.eq(user.getId())
                .and(QPlcUserAgentRecord.plcUserAgentRecord.deleteStatus.eq(String.valueOf(CommonFlag.NO.getCode()))));
        if (plcUserAgentRecordOptional.isPresent()) {
            PlcUserAgentRecord plcUserAgentRecord = plcUserAgentRecordOptional.get();
            // 坐席工号
            userModel.setAgentId(plcUserAgentRecord.getAgentId());
            // 坐席分机
            userModel.setAgentExt(plcUserAgentRecord.getAgentExt());
            if("open".equals(configs.getAresGenesysType())){
                userModel.setAgentType(CallServiceType.GENESYS.getCode());
            }

        }
    }

    /**
     * 设置度言账号
     *
     * @param plcUserAgentInfo plcUserAgentInfo
     * @param userModel        userModel
     */
    private void setDuYanAgentInfo(PlcUserAgentInfo plcUserAgentInfo, UserModel userModel) {
        try {
            AgentInfo agentInfo = new AgentInfo();
            DuYanInfo duYanInfo = new DuYanInfo();
            String apiKey = configs.getAresDuyanApiKey();
            duYanInfo.setAccountId(plcUserAgentInfo.getAccountId());
            duYanInfo.setConfig(configs.getAresDuyanConfigs());
            agentInfo.setDuyan(duYanInfo);
            userModel.setAgentInfo(agentInfo);
            userModel.setAgentType(CallServiceType.DUYAN.getCode());
            ResultDto<?> resultDto = duyanFeignClient.queryTokenByAccountId(plcUserAgentInfo.getAccountId(), apiKey);
            if (ResponseCodeEnum.RESPONSE_CODE_SUCCESS.getCode().equals(resultDto.getCode())) {
                JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(resultDto.getData()));
                duYanInfo.setToken(jsonObject.getString("token"));
                return;
            }
            log.error("获取度言token失败,userName:{},DuYanTokenResp:{}", userModel.getUserName(), resultDto);
        } catch (Exception e) {
            log.error("获取度言token失败,userName:{}", userModel.getUserName(), e);
        }
    }

    /**
     * 获取密码到期天数
     *
     * @param user        user
     * @param companyCode 公司Code
     * @return String
     */
    public String getPasswordOverdueDay(User user, String companyCode) {
        String mD5Encode = Md5.mD5Encode(Md5.mD5Encode(systemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, companyCode)));
        if (mD5Encode.equals(user.getPassword())) {
            // 如果是初始化密码，则强制修改
            return "0";
        }
        Date lastPasswordUpdateDate = userPasswordLogRepository.getMaxDateByUserId(user.getId());
        if (lastPasswordUpdateDate == null) {
            return "0";
        }
        String passwordOverdue = systemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null);
        Date passwordOverdueDate = DateUtils.addMonths(lastPasswordUpdateDate, Integer.parseInt(passwordOverdue));
        long leftDay = (passwordOverdueDate.getTime() - System.currentTimeMillis()) / (24 * 60 * 60 * 1000);
        if (leftDay > 14) {
            return null;
        }
        if (leftDay < 0) {
            leftDay = 0;
        }
        return String.valueOf(leftDay);
    }

    /**
     * 获取机构用户
     *
     * @param userModel userModel
     */
    public void getDeptAndUserIntoModel(UserModel userModel) {
        String userName = userModel.getUserName();
        List<DepartmentVo> departmentVoList = departmentService.queryAllDepartmentVos();
        if (CollectionUtils.isEmpty(departmentVoList)) {
            log.error("async get dept auth error,userName:{}", userName);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.COMMON_BUSY_OPERATION_MSG);
        }
        // 父级机构、子级机构Map
        Map<Long, List<Long>> parentIdAndChildrenMap = departmentService.getParentIdAndChildrenMap(departmentVoList);
        // 当前所在机构，获取所有子级机构
        Set<Long> currentDeptAndChildrenSet = departmentService.getCurrentAndChildDeptId(parentIdAndChildrenMap, userModel.getDeptId());
        userModel.setDeptIds(new ArrayList<>(currentDeptAndChildrenSet));
        // 机构负责人的机构，获取所有子级机构
        Set<Long> ownCurrentDeptAndChildrenSet = new HashSet<>();
        List<Long> ownerDeptIdList = departmentService.getOwnerDepartment(departmentVoList, userName);
        if (CollectionUtils.isNotEmpty(ownerDeptIdList)) {
            ownerDeptIdList.forEach(deptId -> {
                Set<Long> ownDeptChildSet = departmentService.getCurrentAndChildDeptId(parentIdAndChildrenMap, deptId);
                ownCurrentDeptAndChildrenSet.addAll(ownDeptChildSet);
            });
        }
        if (CommonFlag.YES.getCode().equals(userModel.getIsAdmin())) {
            ownCurrentDeptAndChildrenSet.addAll(currentDeptAndChildrenSet);
        }
        userModel.setDataAuthDeptIds(new ArrayList<>(ownCurrentDeptAndChildrenSet));
        if (CollectionUtils.isEmpty(ownCurrentDeptAndChildrenSet)) {
            userModel.setDeptAllUserId(Collections.singletonList(userModel.getUserId()));
        } else {
            userModel.setDeptAllUserId(userRepository.findAllUsers(ownCurrentDeptAndChildrenSet));
        }
        // 数据权限类型
        userModel.setDataAuth(userRoleDataAuthService.getDataAuth(userModel.getRoleIds()));
    }

    /**
     * 登录校验
     *
     * @param req req
     * @return LoginDTO
     */
    private LoginDTO checkBeforeLogin(LoginRequest req, String ipAddr) {
        String loginWay = req.getLoginWay();
        // 是否人脸登录
        if (LoginWay.FACE.getCode().equals(loginWay)) {
            // 人脸
            return this.checkForFaceLogin(req, ipAddr);
        }
        // 账密登录
        return this.checkForPasswordLogin(req, ipAddr);
    }

    /**
     * 登录校验-人脸
     *
     * @param req    req
     * @param ipAddr ipAddr
     * @return LoginDTO
     */
    private LoginDTO checkForFaceLogin(LoginRequest req, String ipAddr) {
        // 参数必填
        SysFaceLoginReq sysFaceLoginReq = req.getFaceLogin();
        if (sysFaceLoginReq == null || StringUtils.isBlank(sysFaceLoginReq.getOrderNo())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸请求信息必传，请检查后重试！");
        }
        RemarkTypeEnum remarkTypeEnum = RemarkTypeEnum.FACE_LOGIN;
        // 组装请求
        FaceRecognizeResultReq faceRecognizeResultReq = new FaceRecognizeResultReq();
        faceRecognizeResultReq.setCode(sysFaceLoginReq.getCode());
        faceRecognizeResultReq.setOrderNo(sysFaceLoginReq.getOrderNo());
        faceRecognizeResultReq.setH5faceId(sysFaceLoginReq.getH5faceId());
        faceRecognizeResultReq.setNewSign(sysFaceLoginReq.getNewSign());
        // 获取人脸识别结果
        FaceRecognizeResultResp faceRecognizeResultResp = systemBasisFeignClient.getFaceRecognizeResult(faceRecognizeResultReq);
        if (faceRecognizeResultResp == null || faceRecognizeResultResp.getId() == null) {
            userService.saveSystemLoginLog(remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "获取人脸识别结果失败，请检查后重试");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "获取人脸识别结果失败，请检查后重试！");
        }
        Long faceRecognizeResultId = faceRecognizeResultResp.getId();
        String field = faceRecognizeResultId.toString();
        // 是否认证成功
        String result = faceRecognizeResultResp.getResult();
        // 用户Id
        Long userId = faceRecognizeResultResp.getUserId();
        // 用户名
        String userName = faceRecognizeResultResp.getUserName();
        if (!CommonTaskResult.SUCCESS.getCode().equals(result)) {
            // 尝试发放人脸登录连续失败场景下的临时账号密码登录机会
            PasswordTemporaryAddReq passwordTemporaryAddReq = new PasswordTemporaryAddReq();
            passwordTemporaryAddReq.setUserId(userId);
            passwordTemporaryAddReq.setUserName(userName);
            systemBasisFeignClient.addPasswdLoginTemporary(passwordTemporaryAddReq);
            // 提示用户
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "人脸比对不通过,比对id:" + faceRecognizeResultId, field);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "人脸比对不通过！");
        }
        // 查询用户
        Optional<User> userOptional = userRepository.findOne(QUser.user.id.eq(userId));
        if (!userOptional.isPresent()) {
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "帐号不存在", field);
            throw new CjjClientException(ErrorResponseConstant.LOGIN_USER_NAME_ERROR_CODE, ErrorResponseConstant.LOGIN_USER_NAME_ERROR_MSG);
        }
        User user = userOptional.get();
        // 通用校验
        this.commonCheckBeforeLogin(user, ipAddr, remarkTypeEnum, field);
        // 返回
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setLoginWay(req.getLoginWay());
        loginDTO.setUser(user);
        loginDTO.setRemarkTypeEnum(remarkTypeEnum);
        loginDTO.setFaceRecognizeResultId(faceRecognizeResultId);
        loginDTO.setIpAddr(ipAddr);
        return loginDTO;
    }

    /**
     * 登录校验-账号密码
     *
     * @param req    req
     * @param ipAddr ipAddr
     * @return User
     */
    private LoginDTO checkForPasswordLogin(LoginRequest req, String ipAddr) {
        String userName = req.getUserName();
        String password = req.getPassword();
        if (StringUtils.isBlank(userName) || StringUtils.isBlank(password)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户名或密码必传，请检查后重试！");
        }
        RemarkTypeEnum remarkTypeEnum = RemarkTypeEnum.PASSWORD_LOGIN;
        // 验证验证码
        this.validCodeIfExists(req, ipAddr, remarkTypeEnum);
        // 账号是否存在
        Optional<User> userOptional = userRepository.findOne(QUser.user.userName.eq(userName));
        if (!userOptional.isPresent()) {
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "帐号不存在");
            throw new CjjClientException(ErrorResponseConstant.LOGIN_USER_NAME_ERROR_CODE, ErrorResponseConstant.LOGIN_USER_NAME_ERROR_MSG);
        }
        User user = userOptional.get();
        // 是否支持此登录方式
        Long userId = user.getId();
        int passwdLoginTemporaryTimes = this.getTodayPasswdLoginTemporaryTimes(userId);
        String loginWay = user.getLoginWay();
        if (!LoginWay.FACE_OR_PASSWORD.getCode().equals(loginWay) && passwdLoginTemporaryTimes == 0) {
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "登录方式不支持");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户名错误或不支持密码登录！");
        }
        // 密码校验
        if (StringUtils.isBlank(user.getPassword())) {
            throw new CjjClientException(ErrorResponseConstant.LOGIN_USER_PASSWORD_NOT_EXIST_CODE,
                    ErrorResponseConstant.LOGIN_USER_PASSWORD_NOT_EXIST_MSG);
        }
        String passwordMd5 = Md5.mD5Encode(req.getPassword());
        if (!StringUtils.equals(passwordMd5, user.getPassword())) {
            // 密码不正确
            this.addAndGetPasswdAttemptCount(userName);
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "帐号或密码错误");
            // 是否需要验证码
            if (this.isNeedValidCode(userName)) {
                throw new CjjClientException(ErrorResponseConstant.PASSWORD_WRONG_TOO_MANY_CODE,
                        ErrorResponseConstant.LOGIN_USER_PASSWORD_ERROR_MSG);
            }
            throw new CjjClientException(ErrorResponseConstant.LOGIN_USER_PASSWORD_ERROR_CODE,
                    ErrorResponseConstant.LOGIN_USER_PASSWORD_ERROR_MSG);
        }
        // 通用校验
        this.commonCheckBeforeLogin(user, ipAddr, remarkTypeEnum, null);
        // 登录校验成功，删除密码尝试次数
        CompletableFuture.runAsync(() -> aresPlusFeignClient.deletePasswdAttemptCount(PasswdAttemptValidReq.builder().userName(userName).build()));
        // 返回
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setLoginWay(req.getLoginWay());
        loginDTO.setUser(user);
        loginDTO.setRemarkTypeEnum(remarkTypeEnum);
        loginDTO.setIpAddr(ipAddr);
        return loginDTO;
    }

    /**
     * 登录通用校验
     *
     * @param user           user
     * @param ipAddr         ipAddr
     * @param remarkTypeEnum remarkTypeEnum
     * @param field          field
     */
    private void commonCheckBeforeLogin(User user, String ipAddr, RemarkTypeEnum remarkTypeEnum, String field) {
        String userName = user.getUserName();
        // 离职校验
        if (ProfessionalStatus.DIMISSION.equals(user.getUserStatus())) {
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "用户离职", field);
            throw new CjjClientException(ErrorResponseConstant.LOGIN_USER_DISABLED_CODE,
                    ErrorResponseConstant.LOGIN_USER_DISABLED_MSG);
        }
        // 角色校验
        if (CollectionUtils.isEmpty(user.getRoles())) {
            userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "此用户没有设置角色", field);
            throw new CjjClientException(ErrorResponseConstant.LOGIN_USER_ROLE_NOT_EXIST_CODE, ErrorResponseConstant.LOGIN_USER_ROLE_NOT_EXIST_MSG);
        }
    }

    /**
     * 验证验证码
     *
     * @param req            req
     * @param ipAddr         ipAddr
     * @param remarkTypeEnum remarkTypeEnum
     */
    private void validCodeIfExists(LoginRequest req, String ipAddr, RemarkTypeEnum remarkTypeEnum) {
        String userName = req.getUserName();
        String codeId = req.getCodeId();
        String code = req.getCode();
        boolean isCodeInclude = StringUtils.isNotBlank(codeId) && StringUtils.isNotBlank(code);
        // 页面已经进入验证码模式 || 是否需验证码
        if (isCodeInclude || this.isNeedValidCode(userName)) {
            // 验证验证码
            if (StringUtils.isBlank(codeId) || StringUtils.isBlank(code)) {
                throw new CjjClientException(ErrorResponseConstant.PASSWORD_WRONG_TOO_MANY_CODE,
                        ErrorResponseConstant.PASSWORD_WRONG_TOO_MANY_SMG);
            }
            ValidCodeReq validCodeReq = new ValidCodeReq();
            validCodeReq.setCodeId(codeId);
            validCodeReq.setCode(code);
            CommonResult<?> commonResult = null;
            try {
                commonResult = aresPlusFeignClient.validCode(validCodeReq);
            } catch (Exception e) {
                ExceptionUtil.dealFeignClientExceptionLog(e, "valid code error,userName:{}", userName);
            }
            if (commonResult != null && !commonResult.isSuccess()) {
                userService.saveSystemLoginLog(userName, remarkTypeEnum.getDesc(), ipAddr, LoginStatus.FAIL.getCode(), "验证码不正确");
                throw new CjjClientException(ErrorResponseConstant.PASSWORD_WRONG_TOO_MANY_CODE, "您输入的验证码不正确，请重试！");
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
            aresPlusFeignClient.addAndGetPasswdAttemptCount(PasswdAttemptValidReq.builder().userName(userName).build());
        } catch (Exception e) {
            ExceptionUtil.dealFeignClientExceptionLog(e, "add PasswdAttemptCount error,userName:{}", userName);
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
            ExceptionUtil.dealFeignClientExceptionLog(e, "valid PasswdAttemptCount error,userName:{}", userName);
            return false;
        }
    }

    /**
     * 生成验证码
     *
     * @return ValidCodeGenerateResp
     */
    public ValidCodeGenerateResp generateValidCode() {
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
     * @param userId     用户Id
     * @param usedStatus 使用状态
     */
    private void updatePasswdLoginTemporary(Long userId, String usedStatus) {
        try {
            // 账号密码临时登录机会取消
            PasswordTemporaryUpdateReq req = new PasswordTemporaryUpdateReq();
            req.setUserId(userId);
            req.setUsedStatus(usedStatus);
            systemBasisFeignClient.updatePasswdLoginTemporary(req);
        } catch (Exception e) {
            log.error("updatePasswdLoginTemporary error,userId:{}", userId, e);
        }
    }

}
