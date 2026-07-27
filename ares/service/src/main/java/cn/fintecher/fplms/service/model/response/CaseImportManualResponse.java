package cn.fintecher.fplms.service.model.response;

import lombok.Data;

@Data
public class CaseImportManualResponse {
    private String bizNo;
    private int code;
    private String message;

    public static CaseImportManualResponse success(String bizNo) {
        CaseImportManualResponse caseImportManualResponse = new CaseImportManualResponse();
        caseImportManualResponse.setCode(200);
        caseImportManualResponse.setMessage("成功");
        caseImportManualResponse.setBizNo(bizNo);
        return caseImportManualResponse;
    }

    public static CaseImportManualResponse error(String bizNo, int code, String message) {
        CaseImportManualResponse caseImportManualResponse = new CaseImportManualResponse();
        caseImportManualResponse.setCode(code);
        caseImportManualResponse.setMessage(message);
        caseImportManualResponse.setBizNo(bizNo);
        return caseImportManualResponse;
    }

}
