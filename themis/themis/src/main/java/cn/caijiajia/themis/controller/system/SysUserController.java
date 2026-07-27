package cn.caijiajia.themis.controller.system;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.resp.userManage.MedUserManageListResp;
import cn.caijiajia.aresplus.dto.resp.userManage.SubDepartmentResponse;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.dto.req.system.SysLawAllotUserReq;
import cn.caijiajia.themis.dto.req.system.SysMedAllotUserReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.system.SysLawUserListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;

/**
 * 用户相关接口
 *
 * @author shijianpeng
 */
@Api(value = "用户相关接口")
@Slf4j
@RestController
@RequestMapping("/user")
public class SysUserController {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 获取法诉跟进人列表
     *
     * @param req the req
     * @return CommonResp<PageResponse<SysLawUserListResp>>
     */
    @ApiOperation(value = "获取法诉跟进人列表", notes = "获取法诉跟进人列表")
    @PostMapping("/getLawUserList")
    public CommonResp<PageResponse<SysLawUserListResp>> getLawUserList(@Valid @RequestBody SysLawAllotUserReq req) {
        return CommonResp.ok(sysUserService.getLawUserList(req));
    }

    /**
     * 获取调解员列表
     *
     * @param req the req
     * @return CommonResp<PageResponse < MedUserManageListResp> >
     */
    @ApiOperation(value = "获取调解员列表", notes = "获取调解员列表")
    @PostMapping("/getMedUserList")
    public CommonResp<PageResponse<MedUserManageListResp>> getMedUserList(@Valid @RequestBody SysMedAllotUserReq req) {
        return CommonResp.ok(sysUserService.getMedUserList(req));
    }

    /**
     * 根据机构名模糊查询机构-返回前20条
     * @param deptName deptName
     * @return ResponseEntity<List<SubDepartmentResponse>>
     */
    @ApiOperation(value = "根据机构名模糊查询机构-返回前20条", notes = "根据机构名模糊查询机构-返回前20条")
    @GetMapping(value = "/queryDepartment")
    public CommonResp<List<SubDepartmentResponse>> queryDepartment(@RequestParam(value = "deptName") String deptName) {
        ResponseEntity<List<SubDepartmentResponse>> listResponseEntity = systemBasisFeignClient.queryDepartment(deptName);
        if(listResponseEntity == null ||  CollectionUtils.isEmpty(listResponseEntity.getBody())){
            return CommonResp.ok(Collections.emptyList());
        }
        List<SubDepartmentResponse> body = listResponseEntity.getBody();
        return CommonResp.ok(body);
    }

}
