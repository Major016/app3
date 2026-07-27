package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.listener.UserSchedulingListener;
import cn.caijiajia.aresplus.application.listener.UserSchedulingRowNumListener;
import cn.caijiajia.aresplus.application.repository.personmgm.PersonMgmRuleConfigRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.service.personmgm.fileCheck.CommonCheck;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.PersonManagementTaskConfigBo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.ExcelErrorMsg;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonManagementRuleConfigTypeEnum;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleShiftType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.req.personmgm.RuleConfigReq;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleConfigResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonManagementTaskUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementRuleConfigExample;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PersonMgmService {

    @Resource
    private PersonMgmRuleConfigRepository personMgmRuleConfigRepository;

    @Autowired
    private UserSchedulingListener userSchedulingListener;

    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;

    @Resource
    private SchedulingCheckService schedulingCheckService;

    @Resource
    private UserSchedulingRepository userSchedulingRepository;

    @Resource
    private UserRepository userRepository;

    @Resource
    private OssService ossService;

    @Resource
    private CommonCheck commonCheck;

    @Resource
    private Configs configs;

    @Resource
    private PersonManagementTaskUserMapper personManagementTaskUserMapper;

    public void saveRuleConfig(RuleConfigReq configReq, UserModel userModel){

        if(configReq == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_ERROR_MSG);
        }

        if(StringUtils.isEmpty(configReq.getRuleConfigType()) || StringUtils.isEmpty(configReq.getRuleConfigType())
        || StringUtils.isEmpty(configReq.getBpmSecondCategory()) || StringUtils.isEmpty(configReq.getBpmSecondCategory())
        || StringUtils.isEmpty(configReq.getBpmCode())){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_ERROR_MSG);
        }

        if(configReq.getItemDetails() == null || CollectionUtils.isEmpty(configReq.getItemDetails())){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_DETAIL_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_DETAIL_ERROR_MSG);
        }

        /**
         * 前端在复制的时候，会把复制之前的时间复制过来，需要清除掉之前的时间信息
         */
        configReq.setCreatedAt(null);
        configReq.setUpdatedAt(null);

        configReq.setCreatedBy(userModel.getUserName());
        configReq.setUpdatedBy(userModel.getUserName());

        personMgmRuleConfigRepository.saveRuleConfig(configReq);
    }

    public PageInfo<RuleConfigResponse> queryRuleConfigByParam(PersonManagementRuleConfigExample example, int page, int size){
        /**
         * warning!!!
         * 使用 PageHelper 在分页后需要立即封装数据，不能做任何其他额外的操作
         * 使用 PageHelper 需要额外注意，此处发生过生产问题
         */
        Page<Object> objectPage = PageHelper.startPage(page+1, size, "updated_at desc");
        List<RuleConfigResponse> ruleConfigResponses = personMgmRuleConfigRepository.queryRuleConfigByParam(example);

        PageInfo<RuleConfigResponse> pageInfo = new PageInfo<>(ruleConfigResponses);
        pageInfo.setTotal(objectPage.getTotal());
        pageInfo.setPageSize(objectPage.getPageSize());
        pageInfo.setPages(objectPage.getPages());
        pageInfo.setPageNum(objectPage.getPageNum());

        return pageInfo;
    }

    /**
     * 包装查询类
     * @param ruleName 规则名称
     * @param ruleConfigType 调整类型
     * @param status 状态
     * @param bpmSecondCategory
     * @param bpmThirdCategory
     * @return
     */
    public PersonManagementRuleConfigExample packageQueryVo(String ruleName,
                                                            String ruleConfigType, String status, String bpmSecondCategory, String bpmThirdCategory){
        PersonManagementRuleConfigExample ruleConfigExample = new PersonManagementRuleConfigExample();

        PersonManagementRuleConfigExample.Criteria criteria = ruleConfigExample.createCriteria();
        if(StringUtils.isNotEmpty(ruleName)){
            criteria.andRuleNameLike("%"+ruleName+"%");
        }
        if(StringUtils.isNotEmpty(ruleConfigType)){
            criteria.andRuleConfigTypeEqualTo(ruleConfigType);
        }
        if(StringUtils.isNotEmpty(status)){
            criteria.andStatusEqualTo(status);
        }
        if(StringUtils.isNotEmpty(bpmSecondCategory)){
            criteria.andBpmSecondCategoryEqualTo(bpmSecondCategory);
        }
        if(StringUtils.isNotEmpty(bpmThirdCategory)){
            criteria.andBpmThirdCategoryEqualTo(bpmThirdCategory);
        }

        return ruleConfigExample;

    }

    /**
     * 批量停用规则配置
     * @param ruleConfiglist
     */
    public void batchStopRuleConfig(List<Long> ruleConfiglist, UserModel userModel) {
        if(ruleConfiglist.size() == 0){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_BATCH_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_BATCH_ERROR_MSG);
        }

        personMgmRuleConfigRepository.batchStopRuleConfig(ruleConfiglist, userModel);
    }

    /**
     * 负责规则的操作
     * @param ruleConfigId
     * @return
     */
    public RuleConfigResponse copyRuleConfig(Long ruleConfigId) {
        /**
         * 查询出来规则配置
         */
        PersonManagementRuleConfigExample example = new PersonManagementRuleConfigExample();
        PersonManagementRuleConfigExample.Criteria criteria = example.createCriteria();
        criteria.andIdEqualTo(ruleConfigId);
        RuleConfigResponse ruleConfigResponse = personMgmRuleConfigRepository.queryRuleConfigByParam(example).get(0);

        return ruleConfigResponse;
    }

    /**
     * Excel 文件校验
     * @param file
     * @param userModel
     * @return
     * @throws InterruptedException
     */
    public ResponseEntity<Map<String, Object>> checkSchedulingExcel(MultipartFile file, List<String> primaryUserNames,
                                                                    List<String> replaceUserNames, UserModel userModel, String itemCode){
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("msg", "failure");
        resultMap.put("errorNum", null);
        List<UserSchedulingExcelModel> userSchedulingExcelModels;
        try {
            userSchedulingExcelModels = parsePersonExcel(file.getInputStream());
        }catch (Exception e){
            resultMap.put("data", "文件解析失败,请重新上传");
            return ResponseEntity.ok().body(resultMap);
        }
        if(CollectionUtils.isEmpty(userSchedulingExcelModels)){
            resultMap.put("data", "文件内容为空");
            return ResponseEntity.ok().body(resultMap);
        }
        List<String> errorMsgList = new ArrayList<>();
        Set<String> excelUserSet = userSchedulingExcelModels.stream().map(UserSchedulingExcelModel::getUserName)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        //用户数量限制
        PersonManagementTaskConfigBo personManagementTaskConfigBo = configs.getPersonManagementTaskConfigBo();
        int personLimit = personManagementTaskConfigBo.getPersonLimit();
        if (excelUserSet.size() > personLimit) {
            resultMap.put("data", "上传文件中，主办人员数量超限，最多"+personLimit+"名人员！");
            return ResponseEntity.ok().body(resultMap);
        }
        List<PlcUser> plcUsers = userRepository.checkIfUserLegal(excelUserSet);
        //文件所有用户映射
        Map<String, PlcUser> userMap = plcUsers.stream().collect(Collectors.toMap(PlcUser::getUserName, Function.identity()));

        Set<String> userSet= new HashSet<>();
        if(ScheduleShiftType.PERSON_INFO_SCHEDULE_ADJUST.getCode().equals(itemCode) && !CollectionUtils.isEmpty(primaryUserNames)){
            userSet=primaryUserNames.stream().collect(Collectors.toSet());
        }
        if(ScheduleShiftType.REPLACE_SCHEDULE_ADJUST.getCode().equals(itemCode) && !CollectionUtils.isEmpty(replaceUserNames)){
            userSet=replaceUserNames.stream().collect(Collectors.toSet());
        }
        Set<String> userDateSet = new HashSet<>();
        for (UserSchedulingExcelModel userSchedulingExcelModel : userSchedulingExcelModels) {
            Integer rowNum = userSchedulingExcelModel.getRowNum();
            StringBuilder sb = new StringBuilder();
            sb.append("第").append(rowNum).append("行: ");
            //用户名是否与选择一致校验
            String userName = userSchedulingExcelModel.getUserName();
            if(!checkUserIfConsistent(userName,userSet)){
                errorMsgList.add(sb.append("【用户】").append("不在选择的主办人或替补人中").toString());
                continue;
            }
            String userError = checkPerson(userName, userMap);
            if(Objects.nonNull(userError)){
                errorMsgList.add(sb.append("【用户】").append(userError).toString());
                continue;
            }

            // 【排班日期】校验
            String schedulingDateStr = userSchedulingExcelModel.getSchedulingDate();
            if(org.apache.commons.lang.StringUtils.isBlank(schedulingDateStr)){
                errorMsgList.add(sb.append("【排班日期】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            // 日期格式校验
            Date schedulingDate=DateUtils.convert2Date(schedulingDateStr,DateUtils.YMD2);
            if(Objects.isNull(schedulingDate)){
                errorMsgList.add(sb.append("【排班日期】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            // 历史日期校验
            Date timeAtStartOfDay = DateUtils.getTimeAtStartOfDay(new Date());
            if(schedulingDate.before(timeAtStartOfDay)){
                errorMsgList.add(sb.append("【排班日期】").append(ExcelErrorMsg.HISTORY_DATE_ERROR).toString());
                continue;
            }
            // 最大日期校验
            Date nextMonthMaxDate = DateUtils.convert2Date(DateUtils.getNextMonthMaxDate(), DateUtils.YMD2);
            if(nextMonthMaxDate.before(schedulingDate)){
                errorMsgList.add(sb.append("【排班日期】").append("不可大于下个自然月底").toString());
                continue;
            }
            // 日期占用校验
            if(!checkUserDateOccupied(schedulingDateStr,userName,userDateSet)){
                errorMsgList.add(sb.append(ExcelErrorMsg.SCHEDULE_USER_DATE_REPEAT_ERROR).toString());
                continue;
            }

            // 【参与分案】校验
            String partScheduling = userSchedulingExcelModel.getPartScheduling();
            if(StringUtils.isBlank(partScheduling)){
                errorMsgList.add(sb.append("【参与分案】").append(ExcelErrorMsg.EMPTY_ERROR).toString());
                continue;
            }
            if(!commonCheck.checkPartScheduling(partScheduling)){
                errorMsgList.add(sb.append("【参与分案】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                continue;
            }
            int yCount=0;
            // 班校验
            String scheduling = userSchedulingExcelModel.getScheduling();
            if(StringUtils.isNotBlank(scheduling)){
                if(!checkYValue(scheduling)){
                    errorMsgList.add(sb.append("【班】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                    continue;
                }else {
                    yCount++;
                }

            }
            // 休校验
            String schedulingRest = userSchedulingExcelModel.getSchedulingRest();
            if(StringUtils.isNotBlank(schedulingRest)){
                if(!checkYValue(schedulingRest)){
                    errorMsgList.add(sb.append("【休】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                    continue;
                }else {
                    yCount++;
                }
            }
            // 年假校验
            String annualLeave = userSchedulingExcelModel.getAnnualLeave();
            if(StringUtils.isNotBlank(annualLeave)){
                if(!checkYValue(annualLeave)){
                    errorMsgList.add(sb.append("【年假】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                    continue;
                }else{
                    yCount++;
                }
            }
            // 事假校验
            String compassionateLeave = userSchedulingExcelModel.getCompassionateLeave();
            if(StringUtils.isNotBlank(compassionateLeave)){
                if(!checkYValue(compassionateLeave)){
                    errorMsgList.add(sb.append("【事假】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                    continue;
                }else{
                    yCount++;
                }
            }
            // 病假校验
            String sickLeave = userSchedulingExcelModel.getSickLeave();
            if(StringUtils.isNotBlank(sickLeave)){
                if(!checkYValue(sickLeave)){
                    errorMsgList.add(sb.append("【病假】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                    continue;
                }else {
                    yCount++;
                }
            }
            // 其他校验
            String schedulingOther = userSchedulingExcelModel.getSchedulingOther();
            if(StringUtils.isNotBlank(schedulingOther)){
                if(!checkYValue(schedulingOther)){
                    errorMsgList.add(sb.append("【其他】").append(ExcelErrorMsg.FORMAT_ERROR).toString());
                    continue;
                }else {
                    yCount++;
                }
            }
            // Y个数校验
            if(yCount!=2&&yCount!=1){
                errorMsgList.add(sb.append("【排班排休】最多仅可选择2个最少1个").toString());
                continue;
            }
            // 备注校验
            String remake = userSchedulingExcelModel.getRemake();
            if(StringUtils.isNotBlank(schedulingOther)){
                if(StringUtils.isBlank(remake)){
                    errorMsgList.add(sb.append("【备注】").append("不可为空").toString());
                    continue;
                }
                if(StringUtils.length(remake)>10){
                    errorMsgList.add(sb.append("【备注】").append("不可超过10个字").toString());
                    continue;
                }
            }

        }
        if(!CollectionUtils.isEmpty(errorMsgList)){
            resultMap.put("data", String.join("\n", errorMsgList));
            return ResponseEntity.ok().body(resultMap);
        }
        log.info("文件校验已完成");
        HashMap<String, Object> ossFile = schedulingCheckService.uploadOssFile(file);
        log.info("班表调整导入已完成");
        resultMap.putAll(ossFile);
        return ResponseEntity.ok().body(resultMap);
    }


    /**
     * 检查Excel 表格用户名称，是否与选择的用户名称一致
     * @param excelUserName excel用户
     * @param userNames 选择的用户
     * @return
     */
    public boolean checkUserIfConsistent(String excelUserName, Set<String> userNames){
        if(CollectionUtils.isEmpty(userNames)){
            return false;
        }
        if(userNames.contains(excelUserName)){
            return true;
        }
        return false;
    }

    public void updateRuleConfig(RuleConfigReq configReq, UserModel userModel) {
        if(configReq == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_ERROR_MSG);
        }

        if(StringUtils.isEmpty(configReq.getRuleConfigType()) || StringUtils.isEmpty(configReq.getRuleConfigType())
                || StringUtils.isEmpty(configReq.getBpmSecondCategory()) || StringUtils.isEmpty(configReq.getBpmSecondCategory())
                || StringUtils.isEmpty(configReq.getBpmCode())){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_ERROR_MSG);
        }

        if(configReq.getItemDetails() == null || CollectionUtils.isEmpty(configReq.getItemDetails())){
            throw new CjjClientException(ErrorResponseConstant.PERSON_REQ_DETAIL_ERROR_CODE, ErrorResponseConstant.PERSON_REQ_DETAIL_ERROR_MSG);
        }

        configReq.setUpdatedBy(userModel.getUserName());
        configReq.setUpdatedAt(new Date());

        personMgmRuleConfigRepository.updateRuleConfig(configReq);
    }

    /**
     * 人员信息管理班表调整，获取对应的班表结果
     * @param executeValue
     * @return
     * @throws Exception
     */
    public List<UserSchedulingExcelModel> getPersonExcelModel(JSONObject executeValue) {
        String bucketName = executeValue.getString("bucketName");
        String fileName = executeValue.getString("fileName");
        String folder = executeValue.getString("folder");
        return getPersonExcelModel(bucketName, folder, fileName);
    }
    /**
     * 给发起调用来解析 Excel 信息用的方法
     * 人员信息管理2种
     * @return
     * @throws Exception
     */
    public List<UserSchedulingExcelModel> getPersonExcelModel(String bucketName,String folder,String fileName) {

        try(InputStream inputStream = ossService.downloadFile(bucketName, folder, fileName)){
            List<UserSchedulingExcelModel> userSchedulingExcelModels = parsePersonExcel(inputStream);
            return userSchedulingExcelModels;
        }catch (IOException e){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_MSG);
        }
    }



    /**
     * 解析Excel 中的数据，给发起调用使用
     * 替补人/变更人 排班调整两种
     * @param inputStream
     * @return
     */
    public List<UserSchedulingExcelModel> parsePersonExcel(InputStream inputStream){
        List<UserSchedulingExcelModel> userSchedulingExcelModels;
        try {
            userSchedulingExcelModels = EasyExcel.read(inputStream)
                    .sheet()
                    .head(UserSchedulingExcelModel.class)
                    .registerReadListener(new UserSchedulingRowNumListener())
                    .headRowNumber(1)
                    .doReadSync();
        }catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG);
        }
        return userSchedulingExcelModels;
    }


    /**
     * 1.空值校验
     * 2.系统合法用户校验
     * 3.在职校验
     * 4.数据权限校验
     */
    public String checkPerson(String userName,Map<String, PlcUser> userMap){
        if(org.apache.commons.lang.StringUtils.isBlank(userName)){
            return ExcelErrorMsg.EMPTY_ERROR;
        }
        PlcUser user = userMap.get(userName);
        if(Objects.isNull(user)){
            return "字段内容输入不合法，请使用系统中的用户名！";
        }
        if("DIMISSION".equals(user.getUserStatus())){
            return "人员离职";
        }

        return null;
    }

    /**
     * 任务占用
     * @param userId
     * @return long
     */
    public String checkPersonTaskOccupied(Long userId){
        List<Map<String, BigInteger>> occupiedTasks = personManagementTaskUserMapper.getOccupiedTasksByUserIdAndConfigType(userId, PersonManagementRuleConfigTypeEnum.PERSON.name());
        if(CollectionUtils.isEmpty(occupiedTasks)){
            return null;
        }
        Long taskId = occupiedTasks.get(0).get("task_id").longValue();
        StringBuilder sb=  new StringBuilder();
        sb.append("目前存在于未执行完成的人员信息调整任务中，任务号为:")
                .append(taskId)
                .append("。需等待调整任务执行完成后再次发起！");
        return sb.toString();
    }

    /**
     * 人员日期重复占用
     */
    public boolean checkUserDateOccupied(String schedulingDate,String userName,Set<String> userDateSet){
        boolean res = true;
        String key = userName+schedulingDate;
        if(userDateSet.contains(key)){
            res =  false;
        }
            userDateSet.add(key);
        return res;
    }

    /**
     * 校验Y值
     * @param scheduling
     * @return boolean
     */
    public boolean checkYValue(String scheduling){
        if("Y".equals(scheduling)){
            return true;
        }
        return false;
    }

}
