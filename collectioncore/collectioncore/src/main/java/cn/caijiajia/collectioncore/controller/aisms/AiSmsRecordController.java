package cn.caijiajia.collectioncore.controller.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.config.structmap.aisms.AiSmsRecordStructMapper;
import cn.caijiajia.collectioncore.service.aisms.AiSmsRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 交互式短信流水控制器
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/24 17:12
 */

@Api(tags = "交互式短信服务")
@RestController
public class AiSmsRecordController {

    @Autowired
    private AiSmsRecordStructMapper aiSmsRecordStructMapper;

    @Autowired
    private AiSmsRecordService aiSmsRecordService;

    /**
     * 交互式短信流水分页查询接口
     * @param condition 分页查询条件
     * @return 数据
     */
    @PostMapping("/ai/sms/record/page")
    @ApiOperation("根据条件查询交互短信流水记录")
    public ResultDto<PageBean<AiSmsRecordListResp>> getRecord(@RequestBody @Validated AiSmsRecordQueryRequest condition) {
        ResultDto<PageBean<AiSmsRecordListResp>> resultDto = new ResultDto<>();
        PageBean<AiSmsRecordListResp> aiSmsRespPageBean = aiSmsRecordService.getAiSmsRecord(condition);
        resultDto.setData(aiSmsRespPageBean);
        return resultDto;
    }

    /**
     * 查询交互短信详细信息以及会话上下文数据
     * @param id id
     * @return 数据
     */
    @GetMapping("/ai/sms/record/detail")
    @ApiOperation("根据条件查询交互短信详细信息以及会话上下文数据")
    public ResultDto<AiSmsRecordDetailResp> getRecordDetail(@RequestParam(value = "id", required = true) Long id) {
        ResultDto<AiSmsRecordDetailResp> resultDto = new ResultDto<>();
        AiSmsRecordDetailResp aiSmsDetailBean = aiSmsRecordService.getAiSmsRecordDetail(id);
        resultDto.setData(aiSmsDetailBean);
        return resultDto;
    }
}
