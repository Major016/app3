package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.ares.AddLogRequest;
import cn.caijiajia.collection.form.CommonResult;
import cn.caijiajia.collection.service.ManualOperateService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

/**
 * 用于手动操作
 * Created by xxx on 2021/04/26.
 */
@RestController
@RequestMapping(value = "/manual")
@Slf4j
public class ManualOperateController {

    @Autowired
    private ManualOperateService manualOperateService;

    /**
     *
     * 手动切换队列执行补偿操作
     * @param queueId
     * @return
     */
    @RequestMapping(value = "/upload/{queueId}", method = RequestMethod.POST)
    public Object manualUpload(@PathVariable String queueId, HttpServletResponse response) throws Exception {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    manualOperateService.manualUpload(queueId);
                }
            }).start();
        } catch (Exception e) {
            log.error("调用手动切换队列执行补偿操作出错={}", e);
            return new CommonResult(false, 500, "执行失败");
        }
        return new CommonResult(true, 200, "执行成功");
    }

    /**
     * 日志输出
     */
    @PostMapping("/addLog")
    @ApiOperation(value = "ARESUI日志输出", notes = "日志输出POST")
    public ResponseEntity<Void> aresUiAddLog(@RequestBody AddLogRequest request) {
        log.info("内容：{}",request.getContent());
        return ResponseEntity.ok().build();
    }



}
