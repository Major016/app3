package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.service.model.request.CaseDistributeRequest;
import cn.fintecher.fplms.service.model.request.RobCasesQueryRequestBaseBase;
import cn.fintecher.fplms.service.model.response.RobCaseResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.resource.DepartmentResource;
import com.querydsl.core.BooleanBuilder;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

/**
 * @author
 */
@Service
public class RobCaseService {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private DepartmentResource managementClient;

    @Autowired
    private ModelMapper modelMapper;

    public void distributeRobCase(CaseDistributeRequest caseDistributeRequest, UserModel userModel) {
        List<CaseInfoRecord> caseInfoRecords = caseInfoRecordRepository.findAllById(caseDistributeRequest.getCaseIds());
        caseInfoRecords.forEach(caseInfoRecord -> {
            caseInfoRecord.setDistributeTime(new Date());
            //协催
            caseInfoRecord.setAssistCollectorId(null);
            caseInfoRecord.setAssistCollectorRealName(null);

            //催收员
            caseInfoRecord.setDeptId(null);
            caseInfoRecord.setCurrentCollectorId(null);
            caseInfoRecord.setCurrentCollectorRealName(null);
        });
        caseInfoRecordRepository.saveAll(caseInfoRecords);
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.RobCaseResponse>
     * @Author fan.cheng
     * 功能描述: 抢案案件查询
     * 方法名:<robCasesQuery>
     * @Date 2019/9/2 15:54
     * @Param [pageable, robCasesQueryRequest, userModel]
     **/
    public Page<RobCaseResponse> robCasesQuery(Pageable pageable, RobCasesQueryRequestBaseBase robCasesQueryRequest, UserModel userModel) {
        // 处理多法人
        BooleanBuilder builder = robCasesQueryRequest.generateCaseSearchQueryBuilder();
        Page<CaseInfoRecord> caseInfoPage = caseInfoRecordRepository.findAll(builder,pageable);
        Type type = new TypeToken<List<RobCaseResponse>>() {
        }.getType();
        List<RobCaseResponse> robCaseResponses = modelMapper.map(caseInfoPage.getContent(), type);
        for (RobCaseResponse robCaseResponse : robCaseResponses) {
            robCaseResponse.setDepartmentName(managementClient.getDepartmentById(robCaseResponse.getDeptId()).getDeptName());
        }
        return new PageImpl<>(robCaseResponses, caseInfoPage.getPageable(), caseInfoPage.getTotalElements());

    }
}
