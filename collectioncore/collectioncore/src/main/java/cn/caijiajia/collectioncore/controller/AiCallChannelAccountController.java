package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.ChannelAccountAddRequest;
import cn.caijiajia.collectioncore.common.req.ChannelAccountUpdateRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelAccountResp;
import cn.caijiajia.collectioncore.common.resp.AiCallChannelResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.config.structmap.AiCallChannelAccountStructMapper;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallChannelAccount;
import cn.caijiajia.collectioncore.job.PredictCallCasePushJob;
import cn.caijiajia.collectioncore.service.aicall.AiCallChannelAccountService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 16:06
 */

@RestController
@RequestMapping
@Api(tags = "渠道账户服务")
public class AiCallChannelAccountController {

    @Autowired
    private AiCallChannelAccountService aiCallChannelAccountService;

    @Autowired
    private AiCallChannelAccountStructMapper aiCallChannelAccountStructMapper;

    @GetMapping("/channelAccount/{channelCode}")
    @ApiOperation(value = "根据渠道code查账户")
    public ResultDto<List<AiCallChannelAccountResp>> getChannelAccount(@PathVariable String channelCode) {

        ResultDto resultDto=new ResultDto();
        List<AiCallChannelAccountResp> aiCallChannelAccountRespList= aiCallChannelAccountService.getAccountByChannelCode(channelCode);
        if(CollectionUtil.isNotEmpty(aiCallChannelAccountRespList)) {
            resultDto.setData(aiCallChannelAccountRespList);
        }
        return resultDto;
    }


    @PostMapping("/channelAccount")
    @ApiOperation(value = "渠道账户添加")
    public ResultDto addChannelAccount(@RequestBody ChannelAccountAddRequest channelAccountAddRequest) {

        ResultDto resultDto=new ResultDto();
        AiCallChannelAccount aiCallChannelAccount=aiCallChannelAccountStructMapper.mapChannelAccountBo(channelAccountAddRequest);
        aiCallChannelAccount.setUpdatedBy(ParameterThreadLocal.getName());
        aiCallChannelAccount.setCreatedBy(ParameterThreadLocal.getName());
        if(aiCallChannelAccountService.addChannnelAccount(aiCallChannelAccount)<=0){
            resultDto.setCode(ErrorResponseConstant.ADD_CHANNEL_ACCOUNT_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.ADD_CHANNEL_ACCOUNT_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    @DeleteMapping("/channelAccount/{id}")
    @ApiOperation(value = "渠道删除")
    public ResultDto deleteChannel(@PathVariable Long id) {

        ResultDto resultDto=new ResultDto();
        int count= aiCallChannelAccountService.deleteChannnelAccountById(id,ParameterThreadLocal.getName());
        if(count<=0) {
            resultDto.setCode(ErrorResponseConstant.DELETE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.DELETE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }

    @PutMapping ("/channelAccount")
    @ApiOperation(value = "渠道账号编辑")
    public ResultDto updateChannelAccount(@RequestBody ChannelAccountUpdateRequest channelAccountUpdateRequest) {

        ResultDto resultDto=new ResultDto();
        AiCallChannelAccount aiCallChannelAccount=aiCallChannelAccountStructMapper.mapChannelAccountBoWtihUpdateRequest(channelAccountUpdateRequest);
        aiCallChannelAccount.setUpdatedBy(ParameterThreadLocal.getName());
        if(aiCallChannelAccountService.updateChannelAccount(aiCallChannelAccount)<=0){
            resultDto.setCode(ErrorResponseConstant.UPDATE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_CODE);
            resultDto.setMessage(ErrorResponseConstant.UPDATE_CHANNEL_ACCOUNT_FAIL_EXCEPTION_MSG);
        }
        return resultDto;
    }
}
