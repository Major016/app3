package cn.caijiajia.collection.bo;

import lombok.Data;

/**
 * 一键多呼返回信息
 */
@Data
public class MultiCallResponse {

    private String callId;

    private String callStatus;

    private String caseNumber;

    private String codeStatus;
}
