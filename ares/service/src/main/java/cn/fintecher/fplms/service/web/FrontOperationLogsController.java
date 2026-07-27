package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * @Auther: jpp
 * @Description: 前端日志操作
 */

@RestController
@RequestMapping("/api/frontOperationLogs")
@Api(value = "前端接口日志")
public class FrontOperationLogsController {
    private static final Logger log = LoggerFactory.getLogger(FrontOperationLogsController.class);


    /**
     * 日志输出
     */
    @GetMapping("/addLog")
    @ApiOperation(value = "日志输出", notes = "日志输出")
    public ResponseEntity<Void> addAdjustType(@RequestParam(value = "content") String content,
                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        log.info("经办:{}.内容：{}", userModel,content);
        return ResponseEntity.ok().build();
    }

    /**
     * 日志输出
     */
    @GetMapping("/addLogV2")
    @ApiOperation(value = "日志输出v2", notes = "日志输出v2")
    public ResponseEntity<Void> addLogV2(@RequestParam(value = "content") String content) {
        log.info("内容：{}",content);
        return ResponseEntity.ok().build();
    }

}
