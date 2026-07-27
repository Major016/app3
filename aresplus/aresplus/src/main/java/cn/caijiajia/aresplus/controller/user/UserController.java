package cn.caijiajia.aresplus.controller.user;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.user.OrgAuthQueryService;
import cn.caijiajia.aresplus.application.service.user.UserService;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.user.*;
import cn.caijiajia.aresplus.dto.resp.user.*;
import cn.caijiajia.aresplus.dto.vo.system.UserVO;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.collectionbase.req.GetAllUsersRequest;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * UserController
 *
 * @author shijianpeng
 */
@RestController
@RequestMapping("/api/user")
@Api("用户")
public class UserController {
    @Resource
    private UserService userService;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private OrgAuthQueryService orgAuthQueryService;

    @ApiOperation(value = "批量更新用户", notes = "批量更新用户")
    @PostMapping("/batchUpdateUsers")
    public void batchUpdateUsers(@Valid @RequestBody BatchUpdateUserRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        List<PlcUser> userList = userService.getAndCheckUser(request);
        Long deptId = request.getDeptId();
        Department department = deptId != null && deptId > 0L ? Optional.ofNullable(plcDepartmentMapper.findByPrimaryKey(deptId)).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "部门id不存在"))
                : null;
        userList.parallelStream()
                .forEach(user -> userService.updateUserForBatch(request, user, department, userModel));
    }

    @ApiOperation(value = "分案场景查询所有用户", notes = "分案场景查询所有用户")
    @PostMapping(value = "/getAllUsersByDistribute")
    public PageResponse<GetAllUsersResponse> getAllUsersByDistribute(@RequestBody GetAllUsersRequest request) {
        return userService.getAllUsersByDistribute(request);
    }

    /**
     * 根据real用户名查询账户名称(模糊查询)
     *
     * @param realName 真实姓名
     * @return ResponseEntity<List<UserNameResponse>>
     */
    @ApiOperation(value = "根据real用户名查询账户名称(模糊查询)", notes = "根据real用户名查询账户名称(模糊查询)")
    @GetMapping(value = "/getUserNamesByRealNameLike")
    public ResponseEntity<List<UserNameResponse>> getUserNamesByRealNameLike(@RequestParam(value = "realName") String realName) {
        return ResponseEntity.ok().body(userService.getUserNamesByRealNameLike(realName));
    }

    /**
     * 用户真实姓名批量查询接口
     *
     * @param request 请求参数
     * @return ResponseEntity<List<UserNameResponse>>
     */
    @ApiOperation(value = "用户真实姓名批量查询接口", notes = "用户真实姓名批量查询接口")
    @PostMapping(value = "/getRealNameListByUserName")
    public ResponseEntity<List<UserNameResponse>> getRealNameListByUserName(@RequestBody UserNameListRequest request) {
        return ResponseEntity.ok().body(userService.getRealNameListByUserName(request));
    }

    /**
     * 根据用户id查询部门名称
     *
     * @param userId userId
     * @return ResponseEntity<String>
     */
    @ApiOperation(value = "根据用户id查询部门名称", notes = "根据用户id查询部门名称")
    @GetMapping(value = "/selectDeptNameByUserId")
    public ResponseEntity<String> selectDeptNameByUserId(@RequestParam(value = "userId") Long userId) {
        return ResponseEntity.ok().body(userService.selectDeptNameByUserId(userId));
    }

    /**
     * 查询规则码配置的待分案的所有调解用户资源
     *
     * @param ruleId 规则ID
     * @return List<GetAllUsersResponse>
     */
    @ApiOperation(value = "查询待分案的所有调解用户", notes = "查询待分案的所有调解用户")
    @PostMapping(value = "/selectAllMedUserByAllocating")
    public List<GetAllUsersResponse> selectAllMedUserByAllocating(@RequestParam(value = "ruleId") Long ruleId) {
        return userService.selectAllMedUserByAllocatingRule(ruleId);
    }

    /**
     * 查询待分案的所有调解用户
     *
     * @param request request
     * @return List<GetAllUsersResponse>
     */
    @ApiOperation(value = "查询待分案的所有调解用户", notes = "查询待分案的所有调解用户")
    @PostMapping(value = "/selectAllMedUserByIdList")
    public List<GetAllUsersResponse> selectAllMedUserByIdList(@RequestBody UserBeanReq request) {
        return userService.selectAllMedUserByIdList(request);
    }

    /**
     * 获取用户简单信息列表
     *
     * @param req the req
     * @return PageResponse<UserSimpleListResp>
     */
    @ApiOperation(value = "获取用户简单信息列表", notes = "获取用户简单信息列表")
    @PostMapping("/simple/list")
    public PageResponse<UserSimpleListResp> getUserSimpleList(@Valid @RequestBody UserSimpleListReq req) {
        return userService.getUserSimpleList(req);
    }

    /**
     * 根据用户名查询用户
     *
     * @param userName 用户名
     * @return UserVO
     */
    @ApiOperation(value = "根据用户名查询用户", notes = "根据用户名查询用户")
    @GetMapping("/byUserName/get")
    public UserVO getUserByUserName(@RequestParam("userName") String userName) {
        return userService.getUserByUserName(userName);
    }

    /**
     * 根据机构Id查询用户Id
     *
     * @param deptIdList 机构Id
     * @return List<Long>
     */
    @ApiOperation(value = "根据机构Id查询用户Id", notes = "根据机构Id查询用户Id")
    @GetMapping("/byDeptId/get")
    public List<Long> getUserIdByDeptId(@RequestParam("deptIdList") List<Long> deptIdList) {
        return userService.getUserIdByDeptId(deptIdList);
    }

    /**
     * 查询用户的的角色、权限信息
     *
     * @param userId 用户Id
     * @return UserRoleAuthResp
     */
    @ApiOperation(value = "查询用户的的角色、权限信息", notes = "查询用户的的角色、权限信息")
    @GetMapping(value = "/role/auth/get")
    public UserRoleAuthResp getUserRoleAuth(@RequestParam("userId") Long userId) {
        return userService.getUserRoleAuth(userId);
    }

    /**
     * 角色违规情况
     * @param userModel the userModel
     * @return ViolationResultResponse
     */
    @ApiOperation(value = "角色违规情况", notes = "角色违规情况")
    @GetMapping(value = "/isViolation")
    public ResponseEntity<ViolationResultResponse> isViolation(@ApiIgnore @CurrentOperator UserModel userModel){
        return ResponseEntity.ok(userService.isViolation(userModel.getUserName()));
    }

    /**
     * 角色违规情况
     * @param userName userName
     * @return ViolationResultResponse
     */
    @ApiOperation(value = "角色违规情况", notes = "角色违规情况")
    @GetMapping(value = "/newIsViolation")
    public ResponseEntity<ViolationResultResponse> newIsViolation(@RequestParam("userName") String userName){
        return ResponseEntity.ok(userService.isViolation(userName));
    }

    /**
     * 根据组织权限获取其机构及子机构的员工用户名集合（去重，不含本人）
     */
    @ApiOperation(value = "组织范围用户集合", notes = "根据 userName/tenantCode + 标志位返回本机构/负责人机构/管理员扩展范围内的用户名集合")
    @PostMapping("/org/usersUnderTree")
    public ResponseEntity<List<String>> usersUnderTree(@Valid @RequestBody OrgUserQueryReq req) {
        return ResponseEntity.ok(orgAuthQueryService.usersUnderTree(req));
    }

    /**
     * 根据 userName 判断其所属机构是否为负责人
     * @param req req
     * @return boolean
     */
    @ApiOperation(value = "是否为机构负责人（按当前所属机构）", notes = "根据 userName 判断其所属机构是否为负责人")
    @PostMapping("/isLeaderByUser")
    public ResponseEntity<Boolean> isLeaderByUser(@RequestBody Map<String, String> req) {
        String userName = req.get("userName");
        boolean result = orgAuthQueryService.isOrgLeaderByUser(userName);
        return ResponseEntity.ok(result);
    }

    /**
     * 根据公司code分页查询机构下的用户
     *
     * @param req 查询请求参数
     * @return PageResponse<UsersByCompanyCodeResp>
     */
    @ApiOperation(value = "根据公司code分页查询用户", notes = "根据公司code分页查询机构下的用户列表,支持姓名模糊查询和工号精准查询")
    @PostMapping("/byCompanyCode/page")
    public ResponseEntity<PageResponse<UsersByCompanyCodeResp>> getUsersByCompanyCode(@Valid @RequestBody UsersByCompanyCodeReq req) {
        return ResponseEntity.ok(userService.getUsersByCompanyCode(req));
    }
}
