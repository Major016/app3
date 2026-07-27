package cn.caijiajia.aresplus.controller.caseInfo;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.outsource.OutSourceCaseManageService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelAllCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelPersonalCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelTeamCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.collectionbase.req.OutSourceCancelAllotRequest;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outSourceCase")
@Api(value = "电催案件管理")
public class OutsourceCaseManageController {

    @Autowired
    private OutSourceCaseManageService outSourceCaseManageService;

    @ApiOperation(value = "委外催收下一个客户号", notes = "下一个客户号")
    @PostMapping(value = "/queryNextCaseInfo")
    public Map<String, Object> queryNextCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        Map<String, Object> stringObjectMap = outSourceCaseManageService.queryOutsourceNextCaseInfo(baseOutSourceCasePoolRequest, userModel);
        return stringObjectMap;
    }

    @ApiOperation(value = "查询委外个人案件池信息", notes = "查询个人案件池信息")
    @PostMapping(value = "/queryPersonalCaseInfo")
    public PageInfo<OutsourceCaseInfoResponse> queryPersonalCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        PageInfo<OutsourceCaseInfoResponse> responsePageInfo = outSourceCaseManageService.queryOutsourcePersonalCaseInfo(baseOutSourceCasePoolRequest, userModel);
        return responsePageInfo;
    }

    @ApiOperation(value = "查询委外所有案件池", notes = "查询所有案件信息")
    @PostMapping(value = "/queryAllCaseInfo")
    public PageInfo<OutsourceCaseInfoResponse> queryAllCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        PageInfo<OutsourceCaseInfoResponse> pageInfo = outSourceCaseManageService.queryAllCaseInfo(baseOutSourceCasePoolRequest, userModel);
        return pageInfo;
    }

    @ApiOperation(value = "查询委外团队案件池", notes = "查询团队案件信息")
    @PostMapping(value = "/queryTeamCaseInfo")
    public PageInfo<OutsourceCaseInfoResponse> queryTeamCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest,
                                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        PageInfo<OutsourceCaseInfoResponse> pageInfo = outSourceCaseManageService.queryTeamCaseInfo(baseOutSourceCasePoolRequest, userModel);
        return pageInfo;
    }

    /**
     * 新委外催收下一个客户号
     * @param baseOutSourceCasePoolRequest 请求参数
     * @return Map
     */
    @ApiOperation(value = "新委外催收下一个客户号", notes = "新下一个客户号")
    @PostMapping(value = "/newQueryNextCaseInfo")
    public Map<String, Object> queryNextCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest) {
        Map<String, Object> stringObjectMap = outSourceCaseManageService.queryOutsourceNextCaseInfo(baseOutSourceCasePoolRequest);
        return stringObjectMap;
    }

    /**
     * 新查询委外个人案件池信息
     * @param baseOutSourceCasePoolRequest 请求参数
     * @return PageInfo
     */
    @ApiOperation(value = "新查询委外个人案件池信息", notes = "新查询个人案件池信息")
    @PostMapping(value = "/newQueryPersonalCaseInfo")
    public PageInfo<OutsourceCaseInfoResponse> queryPersonalCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest) {
        PageInfo<OutsourceCaseInfoResponse> responsePageInfo = outSourceCaseManageService.queryOutsourcePersonalCaseInfo(baseOutSourceCasePoolRequest);
        return responsePageInfo;
    }

    /**
     * 新查询委外团队案件池
     * @param baseOutSourceCasePoolRequest 请求参数
     * @return PageInfo
     */
    @ApiOperation(value = "新查询委外团队案件池", notes = "新查询团队案件信息")
    @PostMapping(value = "/newQueryTeamCaseInfo")
    public PageInfo<OutsourceCaseInfoResponse> queryTeamCaseInfo(@RequestBody BaseOutSourceCasePoolRequest baseOutSourceCasePoolRequest) {
        PageInfo<OutsourceCaseInfoResponse> pageInfo = outSourceCaseManageService.queryTeamCaseInfo(baseOutSourceCasePoolRequest);
        return pageInfo;
    }

}
