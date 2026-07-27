package cn.fintecher.fplms.service.service.caseimport;

import cn.fintecher.fplms.service.model.request.CaseImportManualRequest;
import cn.fintecher.fplms.service.model.response.CaseImportManualResponse;

public interface CaseImportService {
    CaseImportManualResponse caseToManual(CaseImportManualRequest request);
}
