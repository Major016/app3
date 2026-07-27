package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.*;
import cn.caijiajia.aresplus.dto.req.ai.ViewSimilarityReq;
import cn.caijiajia.aresplus.dto.req.face.*;
import cn.caijiajia.aresplus.dto.req.login.LoginCheckReq;
import cn.caijiajia.aresplus.dto.req.login.PasswordTemporaryAddReq;
import cn.caijiajia.aresplus.dto.req.login.PasswordTemporaryGetReq;
import cn.caijiajia.aresplus.dto.req.login.PasswordTemporaryUpdateReq;
import cn.caijiajia.aresplus.dto.req.system.*;
import cn.caijiajia.aresplus.dto.req.user.UserBeanReq;
import cn.caijiajia.aresplus.dto.req.user.UserSimpleListReq;
import cn.caijiajia.aresplus.dto.req.user.manage.*;
import cn.caijiajia.aresplus.dto.resp.CommonDownLoadResp;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.FileUploadResp;
import cn.caijiajia.aresplus.dto.resp.ai.ViewSimilarityResp;
import cn.caijiajia.aresplus.dto.resp.constant.ConstantConfigResponse;
import cn.caijiajia.aresplus.dto.resp.face.*;
import cn.caijiajia.aresplus.dto.resp.file.FileResp;
import cn.caijiajia.aresplus.dto.resp.login.LoginCheckResp;
import cn.caijiajia.aresplus.dto.resp.login.PasswordTemporaryGetResp;
import cn.caijiajia.aresplus.dto.resp.role.RoleModel;
import cn.caijiajia.aresplus.dto.resp.system.*;
import cn.caijiajia.aresplus.dto.resp.user.UserRoleAuthResp;
import cn.caijiajia.aresplus.dto.resp.user.UserSimpleListResp;
import cn.caijiajia.aresplus.dto.resp.user.ViolationResultResponse;
import cn.caijiajia.aresplus.dto.resp.userManage.*;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import feign.Response;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * 系统权限等基础管理类
 *
 * @author shijianpeng
 */
@FeignClient(name = "aresplus", path = "/aresplus")
public interface SystemBasisFeignClient {

    @ApiOperation(value = "获取所有所属机构", notes = "获取所有所属机构")
    @GetMapping(value = "/api/departmentController/queryAllDepartments")
    List<SubDepartmentResponse> queryAllDepartments();

    @ApiOperation(value = "获取所有所属机构", notes = "获取所有所属机构")
    @GetMapping(value = "/api/departmentController/queryAllDepartmentVos")
    List<DepartmentVo> queryAllDepartmentVos();

    /**
     * 根据机构Id获取机构-缓存
     *
     * @param deptId 机构Id
     * @return DepartmentVo
     */
    @ApiOperation(value = "根据机构Id获取机构-缓存", notes = "根据机构Id获取机构-缓存")
    @GetMapping(value = "/api/departmentController/department/get")
    DepartmentVo getDepartmentVoById(@RequestParam("deptId") Long deptId);

    @ApiOperation(value = "获取数据权限下的机构", notes = "获取数据权限下的机构")
    @PostMapping(value = "/api/departmentController/dataAuth/tree")
    List<DepartmentTreeVo> queryDepartmentTree(@Valid @RequestBody DepartmentReq req,
                                               @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "常量查询-缓存", notes = "常量查询-缓存")
    @PostMapping(value = "/api/constantconfig/list")
    List<ConstantConfigResponse> queryConstantByParamCache(@Valid @RequestBody ConstantRequest req);

    @ApiOperation(value = "常量新增", notes = "常量新增")
    @PostMapping(value = "/api/constantconfig/add")
    void addConstantConfig(@Valid @RequestBody ConstantAddRequest req,
                           @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "常量删除", notes = "常量删除")
    @PostMapping(value = "/api/constantconfig/delete")
    CommonResult<ConstantDeleteResponse> deleteConstantConfig(@Valid @RequestBody ConstantDeleteRequest req,
                                                              @RequestHeader(Constants.X_USER_TOKEN) String token);

    @ApiOperation(value = "常量编辑", notes = "常量编辑")
    @PostMapping(value = "/api/constantconfig/update")
    void updateConstantConfig(@Valid @RequestBody ConstantUpdateRequest req,
                              @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 获取用户管理列表
     *
     * @param req the req
     * @return PageResponse<UserManageListResp>
     */
    @ApiOperation(value = "获取用户管理列表", notes = "获取用户管理列表")
    @PostMapping("/user/manage/list")
    PageResponse<UserManageListResp> getUserManageList(@Valid @RequestBody UserManageListReq req);

    /**
     * 获取用户管理详情
     *
     * @param req the req
     * @return UserManageInfoResp
     */
    @ApiOperation(value = "获取用户管理详情", notes = "获取用户管理详情")
    @PostMapping("/user/manage/get")
    UserManageInfoResp getUserManageInfo(@Valid @RequestBody UserManageInfoReq req);

    /**
     * 用户证件照保存【新增or更新】
     *
     * @param req the req
     */
    @ApiOperation(value = "调解员证件照保存【新增or更新】", notes = "调解员证件照保存【新增or更新】")
    @PostMapping("/user/manage/id/photo/save")
    void uploadUserIdPhoto(@Valid @RequestBody UserIdPhotoUploadReq req);

    /**
     * 获取调解员证件照
     *
     * @param req the req
     * @return FileInfo
     */
    @ApiOperation(value = "获取调解员证件照", notes = "获取调解员证件照")
    @PostMapping("/user/manage/id/photo/get")
    FileInfo getUserIdPhoto(@Valid @RequestBody UserIdPhotoReq req);

    /**
     * 查询规则码配置的待分案的所有调解用户资源
     *
     * @param ruleId 规则码ID
     * @return List<GetAllUsersResponse> 用户列表
     */
    @ApiOperation(value = "查询待分案的所有调解用户", notes = "查询待分案的所有调解用户")
    @PostMapping("/api/user/selectAllMedUserByAllocating")
    List<GetAllUsersResponse> selectAllMedUserByAllocating(@RequestParam(value = "ruleId") Long ruleId);

    /**
     * 查询用户ID集合的所有调解用户
     *
     * @param req 请求条件
     * @return List<GetAllUsersResponse> 用户列表
     */
    @ApiOperation(value = "查询用户ID集合的所有调解用户", notes = "查询用户ID集合的所有调解用户")
    @PostMapping("/api/user/selectAllMedUserByIdList")
    List<GetAllUsersResponse> selectAllMedUserByIdList(@Valid @RequestBody UserBeanReq req);

    /**
     * 根据用户id查询部门名称
     *
     * @param userId userId
     * @return ResponseEntity<String>
     */
    @ApiOperation(value = "根据用户id查询部门名称", notes = "根据用户id查询部门名称")
    @GetMapping(value = "/api/user/selectDeptNameByUserId")
    ResponseEntity<String> selectDeptNameByUserId(@RequestParam(value = "userId") Long userId);

    /**
     * 获取调解用户列表
     *
     * @param req 请求条件
     * @return PageResponse<MedUserManageListResp>
     */
    @ApiOperation(value = "获取调解用户列表", notes = "获取调解用户列表")
    @PostMapping("/user/manage/getMediationUserList")
    PageResponse<MedUserManageListResp> getMediationUserList(@Valid @RequestBody UserManageListReq req);

    /**
     * 生成租户的唯一UID
     *
     * @param tenantMqUidReq 请求体，包含生成UID所需的参数
     *                       (验证注解@Valid表明该参数需要进行绑定和验证)
     */
    @ApiOperation(value = "生成客户uid", notes = "生成客户uid")
    @PostMapping("/user/manage/generateUid")
    public void generateUid(@Valid @RequestBody TenantMqUidReq tenantMqUidReq);

    /**
     * 获取用户简单信息列表
     *
     * @param req the req
     * @return PageResponse<UserSimpleListResp>
     */
    @ApiOperation(value = "获取用户简单信息列表", notes = "获取用户简单信息列表")
    @PostMapping("/api/user/simple/list")
    PageResponse<UserSimpleListResp> getUserSimpleList(@Valid @RequestBody UserSimpleListReq req);

    /**
     * 根据用户名查询用户
     *
     * @param userName userName
     * @return UserVO
     */
    @ApiOperation(value = "根据用户名查询用户", notes = "根据用户名查询用户")
    @GetMapping("/api/user/byUserName/get")
    UserVO getUserByUserName(@RequestParam("userName") String userName);

    /**
     * 根据机构Id查询用户Id
     *
     * @param deptIdList 机构Id
     * @return List<Long>
     */
    @ApiOperation(value = "根据机构Id查询用户Id", notes = "根据机构Id查询用户Id")
    @GetMapping("/api/user/byDeptId/get")
    List<Long> getUserIdByDeptId(@RequestParam("deptIdList") List<Long> deptIdList);

    /**
     * 查询用户的的角色、权限信息
     *
     * @param userId 用户Id
     * @return UserRoleAuthResp
     */
    @ApiOperation(value = "查询用户的的角色、权限信息", notes = "查询用户的的角色、权限信息")
    @GetMapping(value = "/api/user/role/auth/get")
    UserRoleAuthResp getUserRoleAuth(@RequestParam("userId") Long userId);

    /**
     * 申请文件上传-通用版
     *
     * @param file     文件
     * @param category 文件类型
     * @param token    token
     * @return AddPersonUploadResp
     */
    @ApiOperation("申请文件上传-通用版")
    @PostMapping(value = "/file/commonUploadFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    FileResp commonUploadFile(@RequestPart("file") MultipartFile file,
                              @RequestParam("category") String category,
                              @RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 通用文件上传方法【字节流】
     *
     * @param req req
     * @return FileUploadResp
     */
    @ApiOperation("基础上传文件")
    @PostMapping("/file/commonUploadFile/byte")
    FileUploadResp commonUploadFile(@Valid @RequestBody FileUploadReq req);

    /**
     * 角色违规情况
     *
     * @param token token
     * @param token token
     * @return ResponseEntity<ViolationResultResponse>
     */
    @ApiOperation(value = "角色违规情况", notes = "角色违规情况")
    @GetMapping(value = "/api/user/isViolation")
    ResponseEntity<ViolationResultResponse> isViolation(@RequestHeader(Constants.X_USER_TOKEN) String token);

    /**
     * 角色违规情况
     *
     * @param userName userName
     * @return ResponseEntity<ViolationResultResponse>
     */
    @ApiOperation(value = "角色违规情况", notes = "角色违规情况")
    @GetMapping(value = "/api/user/newIsViolation")
    ResponseEntity<ViolationResultResponse> newIsViolation(@RequestParam("userName") String userName);

    /**
     * 查询所有可用的角色信息
     * @return ResponseEntity<List<RoleModel>>
     */
    @ApiOperation(value = "查询所有可用的角色信息", notes = "查询所有的角色信息")
    @GetMapping(value = "/api/roleController/getAllRolesByEnabled")
    ResponseEntity<List<RoleModel>> getAllRoles();

    /**
     * 下载文件-通用版
     * @param fileIdEn fileIdEn
     * @param category category
     * @return Response
     */
    @ApiOperation("下载文件-通用版")
    @GetMapping("/file/commonDownloadByFileIdEnWithOss")
    Response commonDownloadByFileIdEnWithOss(@RequestParam("fileIdEn") String fileIdEn, @RequestParam("category") String category);

    /**
     * 根据机构名模糊查询机构-返回前20条
     * @param deptName deptName
     * @return
     */
    @ApiOperation(value = "根据机构名模糊查询机构-返回前20条", notes = "根据机构名模糊查询机构-返回前20条")
    @GetMapping(value = "/api/departmentController/queryDepartment")
    ResponseEntity<List<SubDepartmentResponse>> queryDepartment(@RequestParam(value = "deptName") String deptName);

    /**
     * 获取通话录音文件
     * @param req           req
     * @return Response
     */
    @ApiOperation(value = "流方式下载录音文件", notes = "流方式下载录音文件")
    @PostMapping(value = "/file/getCallRecordFile")
    CommonDownLoadResp getCallRecordFile(@RequestBody CallRecordFileReq req);

    /**
     * 登录预校验
     *
     * @param req req
     * @return CommonResult<LoginCheckResp>
     */
    @ApiOperation(value = "登录预校验", notes = "登录预校验")
    @PostMapping("/login/check")
    CommonResult<LoginCheckResp> loginCheck(@Valid @RequestBody LoginCheckReq req);

    /**
     * 获取账号密码临时登录机会次数
     *
     * @param req req
     * @return SysFaceLoginCheckResp
     */
    @ApiOperation(value = "获取账号密码临时登录机会次数", notes = "获取账号密码临时登录机会次数")
    @PostMapping("/login/password/temporary/times/get")
    PasswordTemporaryGetResp getTodayPasswdLoginTemporaryTimes(@Valid @RequestBody PasswordTemporaryGetReq req);

    /**
     * 账号密码临时登录机会新增
     *
     * @param req req
     */
    @ApiOperation(value = "账号密码临时登录机会新增", notes = "账号密码临时登录机会新增")
    @PostMapping("/login/password/temporary/add")
    void addPasswdLoginTemporary(@Valid @RequestBody PasswordTemporaryAddReq req);

    /**
     * 账号密码临时登录机会更新
     *
     * @param req req
     */
    @ApiOperation(value = "账号密码临时登录机会更新", notes = "账号密码临时登录机会更新")
    @PostMapping("/login/password/temporary/update")
    void updatePasswdLoginTemporary(@Valid @RequestBody PasswordTemporaryUpdateReq req);

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return FaceRecognizeCheckResp
     */
    @ApiOperation(value = "人脸识别预校验", notes = "人脸识别预校验")
    @PostMapping("/face/recognize/check")
    FaceRecognizeCheckResp faceRecognizeCheck(@Valid @RequestBody FaceRecognizeCheckReq req);

    /**
     * 人脸识别预校验
     *
     * @param req req
     * @return CommonResult<FaceRecognizeCheckResp>
     */
    @ApiOperation(value = "人脸识别预校验", notes = "人脸识别预校验")
    @PostMapping("/face/recognize/check/v2")
    CommonResult<FaceRecognizeCheckResp> faceRecognizeCheckV2(@Valid @RequestBody FaceRecognizeCheckReq req);

    /**
     * 查询人脸授权协议
     *
     * @return FaceAgreementGetResp
     */
    @ApiOperation(value = "查询人脸授权协议", notes = "查询人脸授权协议")
    @PostMapping("/face/recognize/agreement")
    FaceAgreementGetResp getFaceRecognizeAgreement();

    /**
     * 获取人脸识别发起Url
     *
     * @param req req
     * @return FaceRecognizeUrlGetResp
     */
    @ApiOperation(value = "获取人脸识别发起Url", notes = "获取人脸识别发起Url")
    @PostMapping("/face/recognize/url")
    FaceRecognizeUrlGetResp getFaceRecognizeUrl(@Valid @RequestBody FaceRecognizeUrlGetReq req);

    /**
     * 获取人脸识别结果
     *
     * @param req req
     * @return FaceRecognizeResultResp
     */
    @ApiOperation(value = "获取人脸识别结果", notes = "获取人脸识别结果")
    @PostMapping("/face/recognize/result")
    FaceRecognizeResultResp getFaceRecognizeResult(@Valid @RequestBody FaceRecognizeResultReq req);

    /**
     * 人脸识别记录
     *
     * @param req req
     * @return PageResponse<FaceRecognizeRecordListResp>
     */
    @ApiOperation(value = "人脸识别记录", notes = "人脸识别记录")
    @PostMapping("/face/recognize/record")
    PageResponse<FaceRecognizeRecordListResp> getFaceRecognizeRecord(@Valid @RequestBody FaceRecognizeRecordListReq req);

    /**
     * 人脸识别照片查看
     *
     * @param req req
     * @return FaceRecognizeRecordPhotoResp
     */
    @ApiOperation(value = "人脸识别照片查看", notes = "人脸识别照片查看")
    @PostMapping("/face/recognize/record/photo")
    FaceRecognizeRecordPhotoResp getFaceRecognizeRecordPhoto(@Valid @RequestBody FaceRecognizeRecordPhotoReq req);

    /**
     * 租户配置
     *
     * @param req req
     * @return CommonResult<TenantAddResp>
     */
    @ApiOperation("租户配置新增")
    @PostMapping("/api/system/tenant/add")
    CommonResult<TenantAddResp> addTenant(@Valid @RequestBody TenantAddReq req);

    /**
     * 租户配置更新
     *
     * @param req req
     * @return CommonResult<TenantUpdateResp>
     */
    @ApiOperation("租户配置更新")
    @PostMapping("/api/system/tenant/update")
    CommonResult<TenantUpdateResp> updateTenant(@Valid @RequestBody TenantUpdateReq req);

    /**
     * 租户配置获取
     *
     * @param req req
     * @return CommonResult<TenantGetResp>
     */
    @ApiOperation("租户配置获取")
    @PostMapping("/api/system/tenant/get")
    CommonResult<TenantGetResp> getTenant(@Valid @RequestBody TenantGetReq req);

    /**
     * 租户配置列表
     *
     * @param req req
     * @return CommonResult<PageResponse < TenantListResp>>
     */
    @ApiOperation("租户配置列表")
    @PostMapping("/api/system/tenant/list")
    CommonResult<PageResponse<TenantListResp>> getTenantList(@Valid @RequestBody TenantListReq req);

    /**
     * 启用的租户配置列表
     *
     * @return CommonResult<List<TenantResp>>
     */
    @ApiOperation("启用的租户配置列表")
    @PostMapping("/api/system/tenant/enabled/list")
    CommonResult<List<TenantResp>> getEnabledTenantList();

    /**
     * 根据user表id获取对应的所属租户
     *
     * @param id id
     * @return CommonResult<List<String>>
     */
    @ApiOperation("根据user表id获取对应的所属租户")
    @GetMapping("/api/system/getTenantByUserId")
    CommonResult<List<String>> getTenantByUserId(@RequestParam(value = "id", required = true) Long id);

    /**
     * 消息标记已读/删除
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation("消息标记已读/删除")
    @PostMapping("/api/system/msg/mark")
    CommonResult<?> msgMark(@Valid @RequestBody MsgMarkReq req);

    /**
     * 上传文件关联行为
     * @param req req
     * @return Boolean
     */
    @ApiOperation("上传文件关联行为")
    @PostMapping("/file/commonFileUnionFileCategory")
    Boolean commonFileUnionFileCategory(@Valid @RequestBody FileUnionReq req);

    /**
     * 通过加密id获取文件(相似度查询表)
     * @param fileIdEn fileIdEn
     * @return String
     */
    @ApiOperation("通过加密id获取文件(相似度查询表)")
    @GetMapping("/file/getFileBySimilarityId")
    String getFileBySimilarityId(@RequestParam("fileIdEn") String fileIdEn);

    /**
     * 相似度查询
     * @param req ViewSimilarityReq
     * @return List<ViewSimilarityResp>
     */
    @ApiOperation(value = "相似度查询", notes = "相似度查询")
    @PostMapping(value = "/api/ai/model/view/similarity")
    List<ViewSimilarityResp> viewSimilarity(@RequestBody ViewSimilarityReq req);

    /**
     * 通过关联id获取文件数据
     * @param unionId   unionId
     * @param category  category
     * @return String
     */
    @ApiOperation("通过关联id获取文件数据")
    @GetMapping("/file/findOneByUnionIdAndCategory")
    String findOneByUnionIdAndCategory(@RequestParam("unionId") Long unionId, @RequestParam("category")String category);

    /**
     * 图片版相似度查询
     * @param file      file
     * @param scene     scene
     * @param uid       uid
     * @param operateId operateId
     * @return List<ViewSimilarityResp>
     */
    @ApiOperation(value = "相似度查询：图片版", notes = "相似度查询")
    @PostMapping(value = "/api/ai/model/view/similarity/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    List<ViewSimilarityResp> viewSimilarityByFile(@RequestPart("file") MultipartFile file,
                                                         @RequestParam("scene") String scene,
                                                         @RequestParam("uid") String uid,
                                                  @RequestParam("operateId") Long operateId);

    /**
     * 基础下载oss文件，base64版
     * @param fileIdEn fileIdEn
     * @param category category
     * @return String
     */
    @ApiOperation("基础下载oss文件，base64版")
    @GetMapping("/file/commonDownloadForBase64")
    String commonDownloadForBase64(@RequestParam("fileIdEn") String fileIdEn,
                                          @RequestParam("category") String category);
}