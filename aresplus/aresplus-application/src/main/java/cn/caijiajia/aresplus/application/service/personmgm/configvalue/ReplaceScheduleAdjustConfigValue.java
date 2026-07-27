package cn.caijiajia.aresplus.application.service.personmgm.configvalue;

import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmTaskInfoService;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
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
 * @Description 替补人班表调整
 * @Date 2023/6/8
 */
@Component
@Slf4j
public class ReplaceScheduleAdjustConfigValue  implements PersonMgmConfigValue {
    @Autowired
    private PersonMgmTaskInfoService personMgmTaskInfoService;

    private String bucketName;
    private String folder;
    private String fileName;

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
    public Object getConfigDataView(JSONObject executeValue) {
        if (Objects.isNull(executeValue)) {
            log.error("executeValue为空");
            return null;
        }
        String fileName = executeValue.getString("fileName");
        String folder = executeValue.getString("folder");
        String bucketName = executeValue.getString("bucketName");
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
