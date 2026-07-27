package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.TagLog;
import cn.fintecher.fplms.service.model.request.FindTagLogRequest;
import cn.fintecher.fplms.service.model.response.TagLogResponse;
import cn.fintecher.fplms.service.service.TagLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @Auther: xiaqun
 * @Description: 标签日志相关接口
 * @Date: 5:48 下午 2020/12/1
 */

@RestController
@RequestMapping("/api/tagLog")
@Api(value = "标签日志相关接口")
public class TagLogController {
    private static final Logger log = LoggerFactory.getLogger(TagLogController.class);

    @Autowired
    private TagLogService tagLogService;

    /**
     * 分页查询标签日志
     */
    @GetMapping("/findAllTagLogs")
    @ApiOperation(value = "分页查询标签日志", notes = "分页查询标签日志")

    public ResponseEntity<Page<TagLogResponse>> findAllTagLogs(FindTagLogRequest request,
                                                               Pageable pageable,
                                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to find all tag logs,{}", request);
        Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
        Pageable pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<TagLogResponse> page = tagLogService.findAllTagLogs(request, pageRequest,userModel);
        return ResponseEntity.ok().body(page);
    }
}
