package cn.caijiajia.aresplus.controller.outsource;

import cn.caijiajia.aresplus.application.service.outsource.OutsourceSyncService;
import cn.caijiajia.aresplus.dto.req.OutSourceBatchRecordFileRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Auther: xiaqun
 * @Description: 外包数据同步测试相关接口
 * @Date: 16:57 2020/12/27
 */

@RestController
@RequestMapping("/api/outsourceSync")
@Api(value = "委外生成文件接口")
public class OutsourceBatchController {
    private static final Logger log = LoggerFactory.getLogger(OutsourceBatchController.class);

    @Autowired
    private OutsourceSyncService outsourceSyncService;

    /**
     * 委外生成文件
     */
    @PostMapping("/syncOutsourceFile")
    @ApiOperation(value = "委外生成文件", notes = "委外生成文件")
    public CommonResult syncOutsourceFile(@RequestBody OutSourceBatchRecordFileRequest request) {
        //1、按照批次处理客户及对应订单数据 2、生成文件并同步至ftp
//        outsourceSyncService.syncOutsourceFile(request.getData());
        return new CommonResult(true, 200, "开始执行生成委外文件");
    }


}
