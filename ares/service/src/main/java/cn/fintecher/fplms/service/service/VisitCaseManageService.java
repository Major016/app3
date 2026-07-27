package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.CasePage;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import com.querydsl.core.BooleanBuilder;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.List;

/**
 * @program: fplms-server
 * @description: 外访案件管理
 * @author: fan.cheng
 * @create: 2019/8/21 16:31
 */
@Service("visitCaseManageService")
public class VisitCaseManageService {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.VisitWaitDistributionResponse>
     * @Author fan.cheng
     * 功能描述: <br>
     * <外访案件待分配查询>
     * @Date 2019/8/21 16:34
     * @Param [pageable, visitWaitDistributionRequest, userModel]
     **/
    public Page<VisitWaitDistributionResponse> visitWaitDistribution(Pageable pageable, VisitWaitDistributionRequestBaseBase visitWaitDistributionRequest, UserModel userModel) {
        // 处理多法人
        BooleanBuilder queryBuilder = visitWaitDistributionRequest.generateCaseSearchQueryBuilder();
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(queryBuilder, pageable);
        Type type = new TypeToken<List<VisitWaitDistributionResponse>>() {
        }.getType();
        List<VisitWaitDistributionResponse> visitWaitDistributionResponseList = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(visitWaitDistributionResponseList, search.getPageable(), search.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.VisitPersonalCasePoolResponse>
     * @Author fan.cheng
     * 功能描述: <br>
     * <外访个人案件池查询>
     * @Date 2019/8/21 17:41
     * @Param [pageable, visitPersonalCasePoolRequest, userModel]
     **/
    public Page<VisitPersonalCasePoolResponse> visitPersonalCasePool(Pageable pageable, VisitPersonalCasePoolRequestBaseBase visitPersonalCasePoolRequest, UserModel userModel) {
        //个人案件池的排序，新案根据进入催收系统的时间，按照进入系统时间由远到近显示，然后显示在催案件距离上一次跟进时间距离当前时间由远到近展示。如果时间相同按照金额由大到小排序
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        // 处理多法人
        BooleanBuilder queryBuilder = visitPersonalCasePoolRequest.generateCaseSearchQueryBuilder();
        // 数据权限
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(queryBuilder, pageable);

        List<VisitPersonalCasePoolResponse> visitPersonalCasePoolResponseList = modelMapper.map(search.getContent(), new TypeToken<List<VisitPersonalCasePoolResponse>>() {
        }.getType());
        return new CasePage<>(visitPersonalCasePoolResponseList, search.getPageable(), search.getTotalElements());
    }

    public Page<VisitTeamCasePoolResponse> visitTeamCasePool(Pageable pageable, VisitTeamCasePoolRequestBaseBase visitTeamCasePoolRequest, UserModel userModel) {
        //团队案件池的排序，新案根据进入催收系统的时间，按照进入系统时间由远到近显示，然后显示在催案件距离上一次跟进时间距离当前时间由远到近展示。如果时间相同按照金额由大到小排序
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        // 处理多法人
        BooleanBuilder queryBuilder = visitTeamCasePoolRequest.generateCaseSearchQueryBuilder();
        // 数据权限
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.deptId.eq(userModel.getDeptId()))
                .or(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()));
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(queryBuilder,pageable);
        Type type = new TypeToken<List<VisitTeamCasePoolResponse>>() {
        }.getType();
        List<VisitTeamCasePoolResponse> visitWaitDistributionResponseList = modelMapper.map(search.getContent(), type);
        return new CasePage<>(visitWaitDistributionResponseList, search.getPageable(), search.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.VisitPauseCasePoolResponse>
     * @Author fan.cheng
     * 功能描述: 外访停催案件池查询列表
     * 方法名:<visitPauseCasePool>
     * @Date 2019/9/3 9:39
     * @Param [pageable, visitPauseCasePoolRequest, userModel]
     **/
    public Page<VisitPauseCasePoolResponse> visitPauseCasePool(Pageable pageable, VisitPauseCasePoolRequestBaseBase visitPauseCasePoolRequest, UserModel userModel) {
        //按照停催到期时间倒序排序
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        // 处理多法人
        BooleanBuilder queryBuilder = visitPauseCasePoolRequest.generateCaseSearchQueryBuilder();
        // 数据权限
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.deptId.eq(userModel.getDeptId()));
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(queryBuilder,pageable);
        Type type = new TypeToken<List<VisitPauseCasePoolResponse>>() {
        }.getType();
        List<VisitPauseCasePoolResponse> visitPauseCasePoolResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(visitPauseCasePoolResponses, search.getPageable(), search.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.VisitRecoverCasePoolResponse>
     * @Author fan.cheng
     * 功能描述: 外访回收案件池查询列表
     * 方法名:<visitRecoverCasePool>
     * @Date 2019/9/3 9:53
     * @Param [pageable, visitRecoverCasePoolRequest, userModel]
     **/
    public Page<VisitRecoverCasePoolResponse> visitRecoverCasePool(Pageable pageable, VisitRecoverCasePoolRequestBaseBase visitRecoverCasePoolRequest, UserModel userModel) {
        // 处理多法人
        BooleanBuilder queryBuilder = visitRecoverCasePoolRequest.generateCaseSearchQueryBuilder();
        // 数据权限
//        queryBuilder.must(QueryBuilders.prefixQuery(DEPT_CODE, StringUtils.join(userModel.getDeptCode(), "_")));
        Page<CaseInfoRecord> search = caseInfoRecordRepository.findAll(queryBuilder,pageable);
        Type type = new TypeToken<List<VisitRecoverCasePoolResponse>>() {
        }.getType();
        List<VisitRecoverCasePoolResponse> visitRecoverCasePoolResponses = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(visitRecoverCasePoolResponses, search.getPageable(), search.getTotalElements());
    }
}
