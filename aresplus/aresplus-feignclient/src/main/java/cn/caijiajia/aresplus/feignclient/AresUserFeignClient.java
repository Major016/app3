package cn.caijiajia.aresplus.feignclient;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.exam.*;
import cn.caijiajia.aresplus.dto.req.user.OrgUserQueryReq;
import cn.caijiajia.aresplus.dto.req.user.UserNameListRequest;
import cn.caijiajia.aresplus.dto.req.user.UsersByCompanyCodeReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UnlockUserReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.exam.*;
import cn.caijiajia.aresplus.dto.resp.user.UserNameResponse;
import cn.caijiajia.aresplus.dto.resp.user.UserSimpleListResp;
import cn.caijiajia.aresplus.dto.resp.user.UsersByCompanyCodeResp;
import cn.caijiajia.aresplus.dto.resp.userManage.UnlockUserResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * AresUserFeignClient
 * @author qiumingli3368
 * @date 2021/11/16 10:03
 */
@FeignClient(name = "aresplus", path = "/aresplus")
public interface AresUserFeignClient {

    /**
     * 根据real用户名查询账户名称(模糊查询)
     * @param realName realName
     * @return ResponseEntity<List<UserNameResponse>>
     */
    @ApiOperation(value = "根据real用户名查询账户名称(模糊查询)", notes = "根据real用户名查询账户名称(模糊查询)")
    @GetMapping(value = "/api/user/getUserNamesByRealNameLike")
    public ResponseEntity<List<UserNameResponse>> getUserNamesByRealNameLike(@RequestParam(value = "realName") String realName);

    /**
     * 用户真实姓名批量查询接口
     *
     * @param request request
     * @return ResponseEntity<List < UserNameResponse>>
     */
    @ApiOperation(value = "用户真实姓名批量查询接口", notes = "用户真实姓名批量查询接口")
    @PostMapping(value = "/api/user/getRealNameListByUserName")
    ResponseEntity<List<UserNameResponse>> getRealNameListByUserName(@RequestBody UserNameListRequest request);

    /**
     * 解锁用户
     *
     * @param req req
     * @return UnlockUserResp
     */
    @ApiOperation(value = "解锁用户", notes = "解锁用户")
    @PostMapping(value = "/user/manage/unlock")
    UnlockUserResp unlockUser(@RequestBody UnlockUserReq req);

    /**
     * 添加待考记录
     *
     * @param req req
     * @return CommonResult<ExamCreateResp>
     */
    @ApiOperation(value = "添加待考记录", notes = "添加待考记录")
    @PostMapping("/exam/create")
    CommonResult<ExamCreateResp> createExam(@Valid @RequestBody ExamCreateReq req);

    /**
     * 检查并且获取考试
     *
     * @param req req
     * @return CommonResult<ExamCreateResp>
     */
    @ApiOperation(value = "检查并且获取考试", notes = "检查并且获取考试")
    @PostMapping("/exam/checkAndGet")
    CommonResult<ExamCheckAndGetResp> checkAndGetExam(@Valid @RequestBody ExamCheckAndGetReq req);

    /**
     * 开始考试
     *
     * @param req req
     * @return CommonResult<ExamCreateResp>
     */
    @ApiOperation(value = "开始考试", notes = "开始考试")
    @PostMapping("/exam/start")
    CommonResult<ExamStartResp> startExam(@Valid @RequestBody ExamStartReq req);

    /**
     * 获取考试试卷
     *
     * @param req req
     * @return CommonResult<ExamInfoResp>
     */
    @ApiOperation(value = "获取考试试卷", notes = "获取考试试卷")
    @PostMapping("/exam/get")
    CommonResult<ExamInfoResp> getExam(@Valid @RequestBody ExamInfoReq req);

    /**
     * 提交考试试卷
     *
     * @param req req
     * @return CommonResult<ExamSubmitResp>
     */
    @ApiOperation(value = "提交考试试卷", notes = "提交考试试卷")
    @PostMapping("/exam/submit")
    CommonResult<ExamSubmitResp> submitExam(@Valid @RequestBody ExamSubmitReq req);


    /**
     * 组织范围用户集合
     *
     * @param req req
     * @return ResponseEntity<List<String>>
     */
    @ApiOperation(value = "组织范围用户集合", notes = "根据 userName/tenantCode + 标志位返回组织范围的用户名集合")
    @PostMapping("/api/user/org/usersUnderTree")
    ResponseEntity<List<String>> usersUnderTree(@Valid @RequestBody OrgUserQueryReq req);

    /**
     * 根据 userName 判断其所属机构是否为负责人
     * @param req req
     * @return boolean
     */
    @ApiOperation(value = "判断是否为负责人", notes = "根据 userName 判断其所属机构是否为负责人")
    @PostMapping("/api/user/isLeaderByUser")
    ResponseEntity<Boolean> isLeaderByUser(@RequestBody Map<String, String> req);

    /**
     * 根据公司code分页查询用户
     *
     * @param req 查询请求参数
     * @return ResponseEntity<PageResponse<UsersByCompanyCodeResp>>
     */
    @ApiOperation(value = "根据公司code分页查询用户", notes = "根据公司code分页查询机构下的用户列表,支持姓名模糊查询和工号精准查询")
    @PostMapping("/api/user/byCompanyCode/page")
    ResponseEntity<PageResponse<UsersByCompanyCodeResp>> getUsersByCompanyCode(@Valid @RequestBody UsersByCompanyCodeReq req);
}
