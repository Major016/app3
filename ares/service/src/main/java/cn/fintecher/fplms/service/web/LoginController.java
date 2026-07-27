package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeCheckReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeUrlGetReq;
import cn.caijiajia.aresplus.dto.req.login.LoginCheckReq;
import cn.caijiajia.aresplus.dto.req.system.UserModifyRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.face.FaceAgreementGetResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeCheckResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeUrlGetResp;
import cn.caijiajia.aresplus.dto.resp.login.LoginCheckResp;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.FaceScene;
import cn.caijiajia.collectionbase.enums.FaceSystem;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ResourceType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.LoginResp;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.managentment.Resource;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.AssistCreateSessionRequest;
import cn.fintecher.fplms.service.model.request.LoginLogRequest;
import cn.fintecher.fplms.service.model.request.LoginRequest;
import cn.fintecher.fplms.service.model.response.MenuResourceResponse;
import cn.fintecher.fplms.service.model.response.ResourceResponse;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.SystemLoginLogRepository;
import cn.fintecher.fplms.service.service.UserService;
import cn.fintecher.fplms.service.utils.WorkPhoneUtils;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.service.user.LoginService;
import cn.fintecher.fplms.service.utils.AddressUtils;
import com.google.common.reflect.TypeToken;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:25
 * @Description:
 */
@RestController
@RequestMapping("/api/loginController")
@Api(value = "登录操作管理")
public class LoginController {
    @Autowired
    private UserService userService;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Autowired
    SystemLoginLogRepository systemLoginLogRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private LoginService loginService;
    @Autowired
    private MobileAccountRepository mobileAccountRepository;
    @javax.annotation.Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @javax.annotation.Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 登录预校验
     *
     * @param req req
     * @return SysFaceLoginCheckResp
     */
    @ApiOperation(value = "登录预校验", notes = "登录预校验")
    @PostMapping("/login/check")
    public CommonResult<LoginCheckResp> loginCheck(@Valid @RequestBody LoginCheckReq req) {
        return systemBasisFeignClient.loginCheck(req);
    }

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return SysFaceLoginCheckResp
     */
    @ApiOperation(value = "人脸识别预校验", notes = "人脸识别预校验")
    @PostMapping("/face/recognize/check")
    public CommonResult<FaceRecognizeCheckResp> faceRecognizeCheck(@Valid @RequestBody FaceRecognizeCheckReq req) {
        return systemBasisFeignClient.faceRecognizeCheckV2(req);
    }

    /**
     * 查询人脸授权协议
     *
     * @return CommonResp<String>
     */
    @ApiOperation(value = "查询人脸授权协议", notes = "查询人脸授权协议")
    @GetMapping("/face/recognize/agreement")
    public CommonResult<FaceAgreementGetResp> getFaceRecognizeAgreement() {
        return CommonResultUtil.success(systemBasisFeignClient.getFaceRecognizeAgreement());
    }

    /**
     * 获取人脸识别发起Url
     *
     * @return CommonResp<String>
     */
    @ApiOperation(value = "获取人脸识别发起Url", notes = "获取人脸识别发起Url")
    @PostMapping("/face/recognize/url")
    public CommonResult<FaceRecognizeUrlGetResp> getFaceRecognizeUrl(@Valid @RequestBody FaceRecognizeUrlGetReq req) {
        // 场景
        req.setScene(FaceScene.LOGIN.getCode());
        // 系统
        req.setSystem(FaceSystem.ARES.getCode());
        return CommonResultUtil.success(systemBasisFeignClient.getFaceRecognizeUrl(req));
    }

    @ApiOperation(value = "用户登录", notes = "用户登录")
    @PostMapping(value = "/login")
    public LoginResp login(@Valid @RequestBody LoginRequest req, HttpServletRequest request) {
        String ipAddr = AddressUtils.getIpAddr(request);
        return loginService.login(req, ipAddr);
    }

    /**
     * AddressUtils.getIpAddr(request);
     * @param request
     * @return
     */
    @ApiOperation(value = "登出方法", notes = "登出方法")
    @PostMapping(value = "/logOut")
    public ResponseEntity<MenuResourceResponse>  logOut( HttpServletRequest request) {
        String ipAddr = AddressUtils.getIpAddr(request);
        String accessToken = request.getHeader("X-UserToken");
        String userId = (String) jacksonObjectRedisTemplate.opsForValue().get(Constants.USER_ID_REDIS + accessToken);
        UserModel userModel  = (UserModel) jacksonObjectRedisTemplate.opsForValue().get(Constants.USER_ENTITY_REDIS + userId);
        jacksonObjectRedisTemplate.delete(Constants.USER_TOKEN_REDIS + userModel.getUserId());
        jacksonObjectRedisTemplate.delete(Constants.USER_ID_REDIS + accessToken);
        jacksonObjectRedisTemplate.delete(Constants.USER_RESOURCE_REDIS + userModel.getUserId());
        jacksonObjectRedisTemplate.delete(Constants.USER_ENTITY_REDIS + userModel.getUserId());
        jacksonObjectRedisTemplate.opsForSet().remove(Constants.USER_LOGIN_SET, userModel.getUserId());
        Map<String, String> map = (Map<String, String>) jacksonObjectRedisTemplate.opsForHash().get(Constants.USER_NOTICE_REDIS,  String.valueOf(userModel.getUserId()));
        if(null != map){
            map.put("onLine","false");
        }
        jacksonObjectRedisTemplate.opsForHash().put(Constants.USER_NOTICE_REDIS, String.valueOf(userModel.getUserId()), map);
        userService.saveSystemLoginLog(userModel,RemarkTypeEnum.MANU_LOGIN_OUT.getDesc(),ipAddr,"0","");
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查询方法", notes = "查询方法")
    @PostMapping(value = "/querylog")
    public ResponseEntity<Page<SystemLoginLog>>  querylog(@Valid @RequestBody LoginLogRequest loginRequest, HttpServletRequest request, Pageable pageable) {
        if (StringUtils.isBlank(loginRequest.getRemark())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "稽核类型不能为空");
        }
        BooleanBuilder booleanBuilder = loginRequest.generateQueryBuilder();
        List<Sort.Order> orders = new ArrayList<>();
        orders.add(new Sort.Order(Sort.Direction.DESC, "operateTime"));
        Pageable pageables = PageRequest.of(loginRequest.getPage(),  loginRequest.getSize(), Sort.by(orders));
        Page<SystemLoginLog> all = systemLoginLogRepository.findAll(booleanBuilder, pageables);
        List<SystemLoginLog> systemLoginLogs = all.getContent();
        if (!systemLoginLogs.isEmpty()){
            systemLoginLogs.stream().forEach(
                    systemLoginLog ->
                            systemLoginLog.setLoginStatus(systemLoginLog.getLoginStatus().equals("0")?"成功":"失败"));
        }
        Page<SystemLoginLog> result = new PageImpl<>(systemLoginLogs, all.getPageable(), all.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    @ApiOperation(value = "通过角色Id获取所有资源信息", notes = "通过角色Id获取所有资源信息")
    @PostMapping(value = "/getAllResourcesByRoleId")
    public ResponseEntity<MenuResourceResponse> getAllRoleResources(@CurrentOperator UserModel userModel) {
        Set<ResourceResponse> resourceResponses = new HashSet<>();
        userModel.getRoleIds().forEach(roleId -> {
            String key = Constants.ROLE_RESOURCES_REDIS.concat(roleId.toString());
            Set<ResourceResponse> resourceResponseSet = (Set<ResourceResponse>) jacksonObjectRedisTemplate.opsForValue().get(key);
            if (CollectionUtils.isEmpty(resourceResponseSet)) {
                Role role = roleRepository.findById(roleId).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.ROLE_IS_NOT_EXIST_CODE, ErrorResponseConstant.ROLE_IS_NOT_EXIST_MSG));
                Set<Resource> resources = role.getResources();
                Set<ResourceResponse> resourceModelsTemp = modelMapper.map(resources, new TypeToken<Set<ResourceResponse>>() {
                }.getType());
                jacksonObjectRedisTemplate.opsForValue().set(key, resourceModelsTemp, 1, TimeUnit.MINUTES);
                resourceResponses.addAll(resourceModelsTemp);
            } else {
                resourceResponses.addAll(resourceResponseSet);
            }
        });
        MenuResourceResponse menuResourceResponse = new MenuResourceResponse();
        menuResourceResponse.setControlResourceResponses(resourceResponses.stream().filter(e -> ResourceType.CONTROL.equals(e.getType())).collect(Collectors.toList()));
        menuResourceResponse.setMenuResourceResponses(resourceResponses.stream().filter(e -> !ResourceType.CONTROL.equals(e.getType())).collect(Collectors.toList()));
        Collections.sort(menuResourceResponse.getMenuResourceResponses(), Comparator.comparingInt(o -> (Objects.isNull(o.getResoSort()) ? 999999 : o.getResoSort())));
        return ResponseEntity.ok(menuResourceResponse);
    }

    @ApiOperation(value = "通过userToken获取用户信息", notes = "通过userToken获取用户信息")
    @GetMapping(value = "/getUserByToken")
    public ResponseEntity<UserModel> getUserByToken(@CurrentOperator UserModel userModel) {
        //复制开关
        if(configs.getIsOpenPaste() != null){
            userModel.setIsOpenPaste(configs.getIsOpenPaste());
        }

        // 工作手机号与卡槽信息(实时从数据库查询)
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

        return ResponseEntity.ok(userModel);
    }

    /**
     * 修改密码
     *
     * @param req       req
     * @param userModel userModel
     * @param request   request
     * @return UserModel
     */
    @ApiOperation(value = "修改密码", notes = "修改密码")
    @PostMapping(value = "/updatePassword")
    public UserModel updatePassword(@RequestBody UserModifyRequest req,
                                    @ApiIgnore @CurrentOperator UserModel userModel, HttpServletRequest request) {
        // 修改密码
        req.setUserId(userModel.getUserId());
        aresPlusFeignClient.updateUserPassword(req);
        // 退出
        jacksonObjectRedisTemplate.delete(Constants.USER_TOKEN_REDIS + userModel.getUserId());
        jacksonObjectRedisTemplate.delete(Constants.USER_ID_REDIS + userModel.getToken());
        jacksonObjectRedisTemplate.delete(Constants.USER_ENTITY_REDIS + userModel.getUserId());
        return userModel;
    }

    @ApiOperation(value = "创建会话", notes = "创建会话")
    @PostMapping(value = "/createAssistSession")
    public ResponseEntity<Map<String,Object>> createAssistSession(@Valid @RequestBody AssistCreateSessionRequest assistCreateSessionRequest, @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok(userService.createAssistSession(userModel,assistCreateSessionRequest));
    }

    @ApiOperation(value = "查询稽核类型", notes = "查询稽核类型")
    @PostMapping(value = "/queryRemarkType")
    public ResponseEntity<List<String>> queryRemarkType() {
        return ResponseEntity.ok(RemarkTypeEnum.getAllDesc());
    }

    @ApiOperation(value = "session续租", notes = "session续租")
    @PostMapping(value = "/refreshSession")
    public ResponseEntity<String> refreshSession(@RequestParam(required = false) String username,@CurrentOperator UserModel userModel) {
        return ResponseEntity.ok("success");
    }

    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @GetMapping("/valid/code/generate")
    public ValidCodeGenerateResp generateValidCode() {
        return loginService.generateValidCode();
    }

}
