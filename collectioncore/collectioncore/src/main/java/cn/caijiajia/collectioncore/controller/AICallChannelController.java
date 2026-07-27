package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.ChannelAddRequest;
import cn.caijiajia.collectioncore.common.req.ChannelUpdateRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.structmap.AicallChannelStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannel;
import cn.caijiajia.collectioncore.service.aicall.AICallChannelService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/7 16:06
 */

@RestController
@RequestMapping
@Api(tags = "渠道商服务")
public class AICallChannelController {


    @Autowired
    private AICallChannelService aiCallChannelService;

    @Autowired
    private AicallChannelStructMapper aicallChannelStructMapper;

    /**
     * 添加频道
     *
     * @param requestDto 请求 DTO
     * @return 结果 DTO
     */
    @PostMapping("/channel")
    @ApiOperation(value = "渠道商添加")
    public ResultDto addChannel(@RequestBody  ChannelAddRequest requestDto) {

        ResultDto resultDto=new ResultDto();
        AiCallChannel aiCallChannel=aicallChannelStructMapper.mapChannelBo(requestDto);
        aiCallChannel.setUpdatedBy(ParameterThreadLocal.getName());
        aiCallChannel.setCreatedBy(ParameterThreadLocal.getName());
        if(aiCallChannelService.addChannnel(aiCallChannel)<=0){
            resultDto.setCode(ErrorResponseConstant.ADD_CHANNEL_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.ADD_CHANNEL_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    /**
     * 获取频道
     *
     * @param channelCode 频道代码
     * @return 结果 dto< AI Call Channel resp>
     */
    @GetMapping("/aiCallChannel/{channelCode}")
    @ApiOperation(value = "渠道查询")
    public ResultDto<AiCallChannelResp> getChannel(@PathVariable String channelCode) {

        ResultDto resultDto=new ResultDto();
        AiCallChannelResp aiCallChannelResp= aiCallChannelService.getChannel(channelCode);
        if(Objects.nonNull(aiCallChannelResp)) {
            resultDto.setData(aiCallChannelResp);
        }
        return resultDto;
    }

    /**
     * 删除频道
     *
     * @param channelCode 频道代码
     * @return 结果 DTO
     */
    @DeleteMapping("/aiCallChannel/{channelCode}")
    @ApiOperation(value = "渠道删除")
    public ResultDto deleteChannel(@PathVariable String channelCode) {

        ResultDto resultDto=new ResultDto();
        int count= aiCallChannelService.deleteChannnelByChannelCode(channelCode,ParameterThreadLocal.getName());
        if(count<=0) {
            resultDto.setCode(ErrorResponseConstant.DELETE_CHANNEL_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DELETE_CHANNEL_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    /**
     * 更新频道
     *
     * @param channelUpdateRequest 频道更新请求
     * @return 结果 DTO
     */
    @PutMapping("/aiCallChannel")
    @ApiOperation(value = "渠道编辑")
    public ResultDto updateChannel(@RequestBody ChannelUpdateRequest channelUpdateRequest) {

        ResultDto resultDto=new ResultDto();
        AiCallChannel aiCallChannel=aicallChannelStructMapper.mapChannelBoWithChannelUpdateRequest(channelUpdateRequest);
        aiCallChannel.setUpdatedBy(ParameterThreadLocal.getName());
        if(aiCallChannelService.updateChannel(aiCallChannel)<=0){
            resultDto.setCode(ErrorResponseConstant.UPDATE_CHANNEL_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.UPDATE_CHANNEL_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    /**
     * 查询供应商列表
     * @param tenant 租户 DH or DX
     * @return 供应商列表
     */
    @GetMapping("/aiCallChannel/queryAllChannel")
    @ApiOperation(value = "渠道查询")
    public ResultDto<List<AiCallChannelResp>> getChannelByTenant(@RequestParam(required = false) String tenant) {
        ResultDto resultDto=new ResultDto();
        List<AiCallChannelResp> aiCallChannelResps= aiCallChannelService.getAllChannel(tenant);
        if(Objects.nonNull(aiCallChannelResps)) {
            resultDto.setData(aiCallChannelResps);
        }
        return resultDto;
    }

    /**
     * 新增模版配置查询供应商列表
     * @param tenant 租户 DH or DX
     * @return 供应商列表
     */
    @GetMapping("/aiCallChannel/queryTemplateChannel")
    @ApiOperation(value = "模版配置可选渠道查询")
    public ResultDto<List<AiCallChannelResp>> getTemplateChannelByTenant(@RequestParam(required = false) String tenant) {
        ResultDto resultDto=new ResultDto();
        List<AiCallChannelResp> aiCallChannelResps= aiCallChannelService.getAllChannelByFilter(tenant);
        if(Objects.nonNull(aiCallChannelResps)) {
            resultDto.setData(aiCallChannelResps);
        }
        return resultDto;
    }


}
