package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistAuthReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistCreateReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistRecordListReq;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistAuthResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistCreateResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistRecordListResp;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;

/**
 * 同屏辅助
 *
 * @author shijianpeng
 */
@Api(value = "同屏辅助")
@RestController
@RequestMapping("/api/case/screen/assist")
public class CaseScreenAssistController {
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 同屏辅助权限校验
     *
     * @param req req
     * @return CaseScreenAssistAuthResp
     */
    @ApiOperation(value = "同屏辅助权限校验", notes = "同屏辅助权限校验")
    @PostMapping(value = "/auth")
    public CaseScreenAssistAuthResp authScreenAssist(@RequestBody CaseScreenAssistAuthReq req) {
        return caseInfoFeignClient.authScreenAssist(req);
    }

    /**
     * 记录同屏辅助流水
     *
     * @param req req
     * @param userModel userModel
     * @return CaseScreenAssistCreateResp
     */
    @ApiOperation(value = "记录同屏辅助流水", notes = "记录同屏辅助流水")
    @PostMapping(value = "/record/create")
    public CaseScreenAssistCreateResp createScreenAssistRecord(@RequestBody CaseScreenAssistCreateReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        // 登陆用户信息
        req.setUserId(userModel.getUserId());
        req.setUserName(userModel.getUserName());
        req.setSelectTenantCode(userModel.getSelectTenantCode());
        return caseInfoFeignClient.createScreenAssistRecord(req);
    }

    /**
     * 同屏辅助流水列表
     *
     * @param req req
     * @param userModel userModel
     * @return PageResponse<CaseScreenAssistRecordListResp>
     */
    @ApiOperation(value = "同屏辅助流水列表", notes = "同屏辅助流水列表")
    @PostMapping(value = "/record/list")
    public PageResponse<CaseScreenAssistRecordListResp> listScreenAssistRecord(@RequestBody CaseScreenAssistRecordListReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.listScreenAssistRecord(req);
    }

}
