package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.ReasonCode;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.model.request.ModifyUserRequestBase;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

/**
 *  @author: qijigui
 * @Date: 2018-10-25 10:41
 * @Description:
 */

@Service("caseInfoRecordResource")
public class CaseInfoRecordResource {

    @Autowired
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Autowired
    DepartmentRepository departmentRepository;

    public Boolean existCaseInfoByUserId(@RequestParam Long userId) {
        return caseInfoRecordRepository.exists(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userId).or(QCaseInfoRecord.caseInfoRecord.assistCollectorId.eq(userId)));
    }

    public Boolean existCaseInfoByDeptId(@RequestParam Long deptId) {
        return caseInfoRecordRepository.exists(QCaseInfoRecord.caseInfoRecord.deptId.eq(deptId));
    }

    public void updateCaseInfoRecordDept(ModifyUserRequestBase modifyUserRequest){
        Long deptId = modifyUserRequest.getDeptId();
        departmentRepository.findById(deptId);
    }

}
