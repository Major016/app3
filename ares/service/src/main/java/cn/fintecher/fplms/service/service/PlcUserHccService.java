package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.QDepartment;
import cn.fintecher.fplms.service.model.request.AllPlcUserAgentRequest;
import cn.fintecher.fplms.service.model.request.AllPlcUserHccRequest;
import cn.fintecher.fplms.service.model.request.AllUserAgentQueryRequest;
import cn.fintecher.fplms.service.model.request.AllUserHccQueryRequest;
import cn.fintecher.fplms.service.model.response.PlcUserAgentReSponse;
import cn.fintecher.fplms.service.model.response.PlcUserAgentReWithNotMatchSponse;
import cn.fintecher.fplms.service.model.request.AllPlcUserHccRequest;
import cn.fintecher.fplms.service.model.request.AllUserHccQueryRequest;
import cn.fintecher.fplms.service.model.response.PlcUserHccResponse;
import cn.fintecher.fplms.service.model.response.PlcUserHccWithNotMatchResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件名：PlcUserHccService
 * 创建日期：2025/7/7
 * 作者：wangtianqi
 */
@Slf4j
@Service
public class PlcUserHccService {
    @Autowired
    private PlcUserAgentInfoService plcUserAgentInfoService;

    @Resource
    private PlcUserAgentRecordRepository plcUserAgentRecordRepository;

    @Autowired
    private PlcHeccAccountService plcHeccAccountService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlcHeccAccountRepository plcHeccAccountRepository;

    @Autowired
    private PlcHeccAccountLogRepository plcHeccAccountLogRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DepartmentRepository departmentRepository;

    /**
     * 批量分配
     *
     * @param request   req
     * @param userModel userModel
     * @return List<String> list
     */
    public List<String> batchAllocate(AllPlcUserHccRequest request, UserModel userModel) {
        // 校验
        String[] employeeNumArr = this.checkBeforeBatch(request);
        // 查询所有用户
        List<String> allEmployeeNumList = new ArrayList<>(Arrays.asList(employeeNumArr));
        List<Map<String, String>> userSimpleList = userRepository.querySimpleByEmployeeNumber(allEmployeeNumList);
        if (CollectionUtils.isEmpty(userSimpleList)) {
            // 组装错误信息
            return allEmployeeNumList.stream().map(employeeNumber -> "未找到工号" + employeeNumber).collect(Collectors.toList());
        }
        // 获取可分配的话务账号
        List<Map<String, String>> plcHeccAgentResourcePoolSimpleList = plcHeccAccountRepository.findByIsUse(CommonFlag.NO.getCode());
        if (CollectionUtils.isEmpty(plcHeccAgentResourcePoolSimpleList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前话务账号不足，剩余0个");
        }
        // 校验话务账号可用数量
        if (employeeNumArr.length > plcHeccAgentResourcePoolSimpleList.size()) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前话务账号不足，剩余" + plcHeccAgentResourcePoolSimpleList.size() + "个");
        }
        // 错误提示
        List<String> errorMsgList = new ArrayList<>();
        // 暂存用户工号
        List<String> dbEmployeeNumList = new ArrayList<>(userSimpleList.size());
        // 遍历处理
        for (Map<String, String> userSimple : userSimpleList) {
            // 工号
            String employeeNumber = userSimple.get("employeeNumber");
            // 暂存用户工号
            dbEmployeeNumList.add(employeeNumber);
            // 分配
            String errorMsg = plcHeccAccountService.allocateHecc(userSimple, plcHeccAgentResourcePoolSimpleList, userModel);
            // 错误提示
            if (StringUtils.isNotBlank(errorMsg)) {
                errorMsgList.add(errorMsg);
            }
        }
        // 提示未处理的数据
        allEmployeeNumList.removeAll(dbEmployeeNumList);
        if (!CollectionUtils.isEmpty(allEmployeeNumList)) {
            allEmployeeNumList.forEach(employeeNum -> errorMsgList.add("未找到工号" + employeeNum));
        }
        return errorMsgList;
    }

    /**
     * 批量移除
     *
     * @param request   req
     * @param userModel userModel
     * @return List<String> list
     */
    @Transactional(rollbackFor = Exception.class)
    public List<String> batchRemove(AllPlcUserHccRequest request, UserModel userModel) {
        // 校验
        String[] employeeNumArr = this.checkBeforeBatch(request);
        // 查询所有用户
        List<String> allEmployeeNumList = new ArrayList<>(Arrays.asList(employeeNumArr));
        List<Map<String, String>> userSimpleList = userRepository.querySimpleByEmployeeNumber(allEmployeeNumList);
        if (CollectionUtils.isEmpty(userSimpleList)) {
            // 组装错误信息
            return allEmployeeNumList.stream().map(employeeNumber -> "未找到工号" + employeeNumber).collect(Collectors.toList());
        }
        // db里可查询到的id、工号
        List<Long> userIdList = new ArrayList<>();
        List<String> employeeNumberDbList = new ArrayList<>();
        userSimpleList.forEach(userSimple -> {
            userIdList.add(Long.parseLong(userSimple.get("id")));
            employeeNumberDbList.add(userSimple.get("employeeNumber"));
        });
        // 查询坐席数据
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QPlcHeccAccountLog.plcHeccAccountLog.userId.in(userIdList));
        booleanBuilder.and(QPlcHeccAccountLog.plcHeccAccountLog.deleteStatus.eq(CommonFlag.NO.getCodeStringValue()));
        List<PlcHeccAccountLog> plcHeccAccountLogList = IterableUtils.toList(plcHeccAccountLogRepository.findAll(booleanBuilder));
        if (CollectionUtils.isEmpty(plcHeccAccountLogList)) {
            // 组装错误信息
            return allEmployeeNumList.stream().map(employeeNumber -> {
                if (employeeNumberDbList.contains(employeeNumber)) {
                    return employeeNumber + "未分配坐席";
                }
                return "未找到工号" + employeeNumber;
            }).collect(Collectors.toList());
        }
        // 释放话务资源成功的工号
        List<String> employeeNumReleaseAgentSucList = new ArrayList<>();
        // 遍历处理
        List<Long> plcUserAgentRecordIdSucList = plcHeccAccountLogList.stream().map(plcUserAgentRecord -> {
            // 获取用户数据
            String employeeNumber = plcUserAgentRecord.getEmployeeNumber();
            // 释放坐席资源，仅需最终释放成功，即认为成功
            int row = plcHeccAccountRepository.updateUseByAgentIdAndAgentExt(plcUserAgentRecord.getAgentId(),
                    plcUserAgentRecord.getAgentExt(), CommonFlag.USED.getCode());
            if (row == 0) {
                log.info("update agent resource pool fail,agentId:{},agentExt:{}", plcUserAgentRecord.getAgentId(), plcUserAgentRecord.getAgentExt());
                return null;
            }
            // 暂存用户工号
            employeeNumReleaseAgentSucList.add(employeeNumber);
            return plcUserAgentRecord.getId();
        }).filter(Objects::nonNull).collect(Collectors.toList());
        // 更新坐席数据为移除
        int row = plcHeccAccountLogRepository.updateDeleteStatusById(plcUserAgentRecordIdSucList, CommonFlag.YES.getCodeStringValue(),
                userModel.getUserId(), userModel.getUserName());
        log.info("delete agent record suc,size:{},row:{}", plcUserAgentRecordIdSucList.size(), row);
        // 移除处理成功的数据
        allEmployeeNumList.removeAll(employeeNumReleaseAgentSucList);
        // 提示未处理的数据
        if (CollectionUtils.isEmpty(allEmployeeNumList)) {
            // 全部处理成功，返回空
            return Collections.emptyList();
        }
        // 存在部分数据，未处理成功
        // 组装错误信息
        return allEmployeeNumList.stream().map(employeeNumber -> {
            // 区分报错信息
            if (employeeNumberDbList.contains(employeeNumber)) {
                return employeeNumber + "未分配坐席";
            }
            return "未找到工号" + employeeNumber;
        }).collect(Collectors.toList());
    }

    /**
     * 批量操作校验
     *
     * @param request req
     * @return String[]
     */
    private String[] checkBeforeBatch(AllPlcUserHccRequest request) {
        // 校验工号
        String employeeNums = request.getEmployeeNums();
        if (StringUtils.isBlank(employeeNums)) {
            // 报错
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请输入员工工号!");
        }
        // 切割工号
        String[] employeeNumArr = employeeNums.split("\\|");
        // 校验是否超过单此操作大小
        if (employeeNumArr.length > 200) {
            // 报错
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "最大支持操作200条");
        }
        return employeeNumArr;
    }

    /**
     * 列表查询
     *
     * @param allUserHccQueryRequest req
     * @param pageable               pageable
     * @return PlcUserHccWithNotMatchResponse plc user hcc with not match response
     */
    public PlcUserHccWithNotMatchResponse listagent(AllUserHccQueryRequest allUserHccQueryRequest, Pageable pageable) {
        PlcUserHccWithNotMatchResponse plcUserHccWithNotMatchResponse=new  PlcUserHccWithNotMatchResponse();
        List<String> employeeNumberList=new ArrayList<>();
        List<String> agentIdList=new ArrayList<>();
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), new Sort(Sort.Direction.DESC, "createdAt", "id"));
        Page<Map<String, Object>> findcallrecord;
        List<Map<String,Object>> findcallrecordWithNoPage=null;
        if(!CollectionUtils.isEmpty(allUserHccQueryRequest.getAgentIds()) || !CollectionUtils.isEmpty(allUserHccQueryRequest.getEmployeeNumbers())){
            employeeNumberList= !CollectionUtils.isEmpty(allUserHccQueryRequest.getEmployeeNumbers())?allUserHccQueryRequest.getEmployeeNumbers():null;
            agentIdList= !CollectionUtils.isEmpty(allUserHccQueryRequest.getAgentIds())?allUserHccQueryRequest.getAgentIds():null;

            findcallrecord = plcHeccAccountLogRepository.findAgentBatch(employeeNumberList, agentIdList, allUserHccQueryRequest.getRealName(),pageable);
        }else{
            findcallrecord = plcHeccAccountLogRepository.findcallrecord(allUserHccQueryRequest.getEmployeeNumber(), allUserHccQueryRequest.getAgentId(), allUserHccQueryRequest.getRealName(),pageable);
        }
        if(!CollectionUtils.isEmpty(allUserHccQueryRequest.getAgentIds()) || !CollectionUtils.isEmpty(allUserHccQueryRequest.getEmployeeNumbers())){
            findcallrecordWithNoPage = plcHeccAccountLogRepository.findAgentBatchWithNoPage(employeeNumberList, agentIdList, allUserHccQueryRequest.getRealName());
        }
        Set<String> employeeNumberSet = new HashSet<>();
        Set<String> agentIdSet = new HashSet<>();
        if(!CollectionUtils.isEmpty(findcallrecordWithNoPage)){
            findcallrecordWithNoPage.forEach(item -> {
                employeeNumberSet.add((String)item.get("employeeNumber"));
                agentIdSet.add((String)item.get("agentId"));
            });
        }
        Optional.ofNullable(employeeNumberList).ifPresent(list -> list.removeAll(employeeNumberSet));
        Optional.ofNullable(agentIdList).ifPresent(list -> list.removeAll(agentIdSet));

        Type type = new TypeToken<List<PlcUserHccResponse>>() {
        }.getType();
        List<PlcUserHccResponse> plaUserHccSponse = modelMapper.map(findcallrecord.getContent(), type);
        for (PlcUserHccResponse plcUserAgentReSponse : plaUserHccSponse) {
            BooleanBuilder builder = new BooleanBuilder();
            QDepartment department = QDepartment.department;
            builder.and(department.id.eq(plcUserAgentReSponse.getDeptId()));
            Optional<Department> one = departmentRepository.findOne(builder);
            Department department1 = one.get();
            plcUserAgentReSponse.setDeptName(department1.getDeptName());
        }

        Page<PlcUserHccResponse> plaUserAgentReSponsePage= new PageImpl<>(plaUserHccSponse, findcallrecord.getPageable(), findcallrecord.getTotalElements());
        plcUserHccWithNotMatchResponse.setData(plaUserAgentReSponsePage);
        plcUserHccWithNotMatchResponse.setAgentIdsNotFind(agentIdList);
        plcUserHccWithNotMatchResponse.setEmployeeNumbersNotFind(employeeNumberList);
        return plcUserHccWithNotMatchResponse;
    }


    /**
     * Recovery agent resource pool by id.
     *
     * @param plcAgentResourcePool the plc agent resource pool
     */
    public void recoveryAgentResourcePoolById(PlcAgentResourcePool plcAgentResourcePool) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QPlcHeccAccount.plcHeccAccount.agentExt.eq(plcAgentResourcePool.getAgentExt()));
        builder.and(QPlcHeccAccount.plcHeccAccount.agentId.eq(plcAgentResourcePool.getAgentId()));
        builder.and(QPlcHeccAccount.plcHeccAccount.isUse.eq(1));
        Optional<PlcHeccAccount> one = plcHeccAccountRepository.findOne(builder);
        if (one.isPresent()) {
            PlcHeccAccount delHeccAccount = one.get();
            if (delHeccAccount.getIsUse() == 1) {
                delHeccAccount.setIsUse(2);
            }
            plcHeccAccountRepository.save(delHeccAccount);
        }

    }


    /**
     * Del user agent record by user id.
     *
     * @param userId    the user id
     * @param userModel the user model
     */
    public void delUserAgentRecordByUserId(Long userId, UserModel userModel) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();

        QPlcHeccAccountLog qPlcHeccAccountLog = QPlcHeccAccountLog.plcHeccAccountLog;
        booleanBuilder.and(qPlcHeccAccountLog.userId.eq(userId));
        booleanBuilder.and(qPlcHeccAccountLog.deleteStatus.eq("0"));
        Optional<PlcHeccAccountLog> optional = plcHeccAccountLogRepository.findOne(booleanBuilder);
        if (optional.isPresent()){
            PlcHeccAccountLog plcHeccAccountLog = optional.get();
            plcHeccAccountLog.setDeleteStatus("1");
            //修改人id
            plcHeccAccountLog.setUpdatedId(userModel.getUserId());
            //修改人姓名
            plcHeccAccountLog.setUpdatedRealName(userModel.getUserName());
            plcHeccAccountLog.setUpdatedAt(new Date());
            plcHeccAccountLogRepository.save(plcHeccAccountLog);

            PlcAgentResourcePool plcAgentResourcePool = new PlcAgentResourcePool();
            plcAgentResourcePool.setAgentId(plcHeccAccountLog.getAgentId());
            plcAgentResourcePool.setAgentExt(plcHeccAccountLog.getAgentExt());
            plcAgentResourcePool.setIsUse(1);
            recoveryAgentResourcePoolById(plcAgentResourcePool);
        }

    }



}