package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmTaskInfoService;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.personmgm.PersonScheduleOperationTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.PERSON_MGM_BPM_CREATE_OSS_URL_ERROR_CODE;
import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.PERSON_MGM_BPM_CREATE_OSS_URL_ERROR_MSG;

/**
 * @Author dengyuanshuai
 * @Description 主办人班表调整
 * @Date 2023/6/8
 */
@Component
@Slf4j
public class PersonScheduleAdjustConfigValue implements PersonMgmConfigValue{
    @Autowired
    private PersonMgmTaskInfoService personMgmTaskInfoService;

    private String operationType;
    private String bucketName;
    private String folder;
    private String fileName;

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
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
        if(Objects.isNull(operationType)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        if(!checkPersonScheduleOperationTypeEnum(operationType)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_SCHEDULE_PARAMS_VALUE_ERROR_MSG);
        }
        if(PersonScheduleOperationTypeEnum.SCHEDULE.name().equals(operationType) && !checkOssInfo(bucketName,folder,fileName)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_CODE, ErrorResponseConstant.PERSON_MGM_TASK_CONFIG_VALUE_FIELD_NULL_ERROR_MSG);
        }
        return true;
    }

    @Override
    public Object getConfigDataView(JSONObject executeValue) {
        String operationType = executeValue.getString("operationType");
        if(PersonScheduleOperationTypeEnum.DIMISSION.name().equals(operationType)){
            return PersonScheduleOperationTypeEnum.DIMISSION.getDesc();
        }
        String fileName = executeValue.getString("fileName");
        String folder = executeValue.getString("folder");
        String keyName = folder + "/" + fileName;
        String url;
        try {
            url =personMgmTaskInfoService.generateDownloadUrl(keyName);
        }catch (Exception e){
            log.error("生成oss下载地址异常");
            throw new CjjClientException(PERSON_MGM_BPM_CREATE_OSS_URL_ERROR_CODE,PERSON_MGM_BPM_CREATE_OSS_URL_ERROR_MSG);
        }
        return url;
    }
}
