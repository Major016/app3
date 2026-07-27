package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.FeatureUpdateStatusReq;
import cn.fintecher.fplms.service.model.request.PortraitFeatureConfAddRequest;
import cn.fintecher.fplms.service.model.request.PortraitFeatureConfQueryRequest;
import cn.fintecher.fplms.service.model.request.PortraitFeatureConfUpdateRequest;
import cn.fintecher.fplms.service.model.response.FeatureTypeResponse;
import cn.fintecher.fplms.service.model.response.PortraitConfResponse;
import cn.fintecher.fplms.service.model.response.QueryPortraitResponse;
import cn.fintecher.fplms.service.model.result.ResEntity;
import cn.fintecher.fplms.service.service.PortraitFeatureConfService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;

/**
 * @author wdy
 * @date 2022-09-08
 */
@RestController
@RequestMapping("/api/portraitFeatureConfController")
@Api(value = "画像特征配置相关")
public class PortraitFeatureConfController {

    @Autowired
    private PortraitFeatureConfService featureConfService;

    @PostMapping("/add")
    @ApiOperation(value = "新增配置", notes = "新增配置")
    public ResEntity addPortraitFeatureConf(@RequestBody@Valid PortraitFeatureConfAddRequest confAddRequest,@ApiIgnore @CurrentOperator UserModel userModel){
        featureConfService.addPortraitFeatureConf(confAddRequest,userModel);
        return new ResEntity();
    }

    @PutMapping("/update")
    @ApiOperation(value = "修改配置", notes = "修改配置")
    public ResEntity updatePortraitFeatureConf(@RequestBody@Valid PortraitFeatureConfUpdateRequest confUpdateRequest, @ApiIgnore @CurrentOperator UserModel userModel){
        featureConfService.updatePortraitFeatureConf(confUpdateRequest,userModel);
        return new ResEntity();
    }

    @GetMapping("/queryPortrait/{id}")
    @ApiOperation(value = "查看画像配置", notes = "查看画像配置")
    public ResEntity<QueryPortraitResponse> queryPortraitById(@PathVariable Long id){
        QueryPortraitResponse queryPortraitResponse=featureConfService.queryPortraitById(id);
        return new ResEntity().setData(queryPortraitResponse);
    }

    @PostMapping("/list")
    @ApiOperation(value = "画像配置列表", notes = "画像配置列表")
    public ResponseEntity<Page<QueryPortraitResponse>> portraitFeatureConfList(@RequestBody@Valid PortraitFeatureConfQueryRequest request, Pageable pageable, @ApiIgnore @CurrentOperator UserModel userModel){
        Page<QueryPortraitResponse> portraitFeatureConfList = featureConfService.portraitFeatureConfList(request, pageable, userModel);
        return ResponseEntity.ok().body(portraitFeatureConfList);
    }

    /**
     * 用户画像信息
     *
     * @param uid       uid
     * @param userModel userModel
     * @return List<PortraitConfResponse>
     */
    @GetMapping("/queryPortraitList")
    @ApiOperation(value = "用户画像信息", notes = "用户画像信息")
    public ResEntity queryPortraitList(@RequestParam String uid, @ApiIgnore @CurrentOperator UserModel userModel) {
        List<PortraitConfResponse> responseList = featureConfService.queryPortraitList(uid, userModel.getSelectTenantCode());
        return new ResEntity().setData(responseList);
    }

    @GetMapping("/queryFeatureTypeList")
    @ApiOperation(value = "用户画像信息", notes = "用户画像信息")
    public ResEntity queryFeatureTypeList(){
        List<FeatureTypeResponse> responseList=featureConfService.queryFeatureTypeList();
        return new ResEntity().setData(responseList);
    }

    @PostMapping("/updateStatus")
    @ApiOperation(value = "切换状态", notes = "切换状态")
    public ResEntity updateStatus(@RequestBody FeatureUpdateStatusReq req, @ApiIgnore @CurrentOperator UserModel userModel){
        featureConfService.updateStatus(req,userModel);
        return new ResEntity();
    }

}
