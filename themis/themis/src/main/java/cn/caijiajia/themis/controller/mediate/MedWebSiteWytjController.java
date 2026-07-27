package cn.caijiajia.themis.controller.mediate;

import cn.caijiajia.collectionbase.enums.MedCenter;
import cn.caijiajia.collectionbase.enums.Tenant;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.application.service.vcode.VcodeService;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.dto.req.PageReq;
import cn.caijiajia.themis.dto.req.mediate.ListByCaseNoReq;
import cn.caijiajia.themis.dto.req.mediate.ListByIdCardReq;
import cn.caijiajia.themis.dto.req.vcode.VcodeReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.mediate.SelectMedCaseInfoResp;
import cn.caijiajia.themis.dto.resp.vcode.VcodeResp;
import cn.caijiajia.themis.dto.vo.system.UserSimpleVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 万音调解官网接口【对公网】
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/med/website")
@Api(value = "万音调解官网接口【对公网】")
public class MedWebSiteWytjController {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private MediateCaseInfoService mediateCaseInfoService;
    @Resource
    private VcodeService vcodeService;

    private static final String WYTJ = MedCenter.WYTJ.getCode();

    /**
     * 获取验证码【官网】
     *
     * @param req VcodeReq
     * @return CommonResp<VcodeResp>
     */
    @ApiOperation(value = "获取验证码【官网】", notes = "获取验证码【官网】")
    @PostMapping("/vcode/send")
    public CommonResp<VcodeResp> send(@Valid @RequestBody VcodeReq req) {
        req.setMedCenter(WYTJ);
        return CommonResp.ok(vcodeService.sendVCode(req));
    }

    /**
     * 获取调解员简单信息列表【官网】
     *
     * @param req req
     * @return PageResponse<UserSimpleListResp>
     */
    @ApiOperation(value = "获取调解员简单信息列表【官网】", notes = "获取调解员简单信息列表【官网】")
    @PostMapping("/user/list")
    public CommonResp<PageResp<UserSimpleVO>> getMedUserSimpleCacheList(@Valid @RequestBody PageReq req) {
        return CommonResp.ok(sysUserService.getMedUserSimpleList(req, WYTJ));
    }

    /**
     * 根据身份证号获取列表【官网】
     *
     * @param req req
     * @return CommonResp<List < SelectMedCaseInfoResp>>
     */
    @PostMapping("/id/card/list")
    @ApiOperation(value = "根据身份证号获取列表【官网】", notes = "根据身份证号获取列表【官网】")
    public CommonResp<List<SelectMedCaseInfoResp>> listByIdCard(@Valid @RequestBody ListByIdCardReq req) {
        req.setMedCenterCode(WYTJ);
        return CommonResp.ok(mediateCaseInfoService.listByIdCard(req));
    }

    /**
     * 根据案件号获取列表【官网】
     *
     * @param req req
     * @return CommonResp<List < SelectMedCaseInfoResp>>
     */
    @PostMapping("/med/number/list")
    @ApiOperation(value = "根据案件号获取列表【官网】", notes = "根据案件号获取列表【官网】")
    public CommonResp<List<SelectMedCaseInfoResp>> listByMedNo(@Valid @RequestBody ListByCaseNoReq req) {
        req.setMedCenterCode(WYTJ);
        return CommonResp.ok(mediateCaseInfoService.listByMedNo(req));
    }

    /**
     * 获取立案通知书【官网】
     *
     * @param medSerial medSerial
     * @param authCode  authCode
     * @return ResponseEntity<?>
     * @throws IOException the io exception
     */
    @GetMapping("/file/get")
    @ApiOperation(value = "获取立案通知书【官网】", notes = "获取立案通知书【官网】")
    public ResponseEntity<?> officialWebGetFile(@RequestParam("medSerial") String medSerial,
                                                @RequestParam("authCode") String authCode) throws IOException {
        return mediateCaseInfoService.officialWebGetFile(medSerial, authCode, LogOperation.MED_EXPORT_GET_CONTRACT, WYTJ);
    }

}
