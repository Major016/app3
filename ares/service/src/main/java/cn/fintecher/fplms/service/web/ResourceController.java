package cn.fintecher.fplms.service.web;


import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.model.request.ResourceCreateRequest;
import cn.fintecher.fplms.service.model.request.ResourceModelRequestBase;
import cn.fintecher.fplms.service.model.response.ResourceModelResponse;
import cn.fintecher.fplms.service.service.ResourceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 18:13
 * @Description:
 */

@RestController
@RequestMapping("/api/resourceController")
@Api(value = "资源管理")
public class ResourceController {

    private static final Logger logger = LoggerFactory.getLogger(ResourceController.class);
    @Autowired
    private ResourceService resourceService;

    @ApiOperation(value = "获取资源信息", notes = "获取资源信息")
    @GetMapping(value = "/getResourceAll")
    public ResponseEntity<List<ResourceModelResponse>> getResourceAll() {
        List<ResourceModelResponse> list = resourceService.getResourceAll();
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "获取资源信息分页", notes = "获取资源信息分页")
    @GetMapping(value = "/getResourceAllPage")
    public ResponseEntity<Page<ResourceModelResponse>> getResourceAllPage(@CurrentOperator UserModel userModel, Pageable pageable,
                                                                          @ApiParam ResourceModelRequestBase resourceModelRequest) {
        Page<ResourceModelResponse> page = resourceService.getResourceAllPage(userModel, pageable, resourceModelRequest);
        return ResponseEntity.ok().body(page);
    }

    @ApiOperation(value = "新建资源", notes = "新建资源")
    @PostMapping(value = "/createResource")
    public ResponseEntity<Void> createResource(@CurrentOperator UserModel userModel, @RequestBody ResourceCreateRequest resourceModelRequest) {
        resourceService.createResource(userModel, resourceModelRequest);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "删除资源", notes = "删除资源")
    @DeleteMapping(value = "/deleteResourceById")
    public ResponseEntity<Void> deleteResourceById(@CurrentOperator UserModel userModel, @RequestParam("id") Long id) {
        resourceService.deleteResourceById(userModel, id);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 获取所有需要验证的资源
     * @return
     */
    @ApiOperation(value = "获取所有需要验证的资源", notes = "获取所有不需要验证的资源")
    @GetMapping(value = "/getAuthenticationResource")
    public ResponseEntity<Void> getAuthenticationResource() {
        resourceService.cacheResourceToRedis();
        return ResponseEntity.ok().body(null);
    }
}
