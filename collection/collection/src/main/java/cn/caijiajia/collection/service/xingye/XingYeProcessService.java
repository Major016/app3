package cn.caijiajia.collection.service.xingye;

import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.XingYeBeginTaskBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.AlertFeignDelegator;
import cn.caijiajia.collection.domain.AvayaRecordXingye;
import cn.caijiajia.collection.domain.AvayaRecordXingyeExample;
import cn.caijiajia.collection.dto.PostEmailForm;
import cn.caijiajia.collection.mapper.AvayaRecordXingyeMapper;
import cn.caijiajia.collection.mapper.DbDateMapper;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.collection.util.ZipUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Service
@Slf4j
public class XingYeProcessService {

    @Autowired
    private DbDateMapper dbDateMapper;

    @Autowired
    AvayaRecordXingyeMapper avayaRecordXingyeMapper;

    @Autowired
    private Configs configs;

    @Autowired
    SftpService sftpService;

    @Autowired
    XingYeDownFileExecutor xingYeDownFileExecutor;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private AlertFeignDelegator alertFeignDelegator;


    /**
     * 处理收到的文件
     */
    public void pacFilesToS3(String externalStr) throws CjjServerException {


        log.info("兴业文件打包开始：{}", externalStr);

        // 1、组装批次号，初始化本地零时文件夹，存放零时文件在批次号的文件夹下
        String batchNo = createBatchNo(externalStr);
        log.info("1、批次号：{}", batchNo);


        // 1、1 创建零时文件夹存放打包文件
        File folder = new File(CollectionConstants.XINGYE_FOLDER + "/" + batchNo);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }

        try {
            // 2、音频文件下载到本地 /xingye
            XingYeBeginTaskBo xingYeBeginTaskBo =
                    XingYeBeginTaskBo.builder()
                            .day(batchNo)
                            .build();
            batchService.execute(xingYeDownFileExecutor, xingYeBeginTaskBo);
            log.info("2、下载音频文件：{}", JSONObject.toJSON(xingYeBeginTaskBo));

            // 3、写入打包文件结果文本
            Integer num = createResultFile(batchNo);
            log.info("3、写入打包文件结果文本：{},{}", batchNo, num);

            // 4、打包下载所有的文件，直接吧该批次文件夹打包即可
            log.info("4、打包下载所有的文件：");
            ZipUtil.file2Zip(CollectionConstants.XINGYE_FOLDER + "/" + batchNo, CollectionConstants.XINGYE_FOLDER, batchNo);

            // 5、上传文件到sftp
            log.info("5、上传文件到sftp：");
            sftpService.upload(CollectionConstants.XINGYE_FOLDER + "/" + batchNo + ".zip", configs.getXingYePackConf().getSftpPath(), batchNo + ".zip");

            // 6、发送邮件
            log.info("6、发送邮件：");
            sendEmail(batchNo, num);

        } finally {
            // 7、删除本地零时文件
            FileUtils.deleteAllFilesOfDir(folder);
        }

    }

    private String createBatchNo(String externalStr) {
        // 1、组装下载sftp的文件夹
        Date executeDate = null;
        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
        } else {
            executeDate = dbDateMapper.getDate();
        }

        // 打包前一天的数据，需要日期-1天
        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);

        return new DateTime(executeDate).toString(DateUtils.YMD);

    }

    private Integer createResultFile(String batchNo) {
        AvayaRecordXingyeExample avayaRecordXingyeExample = new AvayaRecordXingyeExample();
        avayaRecordXingyeExample.setOrderByClause(" etl_id asc ");
        avayaRecordXingyeExample.createCriteria().andDayEqualTo(batchNo);
        List<AvayaRecordXingye> avayaRecordXingyes = avayaRecordXingyeMapper.selectByExample(avayaRecordXingyeExample);

        StringBuffer sb = new StringBuffer();
        sb.append("id---手机号---结果---原因");
        sb.append("\r\n");

        for (AvayaRecordXingye a : avayaRecordXingyes) {
            sb.append(a.getId());
            sb.append("---");
            sb.append(a.getCalEd());
            sb.append("---");
            sb.append(a.getStatus());
            sb.append("---");
            sb.append(a.getReason());
            sb.append("\r\n");
        }

        FileUtils.writeStringToFile(CollectionConstants.XINGYE_FOLDER + "/" + batchNo + "/result.txt", sb.toString());

        return avayaRecordXingyes.size();
    }

    private String sendEmail(String batchNo, Integer num) {
        List<String> userEmails = configs.getXingYePackConf().getEmails();
        String downurl = configs.getXingYePackConf().getDownurl();
        if (CollectionUtils.isNotEmpty(userEmails) && num > 0) {

            StringBuffer sb = new StringBuffer();
            sb.append("打包批次号：");
            sb.append(batchNo);
            sb.append("，打包总量：");
            sb.append(num);
            sb.append("\r\n");

            if (StringUtils.isNotEmpty(downurl)) {
                sb.append("使用下载地址下载打包文件：");
                sb.append("\r\n");
                sb.append(downurl);
                sb.append(batchNo);
            }

            PostEmailForm postEmailForm = PostEmailForm.builder()
                    .userEmails(userEmails)
                    .title("兴业音频文件打包")
                    .content(sb.toString())
                    .build();

            alertFeignDelegator.sendEmails(postEmailForm);
        }

        return null;
    }

    /**
     * sftp下载兴业打包文件
     *
     * @param batchNo
     * @param response
     */
    public void downloadByBatchNo(String batchNo, HttpServletResponse response) throws IOException {

        if (StringUtils.isEmpty(batchNo)) {
            throw new CjjClientException(ErrorResponseConstants.DOWN_SFTP_ERROR_CODE, ErrorResponseConstants.DOWN_SFTP_ERROR_MSG + "批次号不能为空");
        }

        InputStream sftpIn = null;
        ServletOutputStream out = response.getOutputStream();

        try {
            sftpIn = sftpService.get(configs.getXingYePackConf().getSftpPath() + "/" + batchNo + ".zip");

            response.reset();
            response.setHeader("content-Type", "application/zip");
            response.setHeader("content-disposition", "attachment;filename=" + batchNo + ".zip");

            int length = 0;
            byte[] content = new byte[1024];
            while ((length = sftpIn.read(content)) != -1) {
                out.write(content, 0, length);
            }
            out.flush();

        } catch (Exception e) {
            log.warn("sftp下载兴业打包异常：{}", batchNo, e);
            throw new CjjClientException(e);
        } finally {
            if (out != null) {
                out.close();
            }

            if (sftpIn != null) {
                sftpIn.close();
            }
        }

    }

}
