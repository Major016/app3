package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.repository.personmgm.PersonManagementTaskRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.revertJson.RevertJsonConfigValue;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.ItemCodeEnum;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleExecType;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleMutiExecType;
import cn.caijiajia.aresplus.dto.enums.personmgm.ScheduleSingleExecType;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.personmgm.RuleTaskResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.TaskDetailResponse;
import cn.caijiajia.aresplus.dto.resp.personmgm.TaskInfoWithDetailsResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementTask;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PersonMgmTaskInfoService implements ApplicationContextAware {

    @Value("${aresplus.person.excel.file.bucketName}")
    private String bucketName;

    @Value("${aresplus.person.excel.file.folderName}")
    private String excelFolderName;

    @Value("${aresplus.person.attach.file.folderName}")
    private String attachFolderName;

    @Value("${aresplus.person.download.baseurl}")
    private String downloadBaseUrl;

    @Resource
    private OssService ossService;

    @Resource
    private PersonManagementTaskRepository taskRepository;

    @Resource
    private SchedulingCheckService schedulingCheckService;

    private ApplicationContext applicationContext;

    @Resource
    private UserRepository userRepository;

    /**
     * 包装类

     * @param bpmOrderNo
     * @param bpmStatus
     * @param createdBy

     * @param ruleName
     * @param mainRuleCategory
     * @param subRuleCategory
     * @param ruleConfigType
     * @param executionState
     * @param taskId
     * @return
     */
    public PersonManagementTask packageQueryParam(String bpmOrderNo,
                                                  String bpmStatus, String createdBy,
                                                  String ruleName, String mainRuleCategory,
                                                  String subRuleCategory, String ruleConfigType, String executionState,
                                                  Long taskId) {
        PersonManagementTask personManagementTask = new PersonManagementTask();
        personManagementTask.setBpmOrderNo(bpmOrderNo);
        personManagementTask.setBpmResult(bpmStatus);
        personManagementTask.setCreatedBy(createdBy);
        personManagementTask.setRuleName(ruleName);
        personManagementTask.setBpmSecondCategory(mainRuleCategory);
        personManagementTask.setBpmThirdCategory(subRuleCategory);
        personManagementTask.setRuleConfigType(ruleConfigType);
        personManagementTask.setStatus(executionState);
        personManagementTask.setId(taskId);

        return personManagementTask;
    }

    public PageInfo<RuleTaskResponse> queryTaskByParam(PersonManagementTask personManagementTask,
                                                       Integer page, Integer size,
                                                       Date startingTime, Date endingTime,
                                                       Date startEffectiveTime, Date endEffectiveTime) {
        PageInfo<RuleTaskResponse> taskPageInfo = taskRepository.queryTaskByParam(personManagementTask, page+1, size, startingTime, endingTime, startEffectiveTime, endEffectiveTime);
        return taskPageInfo;
    }

    /**
     * 中止任务执行
     * @param taskIds
     */
    public void stopTask(List<Long> taskIds) {
        if(CollectionUtils.isEmpty(taskIds)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_STOP_NULL_CODE, ErrorResponseConstant.PERSON_MGM_TASK_STOP_NULL_MSG);
        }

        taskRepository.stopTask(taskIds);
    }


    /**
     * 解析后的userName->realName
     * @param scheduleExcelModules
     */
    public void scheduleExcelModulesRealNameSet(List<PersonSchedulingExcelModel> scheduleExcelModules){
        if(!CollectionUtils.isEmpty(scheduleExcelModules)){
            List<String> userNames = new ArrayList<>();
            scheduleExcelModules.forEach(s->{
                if(Objects.nonNull(s.getFirstPerson())){
                    userNames.add(s.getFirstPerson());
                }
                if(Objects.nonNull(s.getSecondPerson())){
                    userNames.add(s.getSecondPerson());
                }
            });
            List<String> distinctUserNames = userNames.stream().distinct().collect(Collectors.toList());
            List<PlcUser> byUserNames = userRepository.findByUserNames(distinctUserNames);
            Map<String, String> userMap = byUserNames.stream().collect(Collectors.toMap(PlcUser::getUserName, PlcUser::getRealName));
            scheduleExcelModules.forEach(schedulingExcelModel->{
                String firstPerson = schedulingExcelModel.getFirstPerson();
                String secondPerson = schedulingExcelModel.getSecondPerson();
                if(Objects.nonNull(firstPerson)){
                    schedulingExcelModel.setFirstPerson(userMap.getOrDefault(firstPerson,firstPerson));
                }
                if(Objects.nonNull(secondPerson)){
                    schedulingExcelModel.setSecondPerson(userMap.getOrDefault(secondPerson,secondPerson));
                }
            });
        }
    }


    /**
     * 查询任务执行明细
     *
     * @param taskId
     * @return
     */
    public TaskInfoWithDetailsResponse queryTaskDetails(Long taskId) {
        PersonManagementTask personManagementTask = taskRepository.queryTaskById(taskId);
        TaskInfoWithDetailsResponse taskInfoWithDetailsResponse = taskRepository.queryTaskDetails(personManagementTask);
        //是否有附件，生成附件链接
        String attach = personManagementTask.getAttach();
        if(StringUtils.isNotBlank(attach)){
            taskInfoWithDetailsResponse.setAttachUrl(generateDownloadUrl(attach));
        }
        //班表调整额外的操作
        List<TaskDetailResponse> executionResultDetail = taskInfoWithDetailsResponse.getExecutionResultDetail();
        executionResultDetail.forEach(item ->{
            if(ScheduleMutiExecType.checkIfIllegalCode(item.getItemCode())){
                JSONObject executeValue = item.getExecuteValue();
                String fileName = executeValue.get("fileName").toString();
                if(StringUtil.isNotEmpty(fileName)){
                    try {
                        List<PersonSchedulingExcelModel> scheduleExcelModules = getScheduleExcelModule(fileName, item.getItemCode());
                        item.setAdjustmentMode("批量调整");
                        if(!CollectionUtils.isEmpty(scheduleExcelModules)){
                            scheduleExcelModulesRealNameSet(scheduleExcelModules);
                            item.setExcelModel(scheduleExcelModules);
                        }
                    } catch (IOException e) {
                        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE,
                                ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG);
                    }
                }
            }else if(ScheduleExecType.checkIfIllegalCode(item.getItemCode())){
                JSONObject executeValue = item.getExecuteValue();
                String itemCode = item.getItemCode();
                String beanName = ScheduleSingleExecType.getBeanName(itemCode);
                RevertJsonConfigValue revertJsonConfigValue = (RevertJsonConfigValue) applicationContext.getBean(beanName);
                PersonSchedulingExcelModel personSchedulingExcelModel = revertJsonConfigValue.revertJson(JSON.toJSONString(executeValue));

                item.setAdjustmentMode("单笔调整");
                item.setExcelModel(Collections.singletonList(personSchedulingExcelModel));
            }else if(ItemCodeEnum.PERSON_INFO_SCHEDULE_ADJUST.getCode().equals(item.getItemCode()) || ItemCodeEnum.REPLACE_SCHEDULE_ADJUST.getCode().equals(item.getItemCode())) {
                //下载链接生成
                try {
                    JSONObject executeValue = item.getExecuteValue();
                    String fileName = executeValue.getString("fileName");
                    String folder = executeValue.getString("folder");
                    String keyName = folder + "/" + fileName;
                    executeValue.put("fileUrl",generateDownloadUrl(keyName));
                    item.setExecuteValue(executeValue);
                }catch (Exception e){
                    log.error("班表下载地址生成异常");
                }
            }


        });

        return taskInfoWithDetailsResponse;
    }

    /**
     * 获取上传Excel Url 地址
     * @param taskId
     * @param itemCode
     * @return
     */
    public String getUploadFile(Long taskId, String itemCode) {
        String fileName = taskRepository.queryFileName(taskId, itemCode);
        String keyName = excelFolderName + "/" + fileName;

        /**
         * 上传成功后生产路径地址
         */
        Instant instant = Instant.now().plusSeconds(60*60*24*30);
        Date date = new Date(instant.toEpochMilli());
        String generateUrl = ossService.generateUrl(bucketName, keyName, date);
        generateUrl = generateUrl.replace("-internal", "");

        return generateUrl;
    }

    /**
     * 获取上传Excel Url 地址
     * @param bucketName
     * @param keyName
     * @param minute
     * @return
     */
    public String getOssFileUrlByFile(String bucketName,String keyName,long minute) {
        /**
         * 上传成功后生产路径地址
         */
        Instant instant = Instant.now().plusSeconds(minute*60);
        Date date = new Date(instant.toEpochMilli());
        String generateUrl = ossService.generateUrl(bucketName, keyName, date);
        generateUrl = generateUrl.replace("-internal", "");

        return generateUrl;
    }

    public List<PersonSchedulingExcelModel> getScheduleExcelModule(String fileName, String itemCode) throws IOException {
        String keyName = excelFolderName + "/" + fileName;

        List<PersonSchedulingExcelModel> personSchedulingExcelModels = null;
        try(InputStream inputStream = ossService.downloadFile(bucketName, keyName)){
            personSchedulingExcelModels = schedulingCheckService.parasExcel(inputStream, itemCode);
        }catch (Exception e){
            if(e instanceof CjjClientException){
                throw e;
            }
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_MSG, e);
        }

        if(personSchedulingExcelModels == null){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG);
        }

        return personSchedulingExcelModels;
    }


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 上传附件
     * @param file
     * @return CommonResult
     */
    public CommonResult uploadAttachment(MultipartFile file){
        try (InputStream inputStream = file.getInputStream()) {
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            // 获取文件扩展名
            String fileExt = FilenameUtils.getExtension(originalFilename);
            // 生成新的文件名
            String newFilename = UUID.randomUUID() + (StringUtils.isNotBlank(fileExt)? "." + fileExt : "");
            String keyName = attachFolderName + "/" + newFilename;
            String contentType = file.getContentType();
            ossService.uploadFile(bucketName, keyName, inputStream, contentType);
            HashMap<String, Object> stringHashMap = new HashMap<>(5);
            stringHashMap.put("bucketName", bucketName);
            stringHashMap.put("fileName", newFilename);
            stringHashMap.put("folder", attachFolderName);
            stringHashMap.put("fileType", contentType);
            stringHashMap.put("size", file.getSize());
            return new CommonResult(200, "成功",stringHashMap);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_ATTACH_UPLOAD_ERROR_CODE,ErrorResponseConstant.PERSON_ATTACH_UPLOAD_ERROR_MSG);
        }
    }

    /**
     * 下载oss
     * @param ossKeyName
     * @param response
     * @return
     */
    public void downLoadFromOss(String ossKeyName, HttpServletResponse response){
        try (InputStream inputStream = ossService.downloadFile(bucketName,ossKeyName)) {
            OutputStream out = response.getOutputStream();
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition","attachment;filename="+ URLEncoder.encode(FilenameUtils.getName(ossKeyName), "utf-8"));
            out.write(bytes);
            out.flush();
        } catch (Exception e) {
            log.error("oss文件：{}下载失败",ossKeyName);
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_CODE,
                    ErrorResponseConstant.PERSON_MGM_TASK_OSS_DOWNLOAD_ERROR_MSG);
        }
    }

    /**
     * 生成内部下载链接
     * @param ossKeyName oss路径folder+filename
     * @return url
     */
    public String generateDownloadUrl(String ossKeyName){
        StringBuilder sb = new StringBuilder();
        sb.append(downloadBaseUrl);
        sb.append("?ossKeyName=");
        sb.append(ossKeyName);
        return sb.toString();
    }

}
