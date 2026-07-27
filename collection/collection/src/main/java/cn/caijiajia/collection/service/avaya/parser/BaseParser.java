package cn.caijiajia.collection.service.avaya.parser;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CommonStatusEnum;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.AvayaFileProcess;
import cn.caijiajia.collection.mapper.AvayaFileProcessMapper;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.ParseCsvUtils;
import com.amazonaws.util.IOUtils;
import com.csvreader.CsvReader;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * 基本的文件解析器
 * Created by xuhualong on 2017/1/4.
 */
@Slf4j
public abstract class BaseParser {
    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;
    @Autowired
    private Configs configs;
    @Autowired
    private AvayaFileProcessMapper avayaFileProcessMapper;

    /**
     * csv文件解析
     *
     * @param fileProcess
     */
    public void parse(AvayaFileProcess fileProcess) {
        updateProcessStatus(fileProcess, CommonStatusEnum.PROCESSING);
        try {
            //1.将获取到的文件保存在临时文件
            File folder = new File(CollectionConstants.TMP_AVAYA_FILE_FOLDER);
            if (!folder.exists()) {
                folder.mkdirs();

            }
            loadFile(CollectionConstants.TMP_AVAYA_FILE_FOLDER + "/" + fileProcess.getFileName(), fileProcess.getS3FileName());

            CsvReader csvReader = new CsvReader(CollectionConstants.TMP_AVAYA_FILE_FOLDER + "/" + fileProcess.getFileName(), ',', Charset.forName("UTF-8"));
            csvReader.readHeaders();
            Date dataTime = new DateTime(fileProcess.getCreatedAt()).minusDays(1).toDate();

            parse(csvReader, dataTime, fileProcess.getSourceId());
            csvReader.close();
            updateProcessStatus(fileProcess, CommonStatusEnum.DONE);
        } catch (Exception e) {
            log.error(ErrorResponseConstants.FILE_PROCESS_ERROR, e);
            updateProcessStatus(fileProcess, CommonStatusEnum.INIT);
        }
    }

    /**
     * 更新处理的状态
     *
     * @param fileProcess
     * @param status
     */
    private void updateProcessStatus(AvayaFileProcess fileProcess, CommonStatusEnum status) {
        AvayaFileProcess record = new AvayaFileProcess();
        record.setProcessStatus(status.toString());
        record.setId(fileProcess.getId());
        avayaFileProcessMapper.updateByPrimaryKeySelective(record);
    }

    /**
     * 解析抽象方法
     *
     * @param csvReader
     * @param date
     * @throws Exception
     */
    protected abstract void parse(CsvReader csvReader, Date date, String sourceId) throws Exception;

    /**
     * 从s3下载对应的文件
     *
     * @param localPath
     * @param fileName
     * @throws IOException
     */
    private void loadFile(String localPath, String fileName) throws IOException {
        InputStream is = null;
        OutputStream os = null;
        try {
            is = s3Service.downloadFile(avayaBucketName, fileName);
            os = new FileOutputStream(localPath);
            IOUtils.copy(is, os);
        } finally {
            if (is != null) {
                is.close();
            }
            if (os != null) {
                os.close();
            }
        }
    }

    protected abstract String getParserName();

    /**
     * 或者csv的转换配置
     *
     * @return
     */
    public Map<String, String> getParseConfig() {
        Map<String, Map<String, String>> map = configs.getAvayaCsvParseConfig();
        return map.get(getParserName());
    }

    /**
     * 将csv的一个单元格转换为具体对象的一个值
     *
     * @param o
     * @param csvReader
     * @throws Exception
     */
    public void setAllFieldValue(Object o, CsvReader csvReader) throws Exception {
        Map<String, String> config = getParseConfig();
        ParseCsvUtils.setAllFieldValue(o, csvReader, config);
    }

}
