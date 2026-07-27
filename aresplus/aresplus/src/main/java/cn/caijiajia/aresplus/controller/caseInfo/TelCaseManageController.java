package cn.caijiajia.aresplus.controller.caseInfo;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.caseinfo.TelCaseManageService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelAllCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelNextCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelPersonalCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelTeamCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

@RestController
@RequestMapping("/api/telCaseManageController")
@Api(value = "电催案件管理")
public class TelCaseManageController {

    @Autowired
    private TelCaseManageService telCaseManageService;

    /**
     * 下一个客户号
     * @param telNextCasePoolRequestBase 请求参数
     * @param userModel 用户信息
     * @return Map<String, Object>
     */
    @ApiOperation(value = "电催下一个客户号", notes = "电催下一个客户号")
    @PostMapping(value = "/queryNextCaseInfo")
    public Map<String, Object> queryNextCaseInfo(@RequestBody TelNextCasePoolRequestBase telNextCasePoolRequestBase,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        Map<String, Object> stringObjectMap = telCaseManageService.queryNextCaseInfo(telNextCasePoolRequestBase, userModel);
        return stringObjectMap;
    }

    /**
     * 查询个人案件池信息
     * @param telPersonalCasePoolRequest 请求参数
     * @param userModel 用户信息
     * @return PageInfo<TelPersonalCasePoolResponse>
     */
    @ApiOperation(value = "查询电催个人案件池信息", notes = "查询电催个人案件池信息")
    @PostMapping(value = "/queryPersonalCaseInfo")
    public PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseInfo(@RequestBody TelPersonalCasePoolRequestBase telPersonalCasePoolRequest,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        PageInfo<TelPersonalCasePoolResponse> pageInfo = telCaseManageService.queryPersonalCaseInfo(telPersonalCasePoolRequest, userModel);
        return pageInfo;
    }

    /**
     * 查询团队案件池
     * @param telTeamCasePoolRequest 请求参数
     * @param userModel 用户信息
     * @return PageInfo<TelTeamCasePoolResponse>
     */
    @ApiOperation(value = "查询电催团队案件池", notes = "查询电催团队案件信息")
    @PostMapping(value = "/queryTeamCaseInfo")
    public PageInfo<TelTeamCasePoolResponse> queryTeamCaseInfo(@RequestBody TelTeamCasePoolRequestBase telTeamCasePoolRequest,
                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        PageInfo<TelTeamCasePoolResponse> pageInfo = telCaseManageService.queryTeamCaseInfo(telTeamCasePoolRequest, userModel);
        return pageInfo;
    }

    /**
     * 新的下一个客户号
     * @param telNextCasePoolRequestBase 请求参数
     * @return Map<String, Object>
     */
    @ApiOperation(value = "电催新下一个客户号", notes = "电催新下一个客户号")
    @PostMapping(value = "/newQueryNextCaseInfo")
    public Map<String, Object> queryNextCaseInfo(@RequestBody TelNextCasePoolRequestBase telNextCasePoolRequestBase) {
        return telCaseManageService.queryNextCaseInfo(telNextCasePoolRequestBase);
    }

    /**
     * 新的查询个人案件池信息
     * @param telPersonalCasePoolRequest 请求参数
     * @return PageInfo<TelPersonalCasePoolResponse>
     */
    @ApiOperation(value = "电催新查询个人案件池信息", notes = "电催新查询个人案件池信息")
    @PostMapping(value = "/newQueryPersonalCaseInfo")
    public PageInfo<TelPersonalCasePoolResponse> queryPersonalCaseInfo(@RequestBody TelPersonalCasePoolRequestBase telPersonalCasePoolRequest) {
        return telCaseManageService.queryPersonalCaseInfo(telPersonalCasePoolRequest);
    }

    /**
     * 查询所有案件池
     * @param telAllCasePoolRequest 请求参数
     * @param userModel 用户信息
     * @return PageInfo<TelAllCasePoolResponse>
     */
    @ApiOperation(value = "查询所有案件池", notes = "查询所有案件信息")
    @PostMapping(value = "/queryAllCaseInfo")
    public PageInfo<TelAllCasePoolResponse> queryAllCaseInfo(@RequestBody TelAllCasePoolRequestBase telAllCasePoolRequest,
                                                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        PageInfo<TelAllCasePoolResponse> pageInfo = telCaseManageService.queryAllCaseInfo(telAllCasePoolRequest, userModel);
        return pageInfo;
    }

    /**
     * 新的查询团队案件池
     * @param telTeamCasePoolRequest 请求参数
     * @return PageInfo<TelTeamCasePoolResponse>
     */
    @ApiOperation(value = "电催新查询团队案件池", notes = "电催查询团队案件信息")
    @PostMapping(value = "/newQueryTeamCaseInfo")
    public PageInfo<TelTeamCasePoolResponse> queryTeamCaseInfo(@RequestBody TelTeamCasePoolRequestBase telTeamCasePoolRequest) {
        return telCaseManageService.queryTeamCaseInfo(telTeamCasePoolRequest);
    }

}
