package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.ApplyErrorMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.*;

/**
 * @Author: jian.li
 * @Description: 申请返回
 * @Date 2018/11/6
 */
@Data
public class ApplyResponse {

    @ApiModelProperty(value = "消息列表")
    private List<MessageModel> messageModels;

    @ApiModelProperty(value = "0 拒绝 1 有提示  2 通过")
    private Integer status;

    @ApiModelProperty(value = "申请号")
    private String applyNo;

    private ApplyResponse() {
    }

    public static ApplyResponse createResponse(List<ApplyErrorMessage> rejectMessage, List<ApplyErrorMessage> promptMessage) {

        Set<String> rejectCaseSet = new HashSet<>();
        Map<String, Set<String>> rejectMap = new HashMap<>(16);
        for (ApplyErrorMessage errorMessage : rejectMessage) {
            Set<String> caseSet = rejectMap.get(errorMessage.getMessage());
            if (caseSet == null) {
                caseSet = new HashSet<>();
                rejectMap.put(errorMessage.getMessage(), caseSet);
            }
            caseSet.add(errorMessage.getCaseNumber());
            rejectCaseSet.add(errorMessage.getCaseNumber());
        }

        Map<String, Set<String>> promptMap = new HashMap<>(16);
        for (ApplyErrorMessage errorMessage : promptMessage) {
            if (rejectCaseSet.contains(errorMessage.getCaseNumber())) {
                continue;
            }
            Set<String> caseSet = promptMap.get(errorMessage.getMessage());
            if (caseSet == null) {
                caseSet = new HashSet<>();
                promptMap.put(errorMessage.getMessage(), caseSet);
            }
            caseSet.add(errorMessage.getCaseNumber());
        }
        ApplyResponse applyResponse = new ApplyResponse();
        applyResponse.dealData(rejectMap, promptMap);
        return applyResponse;
    }

    public static ApplyResponse createResponse() {
        ApplyResponse applyResponse = new ApplyResponse();
        applyResponse.setStatus(2);
        return applyResponse;
    }

    public static ApplyResponse returnApplyResponse(String applyNo) {
        ApplyResponse applyResponse = new ApplyResponse();
        applyResponse.setApplyNo(applyNo);
        return applyResponse;
    }

    private void dealData(Map<String, Set<String>> rejectMap, Map<String, Set<String>> promptMap) {
        if (!promptMap.isEmpty()) {
            status = 1;
        } else if (rejectMap.isEmpty()) {
            status = 2;
        } else {
            status = 0;
        }
        List<MessageModel> messageModelList = new ArrayList<>();
        rejectMap.forEach((k, v) -> messageModelList.add(new MessageModel(k, new ArrayList<>(v))));
        promptMap.forEach((k, v) -> messageModelList.add(new MessageModel(k, new ArrayList<>(v))));
        this.messageModels = messageModelList;
    }

    @Data
    private class MessageModel {

        private String message;

        private List<String> caseList;

        private MessageModel(String message, List<String> caseList) {
            this.message = message;
            this.caseList = caseList;
        }

    }

}
