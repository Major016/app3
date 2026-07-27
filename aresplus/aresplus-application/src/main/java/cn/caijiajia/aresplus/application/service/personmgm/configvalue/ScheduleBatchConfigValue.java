package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.personmgm.SchedulingCheckService;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description 排班批量调整
 * @Date 2023/6/6
 */
@Component
@Slf4j
public class ScheduleBatchConfigValue implements PersonMgmConfigValue{
    @Autowired
    private SchedulingCheckService schedulingCheckService;
    @Resource
    private UserRepository userRepository;

    private String bucketName;
    private String folder;
    private String fileName;
    private Set<String> userSet;

    public Set<String> getUserSet() {
        return userSet;
    }

    public void setUserSet(Set<String> userSet) {
        this.userSet = userSet;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getFolder() {
        return folder;
    }

    public void setFolder(String folder) {
        this.folder = folder;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public boolean checkData() {
        // 空值校验
        if (!checkOssInfo(bucketName,folder,fileName) ) {
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        return true;
    }

    @Override
    public List<Long> getUserIds(String itemCode) {

        if(CollectionUtils.isEmpty(userSet)){
            log.error("【ScheduleBatchConfigValue】提交文件中用户名为空");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_USER_EMPTY_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_USER_EMPTY_ERROR_MSG);
        }
        List<PlcUser> byUserNameSet = userRepository.findByUserNameSet(userSet);
        if(CollectionUtils.isEmpty(byUserNameSet)){
            log.error("【ScheduleBatchConfigValue】无系统用户");
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_USER_NOT_EXISTS_ERROR_MSG);
        }
        List<Long> userIds = byUserNameSet.stream().map(t->t.getId()).collect(Collectors.toList());
        return userIds;
    }

    public Set<String> checkOssFile(String itemCode){
        Set<String> userNames = new HashSet<>();

        List<PersonSchedulingExcelModel> scheduleExcelModel;
        try {
            scheduleExcelModel = schedulingCheckService.getScheduleExcelModel(bucketName,folder,fileName, itemCode);
        }catch (Exception e){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_EXCEL_OTHER_ERROR_MSG);
        }
        if(CollectionUtils.isEmpty(scheduleExcelModel)){
            return userNames;
        }

        for (PersonSchedulingExcelModel personSchedulingExcelModel : scheduleExcelModel) {
            String firstPerson = personSchedulingExcelModel.getFirstPerson();
            String secondPerson = personSchedulingExcelModel.getSecondPerson();
            if(Objects.nonNull(firstPerson)){
                userNames.add(firstPerson);
            }
            if(Objects.nonNull(secondPerson)){
                userNames.add(secondPerson);
            }
        }
        return userNames;
    }

}
