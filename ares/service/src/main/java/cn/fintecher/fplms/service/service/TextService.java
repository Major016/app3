package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.TagLevel;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.TagLog;
import cn.fintecher.fplms.entity.domain.UserTag;
import org.apache.commons.io.FileUtils;
import org.apache.http.entity.ContentType;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 3:04 下午 2020/11/26
 */
public class TextService {
    @Autowired
    private UploadFileService uploadFileService;

    /**
     * 生成txt文件并返回文件
     *
     * 删除临时文件
     * File file1 = new File(file.getAbsolutePath());
     * file1.delete();
     *
     */
    public UploadFile generateTxtFile(List<String> list, String butchNumber) {
        OutputStreamWriter osw;
        BufferedWriter bw;
        File file = null;
        try {
            //生成txt文件
            String path = FileUtils.getTempDirectoryPath().concat(butchNumber + ".txt");
            file = new File(path);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
            }
            file.createNewFile();
            osw = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            bw = new BufferedWriter(osw);
            for (String s : list) {
                bw.write(s);
                bw.newLine();
            }
            bw.flush();
            //上传文件服务器
            FileInputStream fileInputStream = new FileInputStream(file);
            MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(), ContentType.APPLICATION_OCTET_STREAM.toString(), fileInputStream);
            return uploadFileService.fileUpload(multipartFile);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            // 删除临时文件
            if (Objects.nonNull(file) && (file.exists() && file.isFile())) {
                try {
                    Files.delete(file.toPath());
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    /**
     * 计算标签过期日期
     */
    public void calcExpirationDate(UserTag userTag) {
        switch (userTag.getExpireType()) {
            case MONTH:
                userTag.setExpirationDate(getDateAfterMonth(userTag.getReviewerDate(), userTag.getExpirationMonth()));
                break;
            case FOREVER:
                userTag.setExpirationDate(null);
                break;
            default:
                break;
        }
    }

    /**
     * 生成标签日志
     */
    public TagLog generateLog(TagLevel tagLevel, CaseInfo caseInfo,String customerName, String phoneNo, String idCard, Long agentId, String agentName, String agentCode) {
        TagLog tagLog = new TagLog();
        tagLog.setTagLevel(tagLevel);
        tagLog.setCaseInfo(caseInfo);
        tagLog.setPhoneNo(phoneNo);
        tagLog.setIdCard(idCard);
        tagLog.setAgentId(agentId);
        tagLog.setAgentCode(agentCode);
        tagLog.setAgentName(agentName);
        tagLog.setCustomerName(customerName);
        tagLog.setCreatedAt(ZwDateUtil.getNowDateTime());
        tagLog.setUpdatedAt(ZwDateUtil.getNowDateTime());
        return tagLog;
    }

    /**
     * 获取指定日期N月后的日期
     */
    private Date getDateAfterMonth(Date date, int n) {
        DateTime dateTime = new DateTime(date);
        int day = dateTime.getDayOfMonth();
        Date newDate = dateTime.plusMonths(n).toDate();
        int newDay = new DateTime(newDate).getDayOfMonth();
        if (day != newDay) {
            return new DateTime(newDate).plusDays(1).toDate();
        } else {
            return newDate;
        }
    }
}
