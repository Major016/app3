package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.enums.TagLevel;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.TagResponse;
import cn.fintecher.fplms.entity.domain.UserTag;
import cn.fintecher.fplms.entity.domain.UserTagApply;
import cn.fintecher.fplms.service.model.request.AddUserTagRequest;
import cn.fintecher.fplms.service.model.request.FindAllTagsRequest;
import cn.fintecher.fplms.service.model.request.ModifyUserTagRequest;
import cn.fintecher.fplms.service.model.request.UpdateStatusRequest;
import cn.fintecher.fplms.service.service.UserTagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 标签相关接口
 * @Date: 6:13 下午 2020/11/17
 */

@RestController
@RequestMapping("/api/userTag")
@Api(value = "标签相关接口")
public class UserTagController {
    private static final Logger log = LoggerFactory.getLogger(UserTagController.class);

    @Autowired
    private UserTagService userTagService;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 新增标签
     */
    @PostMapping("/addTag")
    @ApiOperation(value = "新增标签", notes = "新增标签")
    public ResponseEntity<Void> addTag(@RequestBody @Valid AddUserTagRequest request,
                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to add tag,{}", request);
        userTagService.addTag(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 修改标签状态
     */
    @PutMapping("/updateStatus")
    @ApiOperation(value = "修改标签状态", notes = "修改标签状态")
    public ResponseEntity<Void> updateStatus(@RequestBody @Valid UpdateStatusRequest request,
                                             @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to update status,{}", request);
        userTagService.updateStatus(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 分页查询标签
     */
    @GetMapping("/findAllTags")
    @ApiOperation(value = "分页查询标签", notes = "分页查询标签")
    public ResponseEntity<Page<UserTag>> findAllTags(FindAllTagsRequest request,
                                                     Pageable pageable,
                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all tags,{}", request);
        request.setTenantCode(userModel.getSelectTenantCode());//从userModel中获取"默认租户编号"
        Page<UserTag> page = userTagService.findAllTags(request, pageable);
        return ResponseEntity.ok().body(page);
    }

    /**
     * 修改标签
     */
    @PutMapping("/modifyTag")
    @ApiOperation(value = "修改标签", notes = "修改标签")
    public ResponseEntity<Void> modifyTag(@RequestBody @Valid ModifyUserTagRequest request,
                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to modify tag,{}", request);
        userTagService.modifyTag(request, userModel);
        return ResponseEntity.ok().build();
    }

    /**
     * 查询所有生效标签
     */
    @GetMapping("/getEffectTags")
    @ApiOperation(value = "查询所有生效标签", notes = "查询所有生效标签")
    public ResponseEntity<List<TagResponse>> getEffectTags(@RequestParam(value = "tagLevel", required = false) TagLevel tagLevel,
                                                           @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to get effect tags,{}", tagLevel);
        List<TagResponse> list = userTagService.getEffectTags(tagLevel,userModel);
        return ResponseEntity.ok().body(list);
    }

    /**
     * 根据ID获取标签申请信息
     */
    @GetMapping("/getTagApplyById")
    @ApiOperation(value = "根据ID获取标签申请信息", notes = "根据ID获取标签申请信息")
    public ResponseEntity<UserTagApply> getTagApplyById(@RequestParam(value = "applyId") Long applyId,
                                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to get tag apply by id,{}", applyId);
        UserTagApply apply = userTagService.getTagApplyById(applyId);
        return ResponseEntity.ok().body(apply);
    }

    @GetMapping("/getTagApplyByTagId")
    @ApiOperation(value = "根据TagId获取标签申请信息", notes = "根据TagId获取标签申请信息")
    public ResponseEntity<Page<UserTagApply>> getTagApplyByTagId(@RequestParam(value = "id") Long id,Pageable pageable){
        log.debug("REST request to get tag apply by id,{}", id);
        Page<UserTagApply> applyList = userTagService.getTagApplyByTagId(id,pageable);
        return ResponseEntity.ok().body(applyList);
    }

    @ApiOperation(value = "根据TagId获取标签申请信息", notes = "根据TagId获取标签申请信息")
    @GetMapping("/effective/name/list")
    public CommonResult<List<String>> getEffectiveNameList(@ApiIgnore @CurrentOperator UserModel userModel) {
        return caseInfoFeignClient.getEffectiveNameList(userModel.getToken());
    }

}
