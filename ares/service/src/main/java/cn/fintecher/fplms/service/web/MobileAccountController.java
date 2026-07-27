package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.resultutils.ResultResponse;
import cn.fintecher.fplms.common.resultutils.ResultResponseUtil;
import cn.fintecher.fplms.service.model.request.CreateMobileAccountRequest;
import cn.fintecher.fplms.service.model.request.ModifyMobileAccountRequest;
import cn.fintecher.fplms.service.model.request.QueryMobileAccountRequest;
import cn.fintecher.fplms.service.model.response.MobileAccountResponse;
import cn.fintecher.fplms.service.service.MobileAccountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/18 17:05
 */
@RestController
@RequestMapping("/api/mobileAccount")
@Api(value = "用户信息管理")
@Slf4j
public class MobileAccountController {
    @Autowired
    MobileAccountService mobileAccountService;

    @ApiOperation(value = "分页查询手机账号", notes = "分页查询手机账号")
    @PostMapping("/list")
    public ResultResponse getMobileAccountsPage(@RequestBody QueryMobileAccountRequest queryMobileAccountRequest,
                                                Integer pageNumber,
                                                Integer pageSize) {
        log.info("REST request to getMobileAccountsPage: {} {} {}", queryMobileAccountRequest, pageNumber, pageSize);
        Object mobileAccountsPage = mobileAccountService.getMobileAccountsPage(queryMobileAccountRequest, pageNumber, pageSize);
        return ResultResponseUtil.success(mobileAccountsPage);
    }

    @ApiOperation(value = "新增手机账号", notes = "新增手机账号")
    @PostMapping("/create")
    public ResultResponse createMobileAccount(@Valid @RequestBody CreateMobileAccountRequest createMobileAccountRequest,
                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("REST request to createMobileAccount: {} ", createMobileAccountRequest);
        mobileAccountService.saveMobileAccount(createMobileAccountRequest, userModel);
        return ResultResponseUtil.success();
    }

    @ApiOperation(value = "获取详情", notes = "获取详情")
    @GetMapping("/{id}")
    public ResultResponse getMobileAccount(@PathVariable Long id) {
        log.info("REST request to getMobileAccount: {} ", id);
        MobileAccountResponse mobileAccount = mobileAccountService.getMobileAccount(id);
        return ResultResponseUtil.success(mobileAccount);
    }

    @ApiOperation(value = "修改手机账号", notes = "修改手机账号")
    @PostMapping("/modify")
    public ResultResponse modifyMobileAccount(@Valid @RequestBody ModifyMobileAccountRequest modifyMobileAccountRequest,
                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("REST request to modifyMobileAccount: {}", modifyMobileAccountRequest);
        mobileAccountService.modifyMobileAccount(modifyMobileAccountRequest, userModel);
        return ResultResponseUtil.success();
    }

    @ApiOperation(value = "获取手机供应商列表", notes = "获取手机供应商列表")
    @GetMapping("/getMobileSupplier")
    public ResultResponse getMobileSuppliers() {
        log.info("REST request to  getMobileSuppliers");
        List<String> mobileSuppliers = mobileAccountService.getMobileSuppliers();
        return ResultResponseUtil.success(mobileSuppliers);
    }

    @ApiOperation(value = "批量删除手机账号配置", notes = "批量删除手机账号配置")
    @PostMapping("/delete")
    public ResultResponse deleteMobileAccounts(Long[] ids, @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("REST request to  deleteMobileAccounts： {}", ids);
        mobileAccountService.deleteMobileAccounts(ids, userModel);
        return ResultResponseUtil.success();
    }

    @ApiOperation(value = "导入手机账号", notes = "导入手机账号")
    @PostMapping("/import")
    public ResponseEntity importMobileAccount(@RequestParam("file") MultipartFile file, @ApiIgnore @CurrentOperator UserModel userModel) {
        return mobileAccountService.importMobileAccount(file, userModel);
    }


    @ApiOperation(value = "校验导入手机账号excel", notes = "校验导入手机账号excel")
    @PostMapping("/check")
    public ResponseEntity checkMobileAccount(@RequestParam("file") MultipartFile file) throws IOException {
        return mobileAccountService.checkMobileAccount(file);
    }

    @ApiOperation(value = "获取手机账号详情", notes = "获取手机账号详情")
    @GetMapping("/queryAccount")
    public ResultResponse queryMobileAccountByPhone(String phone, Date createTime) {
        log.info("REST request to queryMobileAccountByPhone: {} ", phone);
        MobileAccountResponse mobileAccount = mobileAccountService.queryMobileAccountByPhone(phone,createTime);
        return ResultResponseUtil.success(mobileAccount);
    }

    @ApiOperation(value = "获取手机账号对应坐席信息", notes = "获取手机账号详情")
    @GetMapping("/queryAccountInfoByAccount")
    public ResultResponse queryAccountInfoByAccount(String account, Date createTime) {
        log.info("REST request to queryMobileAccountByPhone: {} ", account);
        MobileAccountResponse mobileAccount = mobileAccountService.queryAccountInfoByAccount(account,createTime);
        return ResultResponseUtil.success(mobileAccount);
    }

}
