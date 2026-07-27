package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.CustomFollowDetail;
import cn.fintecher.fplms.service.model.request.CustomFollowRequest;
import cn.fintecher.fplms.service.model.request.IdRequest;
import cn.fintecher.fplms.service.model.response.CustomFollowResponse;
import cn.fintecher.fplms.service.service.CustomFollowService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.io.IOException;

/**
 * @Author: chenxiang.xuan
 * @Date: 2021/3/18
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api/CustomFollowController")
@Api(value = "案件管理-自定义出入催管理")
public class CustomFollowController {
    private static final Logger logger = LoggerFactory.getLogger(CustomFollowController.class);

    @Autowired
    private CustomFollowService customFollowService;

    @ApiOperation(value = "自定义出入催查询列表", notes = "自定义出入催查询列表")
    @GetMapping(value = "/findAllByPage")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "int", paramType = "query",
                    value = "页数 (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "int", paramType = "query",
                    value = "每页大小."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "依据什么排序: 属性名(,asc|desc). ")
    })
    public ResponseEntity<Page<CustomFollowDetail>> personalCasePool(Pageable pageable, CustomFollowRequest request,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get personalCasePool");
        Page<CustomFollowDetail> result = customFollowService.findAllByPage(pageable, request, userModel);
        return ResponseEntity.ok().body(result);
    }


    @ApiOperation(value = "自定义出入催管理-导入入催模板", notes = "自定义出入催管理-导入入催模板")
    @GetMapping(value = "/importFollowInTemplate")
    public ResponseEntity<CustomFollowResponse> importFollowInTemplate(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to importFollowInTemplate : {}", "");
        return ResponseEntity.ok().body(customFollowService.importFollowInTemplate(request.getId(), userModel));
    }

    @ApiOperation(value = "自定义出入催管理-导入出催模板", notes = "自定义出入催管理-导入出催模板")
    @GetMapping(value = "/importFollowOutTemplate")
    public ResponseEntity<CustomFollowResponse> importFollowOutTemplate(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to importFollowOutTemplate : {}", "");
        return ResponseEntity.ok().body(customFollowService.importFollowOutTemplate(request.getId(), userModel));
    }

    @ApiOperation(value = "自定义出入催管理-下载入催模板", notes = "自定义出入催管理-下载入催模板")
    @GetMapping(value = "/downLoadFollowInTemplate")
    public ResponseEntity<String> downLoadFollowInTemplate(@ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        return ResponseEntity.ok().body(customFollowService.downLoadFollowInTemplate());
    }

    @ApiOperation(value = "自定义出入催管理-下载出催模板", notes = "自定义出入催管理-下载出催模板")
    @GetMapping(value = "/downLoadFollowOutTemplate")
    public ResponseEntity<String> downLoadFollowOutTemplate(@ApiIgnore @CurrentOperator UserModel userModel) throws IOException {
        return ResponseEntity.ok().body(customFollowService.downLoadFollowOutTemplate());
    }

    @PostMapping("/followIn")
    @ApiOperation(value = "新增入催数据", notes = "新增入催数据")
    public ResponseEntity<CustomFollowResponse> followIn(@RequestBody CustomFollowRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add date strategy ,{}", request);
        return ResponseEntity.ok().body(customFollowService.followIn(request, userModel));
    }

    @PostMapping("/followOut")
    @ApiOperation(value = "新增出催数据", notes = "新增出催数据")
    public ResponseEntity<CustomFollowResponse> followOut(@RequestBody CustomFollowRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add date strategy ,{}", request);
        return ResponseEntity.ok().body(customFollowService.followOut(request, userModel));
    }

    @PostMapping("/searchFollowIn")
    @ApiOperation(value = "搜索入催数据", notes = "搜索入催数据")
    public ResponseEntity<CustomFollowResponse> searchFollowIn(@RequestBody CustomFollowRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add date strategy ,{}", request);
        return ResponseEntity.ok().body(customFollowService.searchFollowIn(request, userModel));
    }

    @PostMapping("/deleteFollowIn")
    @ApiOperation(value = "删除入催数据", notes = "删除入催数据")
    public ResponseEntity<CustomFollowResponse> deleteFollowIn(@RequestBody CustomFollowRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add date strategy ,{}", request);
        return ResponseEntity.ok().body(customFollowService.deleteFollowIn(request, userModel));
    }

    @PostMapping("/refreshFollowIn")
    @ApiOperation(value = "重置入催数据", notes = "重置入催数据")
    public ResponseEntity<CustomFollowResponse> refreshFollowIn(@RequestBody CustomFollowRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add date strategy ,{}", request);
        return ResponseEntity.ok().body(customFollowService.refreshFollowIn(request, userModel));
    }

    @GetMapping("/deleteById")
    @ApiOperation(value = "根据主键删除", notes = "根据主键删除")
    public ResponseEntity<CustomFollowResponse> deleteById(IdRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to add date strategy ,{}", request);
        return ResponseEntity.ok().body(customFollowService.deleteById(request, userModel));
    }
}
