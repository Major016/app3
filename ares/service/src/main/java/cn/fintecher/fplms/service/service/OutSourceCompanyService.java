package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.OutSourceBatchRecordTemp;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QOutSourceBatchRecordTemp;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.entity.managentment.QOutSourceCompany;
import cn.fintecher.fplms.service.model.request.OutSourceCompanyRequest;
import cn.fintecher.fplms.service.model.response.OutSourceCompanyResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.OutSourceBatchRecordTempRepository;
import cn.fintecher.fplms.service.repository.OutSourceCompanyRepository;
import cn.fintecher.fplms.service.utils.PrivacyUtil;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

/** 委外公司
 * @Author: chenyuhu
 * @Date: 2021/7/19 16:00
 * @Description:
 */
@Service
public class OutSourceCompanyService {

    @Autowired
    private OutSourceCompanyRepository outSourceCompanyRepository;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private OutSourceBatchRecordTempRepository outSourceBatchRecordTempRepository;

    @Autowired
    private DepartmentRepository departmentRepository;
    /**
     * 新增委外公司
     * @param outSourceCompanyRequest
     */
    public void saveOutSourceCompany(OutSourceCompanyRequest outSourceCompanyRequest, UserModel userModel){
        OutSourceCompany outSourceCompany = new OutSourceCompany();
        BeanUtils.copyProperties(outSourceCompanyRequest, outSourceCompany);
        outSourceCompany.setArchive(0);
        outSourceCompany.setCreatedAt(new Date());
        outSourceCompany.setCreatedId(userModel.getUserId());
        outSourceCompany.setCreatedRealName(userModel.getRealName());
        outSourceCompany.setUpdatedAt(new Date());
        Map<Long, Department> departmentsMap = new HashMap<>(16);
        Optional.ofNullable(outSourceCompanyRequest.getDeptIdList()).ifPresent(deptIdList -> this.getDepartmentsMap(deptIdList, departmentsMap));
        outSourceCompany.setDepartments(new ArrayList<>(departmentsMap.values()));
        outSourceCompanyRepository.save(outSourceCompany);
    }

    /**
     * 更新委外公司信息
     * @param outSourceCompanyRequest
     * @param userModel
     */
//    @Transaction
    public void updatedOutSourceCompany(OutSourceCompanyRequest outSourceCompanyRequest, UserModel userModel){
        Optional<OutSourceCompany> company = Optional.of(outSourceCompanyRepository.findById(outSourceCompanyRequest.getId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司不存在")));
        OutSourceCompany outSourceCompany = company.get();
        OutSourceCompany companyName = outSourceCompanyRepository.findByCompanyNameAndArchive(outSourceCompanyRequest.getCompanyName(),0);
        if (Objects.nonNull(companyName) && !Objects.equals(companyName.getId(),outSourceCompanyRequest.getId())){
             throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司名称已存在");
        }
       OutSourceCompany companyCode = outSourceCompanyRepository.findByCompanyCodeAndArchive(outSourceCompanyRequest.getCompanyCode(),0);
        if (Objects.nonNull(companyCode)&& !Objects.equals(outSourceCompany.getId(),outSourceCompanyRequest.getId())){
           throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司代码已存在");
        }
        //如果有委外中案件的话，不能操作停用
        Map<Long, Department> departmentsMap = new HashMap<>(16);
        Optional.ofNullable(outSourceCompanyRequest.getDeptIdList()).ifPresent(deptIdList -> this.getDepartmentsMap(deptIdList, departmentsMap));
        outSourceCompanyRequest.setDeptIdList(new ArrayList<>(departmentsMap.keySet()));
        checkHaveCase(outSourceCompany, outSourceCompanyRequest);
        OutSourceCompany sourceCompany = new OutSourceCompany();
        BeanUtils.copyProperties(outSourceCompanyRequest, sourceCompany);
        // 密码为空，则不更新
        String sftpPassword = outSourceCompanyRequest.getSftpPassword();
        if (StringUtils.isBlank(sftpPassword)) {
            // 使用Db密码
            sourceCompany.setSftpPassword(outSourceCompany.getSftpPassword());
        }
        sourceCompany.setCreatedAt(outSourceCompany.getCreatedAt());
        sourceCompany.setCreatedId(outSourceCompany.getCreatedId());
        sourceCompany.setCreatedRealName(outSourceCompany.getCreatedRealName());
        sourceCompany.setArchive(0);
        sourceCompany.setUpdatedAt(new Date());
        sourceCompany.setUpdatedId(userModel.getUserId());
        sourceCompany.setUpdatedRealName(userModel.getRealName());
        sourceCompany.setDepartments(new ArrayList<>(departmentsMap.values()));
        outSourceCompanyRepository.save(sourceCompany);
    }

    /**
     * 根据机构Id，获取所有上级机构Map
     *
     * @param deptIdList     机构Id
     * @param departmentsMap 机构树
     */
    private void getDepartmentsMap(List<Long> deptIdList, Map<Long, Department> departmentsMap) {
        deptIdList.forEach(deptId -> {
            Optional<Department> departmentOptional = departmentRepository.findById(deptId);
            if (departmentOptional.isPresent()) {
                Department department = departmentOptional.get();
                departmentsMap.put(department.getId(), department);
                Department parentDepartment = department.getParent();
                if (parentDepartment != null) {
                    Long parentDeptId = parentDepartment.getId();
                    // end when dirty data
                    if (!departmentsMap.containsKey(parentDeptId)) {
                        departmentsMap.put(parentDeptId, parentDepartment);
                        this.getDepartmentsMap(Collections.singletonList(parentDeptId), departmentsMap);
                    }
                }
            } else {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "所选机构不存在");
            }
        });
    }

    private void checkHaveCase(OutSourceCompany companyName, OutSourceCompanyRequest request){
        //校验当前公司是否有待处理案件
        List<Department> departments = companyName.getDepartments();

        if (Objects.equals(request.getCompanyStatus(),CommonState.DISABLED)){
            QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
            List<CaseInfoRecord> caseInfoRecords = IterableUtils.toList(caseInfoRecordRepository.findAll(new BooleanBuilder(caseInfoRecord.caseInfo.outsourceId.in(companyName.getId()))));
            if (CollectionUtils.isNotEmpty(caseInfoRecords)){
                CaseInfoRecord caseInfoRecord1 = caseInfoRecords.get(0);
                Optional<Department> byId = departmentRepository.findById(caseInfoRecord1.getDeptId());
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,byId.get().getDeptName() + "下仍有委外中/留案的案件，请回收后再进行调整！");
            }
        }

        List<Long> deptIdList = request.getDeptIdList();
        for (Department department : departments) {
            if (!deptIdList.contains(department.getId())) {
                QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
                BooleanBuilder booleanBuilder = new BooleanBuilder();
                booleanBuilder.and(caseInfoRecord.deptCode.eq(department.getDeptCode()));
                booleanBuilder.and(caseInfoRecord.caseInfo.outsourceId.eq(companyName.getId()));
                boolean existsCaseInfo = caseInfoRecordRepository.exists(booleanBuilder);
                if (existsCaseInfo) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, department.getDeptName() + "下仍有委外中/留案的案件，请回收后再进行调整！");
                }
                QOutSourceBatchRecordTemp batchRecordTemp = QOutSourceBatchRecordTemp.outSourceBatchRecordTemp;
                BooleanBuilder builder = new BooleanBuilder();
                builder.and(batchRecordTemp.companyId.eq(companyName.getId()));
                builder.and(batchRecordTemp.status.eq(ApplyStatus.PENDING));
                builder.and(batchRecordTemp.deptId.eq(department.getId()));
                boolean existsBatchRecord = outSourceBatchRecordTempRepository.exists(builder);
                if (existsBatchRecord) {
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, department.getDeptName() + "下仍有审批中的委外批次，请回收后再进行调整！");
                }
            }
        }
    }

    /**
     * 逻辑删除
     * @param outSourceCompanyRequest
     * @param userModel
     */
    public void deleteCompany(OutSourceCompanyRequest outSourceCompanyRequest,UserModel userModel){
        Optional<OutSourceCompany> company = Optional.of(outSourceCompanyRepository.findById(outSourceCompanyRequest.getId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司不存在")));
        OutSourceCompany outSourceCompany = company.get();
        //校验是否有提交审批的批次
        QOutSourceBatchRecordTemp batchRecordTemp = QOutSourceBatchRecordTemp.outSourceBatchRecordTemp;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(batchRecordTemp.companyId.eq(outSourceCompany.getId()));
        builder.and(batchRecordTemp.status.eq(ApplyStatus.PENDING));
        List<OutSourceBatchRecordTemp> sourceBatchRecordTemps = IterableUtils.toList(outSourceBatchRecordTempRepository.findAll(builder));
        if (CollectionUtils.isNotEmpty(sourceBatchRecordTemps)){
            OutSourceBatchRecordTemp outSourceBatchRecordTemp = sourceBatchRecordTemps.get(0);
            Optional<Department> byId = departmentRepository.findById(outSourceBatchRecordTemp.getDeptId());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,byId.get().getDeptName() + "下仍有审批中的委外批次，请回收后再进行调整！");
        }
        //校验当前公司是否有待处理案件
        List<Department> departments = outSourceCompany.getDepartments();
        for (Department department: departments) {
            QCaseInfoRecord caseInfoRecord = QCaseInfoRecord.caseInfoRecord;
            BooleanBuilder booleanBuilder = new BooleanBuilder();
            booleanBuilder.and(caseInfoRecord.deptCode.eq(department.getDeptCode()));
            booleanBuilder.and(caseInfoRecord.caseInfo.outsourceId.eq(outSourceCompany.getId()));
            List<CaseInfoRecord> caseInfoRecords = IterableUtils.toList(caseInfoRecordRepository.findAll(booleanBuilder));
            if (CollectionUtils.isNotEmpty(caseInfoRecords)){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,department.getDeptName() + "下仍有委外中/留案的案件，请回收后再进行调整！");
            }
        }
        //逻辑删除，并将公司状态置为禁用
        outSourceCompany.setCompanyStatus(CommonState.DISABLED);
        outSourceCompany.setUpdatedAt(new Date());
        outSourceCompany.setUpdatedId(userModel.getUserId());
        outSourceCompany.setUpdatedRealName(userModel.getUserName());
        outSourceCompany.setArchive(1);
        outSourceCompany.setDepartments(null);
        outSourceCompanyRepository.save(outSourceCompany);
    }

    /**
     * 查看公司详情
     * @param id
     * @return
     */
    public OutSourceCompany viewCompanyDetail(Long id){
        Optional<OutSourceCompany> optional = Optional.of(outSourceCompanyRepository.findById(id)
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "公司不存在")));
        return optional.get();
    }

    public Page<OutSourceCompany> getSourceCompanies(OutSourceCompanyRequest outSourceCompanyRequest, Pageable pageable) {
        QOutSourceCompany outSourceCompany = QOutSourceCompany.outSourceCompany;
        BooleanBuilder builder = outSourceCompanyRequest.generateQueryBuilder();
        builder.and(outSourceCompany.companyStatus.eq(CommonState.ENABLED));
        Page<OutSourceCompany> companies = outSourceCompanyRepository.findAll(builder, pageable);
        List<OutSourceCompany> outSourceCompanies = companies.getContent();
        outSourceCompanies.forEach(c -> {
            List<Department> departments = c.getDepartments();
            List<Department> departments1 = new ArrayList<>();
            departments.forEach(d -> {
                Department department = new Department();
                BeanUtils.copyProperties(d, department);
                String deptFullName = getDeptFullName(d);
                department.setDeptName(deptFullName);
                departments1.add(department);
            });
            c.setDepartments(departments1);
        });
        Page<OutSourceCompany> result = new PageImpl<>(outSourceCompanies, companies.getPageable(), companies.getTotalElements());
        return result;
    }

    private String getDeptFullName(Department department){
        String deptName = department.getDeptName();
        if (Objects.nonNull(department.getParent())) {
            deptName = getDeptFullName(department.getParent()) + "-" + deptName;
        }
        return deptName;
    }


    public OutSourceCompanyResponse getDeptList(OutSourceCompany outSourceCompany) {
        OutSourceCompanyResponse response = new OutSourceCompanyResponse();
        BeanUtils.copyProperties(outSourceCompany, response);
        List<Department> departments = outSourceCompany.getDepartments();
        ArrayList<List<Long>> lists = new ArrayList<>();
        departments.forEach(v -> {
            ArrayList<Long> ids = new ArrayList<>();
            getDeptList(v, ids);
            Collections.reverse(ids);
            lists.add(ids);

        });
        // 脱敏
        response.setSftpPassword(PrivacyUtil.encryptPassword(response.getSftpPassword()));
        response.setDeptIdList(lists);
        return response;
    }

    private void getDeptList(Department department, List<Long> ids){
        ids.add(department.getId());
        Department parent = department.getParent();
        if(Objects.nonNull(parent) && parent.getId() != 1){
            getDeptList(parent, ids);
        }
    }

    /**
     * 根据id查询公司列表
     *
     * @return
     */
    public List<OutSourceCompany> queryByIdList(List<Long> companyIdList) {
        return outSourceCompanyRepository.findAllById(companyIdList);
    }


}
