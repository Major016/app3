package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.AssistStatus;
import cn.fintecher.fplms.common.enums.AssistType;
import cn.fintecher.fplms.common.enums.DistributeCategory;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseAssist;
import cn.fintecher.fplms.entity.domain.QCaseAssist;
import cn.fintecher.fplms.service.model.request.CaseAssistRequestBase;
import cn.fintecher.fplms.service.model.request.CaseManualDistributionRequest;
import cn.fintecher.fplms.service.model.request.CaseMarkParams;
import cn.fintecher.fplms.service.model.request.SynergisticDistributionRequestBase;
import cn.fintecher.fplms.service.model.response.CaseAssistResponse;
import cn.fintecher.fplms.service.model.response.SynergisticDistributionResponse;
import cn.fintecher.fplms.service.repository.CaseAssistRepository;
import cn.fintecher.fplms.service.resource.UserResource;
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
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import static cn.fintecher.fplms.entity.domain.QCaseAssist.caseAssist;


/**
 * @Author: fushangjun
 * @Date:
 * @Description:
 */
@Service("caseAssistService")
public class CaseAssistService {

    private static final String USER_IS_NOT_EXSIT = "用户不存在";

    @Autowired
    private CaseAssistRepository caseAssistRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private UserResource userResource;

    /**
     * 外访协催待分配案件 手工分配
     *
     * @param caseManualDistributionRequest
     * @param userModel
     */
    public void distributeCaseAssistInfos(CaseManualDistributionRequest caseManualDistributionRequest, UserModel userModel) {
        caseManualDistributionRequest.confirmValid();
        Iterable<CaseAssist> caseAssistRepositoryAll = caseAssistRepository.findAll(QCaseAssist.caseAssist.id.in(caseManualDistributionRequest.getCaseAssistIds()));
        if (Objects.isNull(caseAssistRepositoryAll.iterator().next())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "账户不存在");
        }
        Iterator<CaseAssist> caseAssistIterator = caseAssistRepositoryAll.iterator();
        if (Objects.equals(caseManualDistributionRequest.getDistributeCategory(), DistributeCategory.TO_COLLECTOR)) {
            //分配给催收员
            for (Integer i = 0; i < caseManualDistributionRequest.getUserIds().size(); i++) {
                UserModel userModelBody = userResource.getUserById(caseManualDistributionRequest.getUserIds().get(i));
                if (Objects.isNull(userModelBody)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, USER_IS_NOT_EXSIT);
                }
                for (Integer j = 0; j < caseManualDistributionRequest.getDistributeNumber().get(i); j++) {
                    CaseAssist caseAssist = caseAssistIterator.next();
                    caseAssist.setAssistCollector(userModelBody.getUserId());
                    caseAssist.setDepartId(userModelBody.getDeptId());
                    caseAssist.setAssistCollectorName(userModelBody.getRealName());
                    caseAssist.setAssistStatus(AssistStatus.ASSISTING);
                    caseAssist.setCaseDistributeTime(new Date());
                    caseAssist.setDeptName(userModelBody.getDeptName());
                    caseAssist.setAssistDeptCode(userModelBody.getDeptCode());
                }
            }
        } else {
            //分配给机构
            caseAssistRepositoryAll.forEach(e -> {
                e.setDepartId(caseManualDistributionRequest.getDeptIds().get(0));
                e.setOperatorId(userModel.getUserId());
                e.setOperatorRealName(userModel.getRealName());
                e.setTimeCreated(new Date());
                e.setAssistStatus(AssistStatus.ASSISTING);
                e.setCaseDistributeTime(new Date());
            });
        }
        caseAssistRepository.saveAll(caseAssistRepositoryAll);
    }

    /**
     * 协催-诉讼案件-重新分配确认
     *
     * @param caseManualDistributionRequest
     * @param userModel
     */
    public void newdistributeCaseAssistInfos(CaseManualDistributionRequest caseManualDistributionRequest, UserModel userModel) {
        Iterable<CaseAssist> caseAssistRepositoryAll = caseAssistRepository.findAll(QCaseAssist.caseAssist.id.in(caseManualDistributionRequest.getCaseAssistIds()));
        Iterator<CaseAssist> caseAssistIterator = caseAssistRepositoryAll.iterator();
        if (Objects.equals(caseManualDistributionRequest.getDistributeCategory(), DistributeCategory.TO_COLLECTOR)) {
            //分配给催收员
            for (Integer i = 0; i < caseManualDistributionRequest.getUserIds().size(); i++) {
                UserModel userModelBody = userResource.getUserById(caseManualDistributionRequest.getUserIds().get(i));
                if (Objects.isNull(userModelBody)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, USER_IS_NOT_EXSIT);
                }
                for (Integer j = 0; j < caseManualDistributionRequest.getDistributeNumber().get(i); j++) {
                    CaseAssist caseAssist = caseAssistIterator.next();
                    caseAssist.setAssistCollector(userModelBody.getUserId());
                    caseAssist.setDepartId(userModelBody.getDeptId());
                    caseAssist.setAssistCollectorName(userModelBody.getRealName());
                    caseAssist.setCaseDistributeTime(new Date());
                }
            }
        } else {
            //分配给机构
            caseAssistRepositoryAll.forEach(e -> {
                e.setDepartId(caseManualDistributionRequest.getDeptIds().get(0));
                e.setOperatorId(userModel.getUserId());
                e.setOperatorRealName(userModel.getRealName());
                e.setTimeCreated(new Date());
                e.setCaseDistributeTime(new Date());
            });
        }
        caseAssistRepository.saveAll(caseAssistRepositoryAll);
    }

    /**
     * 手动分配案件确认
     *
     * @param request
     * @param userModel
     */
    public void confirmDistributeCase(CaseManualDistributionRequest request, UserModel userModel) {

        Iterable<CaseAssist> caseAssistRepositoryAll = caseAssistRepository.findAll(QCaseAssist.caseAssist.id.in(request.getCaseAssistIds()));
        Iterator<CaseAssist> caseAssistIterator = caseAssistRepositoryAll.iterator();
        if (Objects.equals(request.getDistributeCategory(), DistributeCategory.TO_COLLECTOR)) {
            //分配给催收员
            for (Integer i = 0; i < request.getUserIds().size(); i++) {
                UserModel userModelBody = userResource.getUserById(request.getUserIds().get(i));
                if (Objects.isNull(userModelBody)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, USER_IS_NOT_EXSIT);
                }
                for (Integer j = 0; j < request.getDistributeNumber().get(i); j++) {
                    CaseAssist caseAssist = caseAssistIterator.next();
                    caseAssist.setDepartId(userModelBody.getDeptId());
                    caseAssist.setCompanyCode(userModelBody.getCompanyCode());
                    caseAssist.setOperatorId(userModel.getUserId());
                    caseAssist.setOperatorRealName(userModel.getRealName());
                    caseAssist.setAssistCollector(userModelBody.getUserId());
                    caseAssist.setAssistCollectorName(userModelBody.getRealName());
                    caseAssist.setCaseDistributeTime(new Date());
                    caseAssist.setAssistType(AssistType.LAWER_IN);
                    caseAssist.setAssistDeptCode(userModelBody.getDeptCode());
                }
            }
        } else {
            //分配给机构
            caseAssistRepositoryAll.forEach(e -> {
                e.setDepartId(request.getDeptIds().get(0));
                e.setOperatorId(userModel.getUserId());
                e.setOperatorRealName(userModel.getRealName());
                e.setTimeCreated(new Date());
                e.setCaseDistributeTime(new Date());
                e.setAssistType(AssistType.LAWER_IN);
            });
        }
        caseAssistRepository.saveAll(caseAssistRepositoryAll);

    }


    /**
     * 手动分配案件确认
     *
     * @param request
     * @param userModel
     */
    public void confirmDistributeCaseOut(CaseManualDistributionRequest request, UserModel userModel) {

        Iterable<CaseAssist> caseAssistRepositoryAll = caseAssistRepository.findAll(QCaseAssist.caseAssist.id.in(request.getCaseAssistIds()));
        Iterator<CaseAssist> caseAssistIterator = caseAssistRepositoryAll.iterator();
        if (Objects.equals(request.getDistributeCategory(), DistributeCategory.TO_COLLECTOR)) {
            //分配给催收员
            for (Integer i = 0; i < request.getUserIds().size(); i++) {
                UserModel userModelBody = userResource.getUserById(request.getUserIds().get(i));
                if (Objects.isNull(userModelBody)) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, USER_IS_NOT_EXSIT);
                }
                for (Integer j = 0; j < request.getDistributeNumber().get(i); j++) {
                    CaseAssist caseAssist = caseAssistIterator.next();
                    caseAssist.setAssistCollector(userModelBody.getUserId());
                    caseAssist.setAssistCollectorName(userModelBody.getRealName());
                    caseAssist.setCaseDistributeTime(new Date());
                    caseAssist.setAssistType(AssistType.LAWER_OUT);
                }
            }
        } else {
            //分配给机构
            caseAssistRepositoryAll.forEach(e -> {
                e.setDepartId(request.getDeptIds().get(0));
                e.setOperatorId(userModel.getUserId());
                e.setOperatorRealName(userModel.getRealName());
                e.setTimeCreated(new Date());
                e.setCaseDistributeTime(new Date());
                e.setAssistType(AssistType.LAWER_OUT);
            });
        }
        caseAssistRepository.saveAll(caseAssistRepositoryAll);

    }

    public void markCaseAssistColor(CaseMarkParams caseMarkParams, UserModel userModel) {
        List<Long> ids = caseMarkParams.getCaseAssistIds();
        for (Long id : ids) {
            CaseAssist caseAssist = caseAssistRepository.findById(id).
                    orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "协催账户不存在"));
            caseAssist.setCaseMark(caseMarkParams.getCaseMark());
            caseAssist.setOperatorId(userModel.getUserId());
            caseAssist.setOperatorRealName(userModel.getRealName());
            caseAssist.setTimeCreated(new Date());
            caseAssistRepository.save(caseAssist);
        }
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseAssistResponse>
     * @Author fan.cheng
     * 功能描述: 协催管理-外访待分配-数据显示
     * 方法名:<getAllWaitVisitCaseAssist>
     * @Date 2019/9/4 16:11
     * @Param [caseAssistRequest, userModel, pageable]
     **/
    public Page<CaseAssistResponse> getAllWaitVisitCaseAssist(CaseAssistRequestBase caseAssistRequest, UserModel userModel, Pageable pageable) {
        BooleanBuilder booleanBuilder = caseAssistRequest.generateQuery();
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.ASSIT_VISIT));
        booleanBuilder.and(caseAssist.assistCollector.isNull());
        booleanBuilder.and(caseAssist.departId.isNull());
        booleanBuilder.and(caseAssist.assistStatus.ne(AssistStatus.ASSIST_OVER));
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        return new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseAssistResponse>
     * @Author fan.cheng
     * 功能描述: 协催管理-外访催收-数据显示
     * 方法名:<getAllVisitCaseAssist>
     * @Date 2019/9/5 11:21
     * @Param [pageable, userModel, caseAssistRequest]
     **/
    public Page<CaseAssistResponse> getAllVisitCaseAssist(Pageable pageable, UserModel userModel, CaseAssistRequestBase caseAssistRequest) {
        BooleanBuilder booleanBuilder = caseAssistRequest.generateQuery();
        booleanBuilder.and(caseAssist.assistType.in(AssistType.ASSIT_VISIT, AssistType.SELF_VISIT));
        booleanBuilder.and(caseAssist.departId.isNotNull().or(caseAssist.assistCollector.isNotNull()));
        booleanBuilder.and(caseAssist.assistStatus.ne(AssistStatus.ASSIST_OVER));
        if (caseAssistRequest.getFlag()) {//团队案件池
            booleanBuilder.and(caseAssist.assistDeptCode.startsWith(userModel.getDeptCode())
                    .or(caseAssist.assistCollector.eq(userModel.getUserId())));
        } else {//个人案件池
            booleanBuilder.and(caseAssist.assistCollector.eq(userModel.getUserId()));
        }
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        return new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.SynergisticDistributionResponse>
     * @Author fan.cheng
     * 功能描述: 协催管理-诉讼待分配-待分配列表
     * 方法名:<searchPendingList>
     * @Date 2019/9/5 15:00
     * @Param [pageable, userModel, request]
     **/
    public Page<SynergisticDistributionResponse> searchPendingList(Pageable pageable, UserModel userModel, SynergisticDistributionRequestBase request) {
        BooleanBuilder booleanBuilder = request.generateQuery();
        Page<CaseAssist> searchPageResults = caseAssistRepository.findAll(booleanBuilder, pageable);
        return searchPageResults.map(((CaseAssist caseAssist) -> modelMapper.map(caseAssist, SynergisticDistributionResponse.class)));
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseAssistResponse>
     * @Author fan.cheng
     * 功能描述: 协催管理-电催待分配-数据显示
     * 方法名:<getAllWaitTelCaseAssist>
     * @Date 2019/9/4 16:11
     * @Param [caseAssistRequest, userModel, pageable]
     **/
    public Page<CaseAssistResponse> getAllWaitTelCaseAssist(CaseAssistRequestBase caseAssistRequest, UserModel userModel, Pageable pageable) {
        BooleanBuilder booleanBuilder = caseAssistRequest.generateQuery();
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.ASSIT_TEL));
        booleanBuilder.and(caseAssist.assistCollector.isNull());
        booleanBuilder.and(caseAssist.departId.isNull());
        booleanBuilder.and(caseAssist.assistStatus.ne(AssistStatus.ASSIST_OVER));
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        return new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseAssistResponse>
     * @Author chengyuanbo
     * 功能描述: 协催管理-电催催收-数据显示
     * 方法名:<getAllTelCaseAssist>
     * @Date 2019/9/5 11:21
     * @Param [pageable, userModel, caseAssistRequest]
     **/
    public Page<CaseAssistResponse> getAllTelCaseAssist(Pageable pageable, UserModel userModel, CaseAssistRequestBase caseAssistRequest) {
        BooleanBuilder booleanBuilder = caseAssistRequest.generateQuery();
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.ASSIT_TEL));
        booleanBuilder.and(caseAssist.departId.isNotNull().or(caseAssist.assistCollector.isNotNull()));
        booleanBuilder.and(caseAssist.assistStatus.ne(AssistStatus.ASSIST_OVER));
        if (caseAssistRequest.getFlag()) {//团队案件池
            booleanBuilder.and(caseAssist.assistDeptCode.startsWith(userModel.getDeptCode())
                    .or(caseAssist.assistCollector.eq(userModel.getUserId())));
        } else {//个人案件池
            booleanBuilder.and(caseAssist.assistCollector.eq(userModel.getUserId()));
        }
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        return new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseAssistResponse>
     * @Author fan.cheng
     * 功能描述: 协催管理-法务待分配-数据显示
     * 方法名:<getAllWaitLegalCaseAssist>
     * @Date 2019/9/4 16:11
     * @Param [caseAssistRequest, userModel, pageable]
     **/
    public Page<CaseAssistResponse> getAllWaitLegalCaseAssist(CaseAssistRequestBase caseAssistRequest, UserModel userModel, Pageable pageable) {
        BooleanBuilder booleanBuilder = caseAssistRequest.generateQuery();
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.ASSIT_LEGAL));
        booleanBuilder.and(caseAssist.assistCollector.isNull());
        booleanBuilder.and(caseAssist.departId.isNull());
        booleanBuilder.and(caseAssist.assistStatus.ne(AssistStatus.ASSIST_OVER));
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        return new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
    }

    /**
     * @return org.springframework.data.domain.Page<cn.fintecher.fplms.service.domain.model.response.CaseAssistResponse>
     * @Author chengyuanbo
     * 功能描述: 协催管理-法务催收-数据显示
     * 方法名:<getAllLegalCaseAssist>
     * @Date 2019/9/5 11:21
     * @Param [pageable, userModel, caseAssistRequest]
     **/
    public Page<CaseAssistResponse> getAllLegalCaseAssist(Pageable pageable, UserModel userModel, CaseAssistRequestBase caseAssistRequest) {
        BooleanBuilder booleanBuilder = caseAssistRequest.generateQuery();
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.ASSIT_LEGAL));
        booleanBuilder.and(caseAssist.departId.isNotNull().or(caseAssist.assistCollector.isNotNull()));
        booleanBuilder.and(caseAssist.assistStatus.ne(AssistStatus.ASSIST_OVER));
        if (caseAssistRequest.getFlag()) {//团队案件池
            booleanBuilder.and(caseAssist.assistDeptCode.startsWith(userModel.getDeptCode())
                    .or(caseAssist.assistCollector.eq(userModel.getUserId())));
        } else {//个人案件池
            booleanBuilder.and(caseAssist.assistCollector.eq(userModel.getUserId()));
        }
        Page<CaseAssist> caseInfoRepositoryAll = caseAssistRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<CaseAssistResponse>>() {
        }.getType();
        List<CaseAssistResponse> caseAssistResponses = modelMapper.map(caseInfoRepositoryAll.getContent(), type);
        return new PageImpl<>(caseAssistResponses, caseInfoRepositoryAll.getPageable(), caseInfoRepositoryAll.getTotalElements());
    }
}


