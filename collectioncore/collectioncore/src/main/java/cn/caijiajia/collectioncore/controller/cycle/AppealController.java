package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.common.req.cycle.AppealCallbackRequest;
import cn.caijiajia.collectioncore.common.req.cycle.AppealRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.structmap.cycle.AppealStructMapper;
import cn.caijiajia.collectioncore.domain.bo.AppealBo;
import cn.caijiajia.collectioncore.domain.bo.AppealCallbackBo;
import cn.caijiajia.collectioncore.service.cycle.AppealService;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/04
 */
@RestController
@RequestMapping("/cycle")
@Api(tags = "申诉")
@Slf4j
public class AppealController {

    @Autowired
    private AppealStructMapper appealStructMapper;

    @Autowired
    private AppealService appealService;

    /**
     * 发起申诉
     * @param appealRequest 请求参数
     * @return 申诉结果
     * @throws IOException 异常
     */
    @PostMapping("/appeal")
    @ApiOperation(value = "发起申诉")
    public ResultDto<Object> appeal(@RequestBody @Validated AppealRequest appealRequest) throws IOException {
        log.info("appeal body:[{}]", JSON.toJSONString(appealRequest));
        AppealBo appealBo = appealStructMapper.mapAppealBo(appealRequest);
        return appealService.appeal(appealBo);
    }

    @GetMapping("/appeal/{id}/{checklist_id}/{tenant}")
    @ApiOperation(value = "查询申诉单详情")
    public ResultDto<Object> queryAppealDetail(@PathVariable String id, @PathVariable String checklist_id, @PathVariable String tenant) {
        log.info("queryAppealDetail id[{}],checklist_id[{}],tenant[{}]", id, checklist_id, tenant);
        return appealService.queryAppealDetail(id, checklist_id, tenant);
    }

    @PostMapping("/appeal/callback")
    @ApiOperation(value = "客服申诉结果回调")
    public ResultDto<Object> kfAppealCallback(@RequestBody @Validated AppealCallbackRequest appealCallbackRequest) {
        log.info("kfAppealCallback body:[{}]", JSON.toJSONString(appealCallbackRequest));
        AppealCallbackBo appealCallbackBo = appealStructMapper.mapAppealCallbackBo(appealCallbackRequest);
        return appealService.kfAppealCallback(appealCallbackBo);
    }

}
