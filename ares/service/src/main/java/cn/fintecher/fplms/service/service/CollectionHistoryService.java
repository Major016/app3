package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.riskfeaturecube.common.utils.PageBean;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.feign.CollectionCoreFeignClient;
import cn.fintecher.fplms.service.feign.KnowledgebaseClient;
import cn.fintecher.fplms.service.model.request.AiCallRecordOutRequest;
import cn.fintecher.fplms.service.model.request.AiCallRecordRequest;
import cn.fintecher.fplms.service.model.response.AiCallRecordOutResponse;
import cn.fintecher.fplms.service.model.response.AiCallRecordResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.utils.FeignClientUtils;
import feign.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 催收历史
 *
 * @author shijianpeng
 */
@Service
public class CollectionHistoryService {
    @Resource
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private CollectionCoreFeignClient collectionCoreFeignClient;
    @Resource
    private Configs configs;

    @Autowired
    private KnowledgebaseClient knowledgebaseClient;

    /**
     * 获取Ai催记
     *
     * @param aiCallRecordRequest req
     * @return AiCallRecordResponse
     */
    public AiCallRecordResponse getAiCallRecord(AiCallRecordRequest aiCallRecordRequest) {
        AiCallRecordOutRequest aiCallRecordOutRequest = this.getAiCallRecordOutRequest(aiCallRecordRequest);
        AiCallRecordOutResponse aiCallRecordOutResponse = collectionCoreFeignClient.getAiCallRecord(aiCallRecordOutRequest);
        return this.assembleAiCallRecordResponse(aiCallRecordOutRequest, aiCallRecordOutResponse);
    }

    /**
     * 获取AI催记外部请求参数
     *
     * @param aiCallRecordRequest req
     * @return AiCallRecordOutRequest req
     */
    private AiCallRecordOutRequest getAiCallRecordOutRequest(AiCallRecordRequest aiCallRecordRequest) {
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(aiCallRecordRequest.getCustNo());
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "案件不存在");
        }
        if (caseInfo.getUid() == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "Uid为空");
        }
        AiCallRecordOutRequest aiCallRecordOutRequest = new AiCallRecordOutRequest();
        aiCallRecordOutRequest.setUid(caseInfo.getUid());
        aiCallRecordOutRequest.setCallBeginTime(aiCallRecordRequest.getCollectionStartAt());
        aiCallRecordOutRequest.setCallEndTime(aiCallRecordRequest.getCollectionEndAt());
        aiCallRecordOutRequest.setCommunicationResult(StringUtils.isBlank(aiCallRecordRequest.getCollectionStatus()) ?
                Collections.emptyList() : Collections.singletonList(aiCallRecordRequest.getCollectionStatus()));
        aiCallRecordOutRequest.setStatus(Collections.singletonList(Constant.DONE_STATUS_CODE));
        aiCallRecordOutRequest.setPageNo(aiCallRecordRequest.getCurrentPage());
        aiCallRecordOutRequest.setPageSize(aiCallRecordRequest.getPageSize());
        aiCallRecordOutRequest.setSortCondition(AiCallRecordOutRequest.SortCondition.CALL_TIME.getCode());
        return aiCallRecordOutRequest;
    }


    /**
     * 组装AI催记响应结果
     *
     * @param aiCallRecordOutRequest  req
     * @param aiCallRecordOutResponse res
     * @return AiCallRecordResponse
     */
    private AiCallRecordResponse assembleAiCallRecordResponse(AiCallRecordOutRequest aiCallRecordOutRequest, AiCallRecordOutResponse aiCallRecordOutResponse) {
        PageBean<AiCallRecordOutResponse.AiCallRecordDto> aiCallRecordDtoPageBean;
        AiCallRecordResponse aiCallRecordResponse = new AiCallRecordResponse();
        if (aiCallRecordOutResponse == null || (aiCallRecordDtoPageBean = aiCallRecordOutResponse.getData()) == null) {
            aiCallRecordResponse.setRecordTotalCount(0L);
            aiCallRecordResponse.setPageSize(aiCallRecordOutRequest.getPageSize());
            aiCallRecordResponse.setInfoList(Collections.emptyList());
            return aiCallRecordResponse;
        }
        aiCallRecordResponse.setRecordTotalCount(aiCallRecordDtoPageBean.getTotal());
        aiCallRecordResponse.setPageSize(aiCallRecordOutRequest.getPageSize());
        aiCallRecordResponse.setInfoList(Optional.ofNullable(aiCallRecordDtoPageBean.getList()).flatMap(list -> Optional.ofNullable(this.assembleInfoList(list))).orElse(Collections.emptyList()));
        return aiCallRecordResponse;
    }


    /**
     * 组装AI催记
     *
     * @param aiCallRecordDtoList list
     * @return List<AiCallRecordResponse.Info>
     */
    private List<AiCallRecordResponse.Info> assembleInfoList(List<AiCallRecordOutResponse.AiCallRecordDto> aiCallRecordDtoList) {
        final Map<String, String> aiCallRecordAnswerStatusMap = configs.getAiCallRecordAnswerStatus();
        final Map<String, String> aiCallRecordCommunicationResultMap = configs.getAiCallRecordCommunicationResult();
        return aiCallRecordDtoList.stream().map(aiCallRecordDto -> {
            AiCallRecordResponse.Info info = new AiCallRecordResponse.Info();
            info.setCollectionType(Constant.COLLECTION_TYPE_DESC);
            String communicationResultDesc = Optional.ofNullable(aiCallRecordDto.getCommunicationResult())
                    .flatMap(communicationResult -> Optional.ofNullable(aiCallRecordCommunicationResultMap.get(communicationResult)))
                    .orElse(StringUtils.EMPTY);
            String answerStatusDesc = Optional.ofNullable(aiCallRecordDto.getAnswerStatus())
                    .flatMap(answerStatus -> Optional.ofNullable(aiCallRecordAnswerStatusMap.get(answerStatus)))
                    .orElse(Constant.OTHER);
            String collectionStatusDesc = communicationResultDesc.concat(Constant.CONNECT_EN).concat(answerStatusDesc);
            info.setCollectionStatus(collectionStatusDesc);
            info.setCollectionAt(aiCallRecordDto.getCallTime());
            info.setContactsTelphone(aiCallRecordDto.getMobile());
            info.setTag(aiCallRecordDto.getCustomTag());
            info.setSourceName(aiCallRecordDto.getChannelName());
            info.setBizSerial(aiCallRecordDto.getBizSerial());
            info.setIsPlay(StringUtils.isNotBlank(aiCallRecordDto.getRecordLocalUrl()) ? Boolean.TRUE : Boolean.FALSE);
            info.setCallSerial(aiCallRecordDto.getCallSerial());
            return info;
        }).collect(Collectors.toList());
    }

    public void queryAiCallRecordFile(String bizSerial, HttpServletResponse response) {
        Response res = knowledgebaseClient.recordPlay(bizSerial);
        FeignClientUtils.feignResp2ServletResp(res, response);
    }
}
