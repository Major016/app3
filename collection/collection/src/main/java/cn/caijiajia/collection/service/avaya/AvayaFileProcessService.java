package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.avaya.ParserFileBeginTaskBo;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.constant.AvayaFileParserEnum;
import cn.caijiajia.collection.common.constant.AvayaFileTypeEnum;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CommonStatusEnum;
import cn.caijiajia.collection.configuration.AvayaSftp2S3Conf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.AvayaFileProcess;
import cn.caijiajia.collection.domain.AvayaFileProcessExample;
import cn.caijiajia.collection.mapper.AvayaFileProcessMapper;
import cn.caijiajia.collection.mapper.DbDateMapper;
import cn.caijiajia.collection.service.avaya.parser.BaseParser;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * avaya文件处理
 * Created by xuhualong on 2016/12/28.
 */
@Service
public class AvayaFileProcessService {
    @Autowired
    private DbDateMapper dbDateMapper;

    @Autowired
    private String avayaBucketName;
    @Autowired
    private S3Service s3Service;

    @Autowired
    private AvayaFileProcessMapper avayaFileProcessMapper;


    @Autowired
    private Configs configs;

    private Logger logger = LoggerFactory.getLogger(AvayaFileProcessService.class);

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    SftpService sftpService;

    @Autowired
    ParserFileExecutor parserFileExecutor;

    @Autowired
    private BatchExecutorService batchService;

    @Autowired
    private ApplicationContext applicationContext;


    /**
     * 处理收到的文件
     *
     * @param file
     * @param returnMap
     */
    @SuppressWarnings("all")
    public void saveFile(MultipartFile file, Map returnMap, AvayaFileTypeEnum fileTypeEnum, String subType, String sourceId) throws IOException {

        //1.将获取到的文件保存在临时文件
        SimpleDateFormat sdf = new SimpleDateFormat(CollectionConstants.SIMPLE_FORMAT_DATE);
        String dateStr = sdf.format(dbDateMapper.getDate());

        // 取得当前上传文件的文件名称
        String uploadFileName = file.getOriginalFilename();
        // 如果名称不为“”,说明该文件存在，否则说明该文件不存在
        if (StringUtils.isNotEmpty(uploadFileName)) {
            // 重命名上传后的文件名
            String fileName = CollectionConstants.AVAYA + dateStr + "_" + file.getOriginalFilename();
            createTmpFolder();
            // 定义上传路径
            String path = CollectionConstants.TMP_AVAYA_FILE_FOLDER + "/" + fileName;
            File localFile = new File(path);
            file.transferTo(localFile);
            uploadFileToS3(localFile, CollectionConstants.AVAYA + "/" + dateStr);
            saveFileProcess(CollectionConstants.AVAYA + "/" + dateStr + "/" + fileName, fileName, fileTypeEnum, subType, sourceId);
            localFile.deleteOnExit();
        }

    }

    private void createTmpFolder() {
        File folder = new File(CollectionConstants.TMP_AVAYA_FILE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();

        }
    }

    private void saveFileProcess(String fileName, String originalFileName, AvayaFileTypeEnum fileTypeEnum, String subType, String sourceId) {
        AvayaFileProcess record = new AvayaFileProcess();
        record.setFileName(originalFileName);
        record.setS3FileName(fileName);
        record.setType(fileTypeEnum.toString());
        record.setSubType(subType);
        record.setProcessStatus(CommonStatusEnum.INIT.toString());
        record.setSourceId(sourceId);
        avayaFileProcessMapper.insertSelective(record);

    }

    private void saveFileProcessForCreate(String fileName, String originalFileName, AvayaFileTypeEnum fileTypeEnum, String subType, Date createDate) {
        AvayaFileProcess record = new AvayaFileProcess();
        record.setFileName(originalFileName);
        record.setS3FileName(fileName);
        record.setType(fileTypeEnum.toString());
        record.setSubType(subType);
        record.setProcessStatus(CommonStatusEnum.INIT.toString());
        record.setCreatedAt(createDate);
        avayaFileProcessMapper.insertSelective(record);

    }


    private void uploadFileToS3(File file, String folderName) {
        s3Service.uploadFile(avayaBucketName, folderName, file);
    }

    /**
     * 文件处理
     */
    @Deprecated
    public void processAvayaFile() {

        File folder = new File(CollectionConstants.TMP_AVAYA_FILE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();

        }
        List<AvayaFileProcess> list = getUnProcessFileList();
        logger.info("文件处理内容:" + JSON.toJSONString(list));
        if (CollectionUtils.isNotEmpty(list)) {
            for (AvayaFileProcess process : list) {
                try {
                    distributedLock.lock("collection.processAvayaFile" + process.getId(), 300);

                    // 多点并发情况需要重新查询状态，防止重复解析
                    AvayaFileProcess avayaFileProcess = avayaFileProcessMapper.selectByPrimaryKey(process.getId());
                    if (CommonStatusEnum.INIT.toString().equals(avayaFileProcess.getProcessStatus())) {
                        BaseParser parser = findParer(process);
                        if (null != parser) {
                            logger.warn("执行数据转换:" + process);
                            parser.parse(process);
                            logger.warn("执行数据转换完毕:" + process);

                        } else {
                            logger.warn("找不到parser", JSON.toJSONString(process));
                            AvayaFileProcess record = new AvayaFileProcess();
                            record.setProcessStatus("INIT_TO_PROCESS");
                            record.setId(process.getId());
                            avayaFileProcessMapper.updateByPrimaryKeySelective(record);
                        }
                    }

                } finally {
                    distributedLock.unlock("collection.processAvayaFile" + process.getId());

                }
            }

        }
        try {
            FileUtils.deleteAllFilesOfDir(folder);
        } catch (Exception e) {
            logger.error("删除文件失败", e);
        }

    }

    /**
     * 文件处理重构
     */
    public void processAvayaFileV2(String s) {

        File folder = new File(CollectionConstants.TMP_AVAYA_FILE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();

        }
        ParserFileBeginTaskBo parserFileBeginTaskBo = ParserFileBeginTaskBo.builder().type(s).build();
        batchService.execute(parserFileExecutor, parserFileBeginTaskBo);
        try {
            FileUtils.deleteAllFilesOfDir(folder);
        } catch (Exception e) {
            logger.error("删除文件失败", e);
        }

    }

    public BaseParser findParer(AvayaFileProcess process) {
        AvayaFileParserEnum parserEnum = AvayaFileParserEnum.getParser(process.getType(), process.getSubType());
        BaseParser parser = null;
        if (StringUtils.isNotEmpty(parserEnum.getImplName())) {
            parser = (BaseParser) applicationContext.getBean(parserEnum.getImplName());

        }

        return parser;
    }

    private List<AvayaFileProcess> getUnProcessFileList() {

        AvayaFileProcessExample example = new AvayaFileProcessExample();
        example.createCriteria().andProcessStatusEqualTo(CommonStatusEnum.INIT.toString());
        example.setOrderByClause("created_at limit 100");
        return avayaFileProcessMapper.selectByExample(example);


    }

    /**
     * 处理收到的文件
     *
     */
    public void transFileSftpToS3(String externalStr) {

        logger.info("下载avaya文件开始：{}", externalStr);

        Date createDate = new Date();

        // 1、组装下载sftp的文件夹
        Date executeDate = dbDateMapper.getDate();
        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
        }

        createDate = executeDate;

        // avaya推送的是前一天的数据，需要日期-1天
        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);

        String sftpFolder = DateUtils.convert2Str(executeDate);
        String s3Folder = DateUtils.convert2Str(createDate, DateUtils.YMD2);

        // 2、下载结果文件文件：REUSLTFILE
        downResultFile(sftpFolder, s3Folder, createDate);

        // 3、下载原始文件
        downOriginalFile(sftpFolder, s3Folder, createDate);

        // 3、下载报表文件
        downReportFile(sftpFolder, s3Folder, createDate);

        logger.info("下载avaya文件结束：sftpFolder：{}, s3Folder：{}", sftpFolder, s3Folder);

    }

    private void downResultFile(String sftpFolder, String s3Folder, Date createDate) {
        saveFile(CollectionConstants.AVAYA_REUSLTFILE_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REUSLTFILE, "1", createDate);
    }

    private void downOriginalFile(String sftpFolder, String s3Folder, Date createDate) {
        saveFile(CollectionConstants.AVAYA_AGENT_ORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "1", createDate);
        saveFile(CollectionConstants.AVAYA_YCWHORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "2", createDate);
        saveFile(CollectionConstants.AVAYA_MANUAL_ORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "3", createDate);
        saveFile(CollectionConstants.AVAYA_TASK_ORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "4", createDate);
    }

    private void downReportFile(String sftpFolder, String s3Folder, Date createDate) {
        saveFile(CollectionConstants.AVAYA_TASK_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "1", createDate);
        saveFile(CollectionConstants.AVAYA_TASK_AGENT_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "2", createDate);
        saveFile(CollectionConstants.AVAYA_TASK_STATUS_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "3", createDate);
        saveFile(CollectionConstants.AVAYA_AGENT_WORK_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "4", createDate);
        saveFile(CollectionConstants.AVAYA_AGENT_WORK_DAY_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "5", createDate);
        saveFile(CollectionConstants.AVAYA_AGENT_WORK_HOUR_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "6", createDate);
    }

    /**
     *
     * @author changyong
     * @date 2018/9/11 | 下午5:28
     *
     * @Description:
     *      保存文件到s3
     *
     * @param: 
     * @return: 
     */
    public void saveFile(String avayaFileName, String sftpFolder, String s3Folder, AvayaFileTypeEnum fileTypeEnum, String subType, Date createDate) {

        String downAvayaLockKey = CollectionConstants.AVAYA + "_DOWN_FILE_" + s3Folder + avayaFileName;

        distributedLock.lock(downAvayaLockKey);
        try {

            // 定义文件名称
            String fileName = CollectionConstants.AVAYA + s3Folder + "_" + avayaFileName;

            logger.info("avaya文件{}处理开始", fileName);

            // 查询是否sftp上传s3，没有就上传
            List<AvayaFileProcess> avayaFileProcessesList = getFileProcessByFileName(fileName);
            if (CollectionUtils.isEmpty(avayaFileProcessesList)) {
                SftpServer sftpServer = configs.getSftpServer();

                // 定义文件路径
                String folderName = CollectionConstants.AVAYA + "/" + s3Folder;

                // 定义sftp文件名路径
                String sftpName = sftpServer.getPath() + "/" + sftpFolder + "/" + avayaFileName;

                // avaya原始拨打结果
                InputStream fileStream = sftpService.get(sftpName);

                if (fileStream != null) {
                    s3Service.uploadFile(avayaBucketName, folderName, fileName, fileStream, "cvs", 150000000);

                    saveFileProcessForCreate(CollectionConstants.AVAYA + "/" + s3Folder + "/" + fileName, fileName, fileTypeEnum, subType, createDate);
                }

            }

            logger.info("avaya文件{}处理结束", fileName);

        } catch (Exception e) {
            logger.error("sftp文件{}传输到s3异常：", downAvayaLockKey, e);
        } finally {
            distributedLock.unlock(downAvayaLockKey);
        }

    }

    private List<AvayaFileProcess> getFileProcessByFileName(String fileName) {
        AvayaFileProcessExample example = new AvayaFileProcessExample();
        example.createCriteria().andFileNameEqualTo(fileName);
        return avayaFileProcessMapper.selectByExample(example);
    }

    /**
     * 处理收到的文件
     *
     */
    public void transFileSftpToS3V2(String externalStr) {

        logger.info("同步avaya文件开始：{}", externalStr);

        // 1、组装下载sftp的文件夹
        Date executeDate = dbDateMapper.getDate();
        if (org.apache.commons.lang.StringUtils.isNotEmpty(externalStr)) {
            executeDate = DateUtils.getExecuteDate(externalStr, DateUtils.YMD_FORMATTER);
        }

        Date createDate = executeDate;

        // avaya推送的是前一天的数据，需要日期-1天
        executeDate = org.apache.commons.lang3.time.DateUtils.addDays(executeDate, -1);

        String sftpFolder = DateUtils.convert2Str(executeDate);
        String s3Folder = DateUtils.convert2Str(createDate, DateUtils.YMD2);

        // 2、下载结果文件文件：REUSLTFILE
//        downResultFile(sftpFolder, s3Folder, createDate);

        // 3、下载原始文件
        downOriginalFileV2(sftpFolder, s3Folder, createDate);

        // 3、下载报表文件
        downReportFileV2(sftpFolder, s3Folder, createDate);

        logger.info("下载avaya文件结束：sftpFolder：{}, s3Folder：{}", sftpFolder, s3Folder);

    }

    private void downReportFileV2(String sftpFolder, String s3Folder, Date createDate) {
        saveFileV2(CollectionConstants.AVAYA_TASK_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "1", createDate);
        saveFileV2(CollectionConstants.AVAYA_TASK_AGENT_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "2", createDate);
        saveFileV2(CollectionConstants.AVAYA_TASK_STATUS_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "3", createDate);
        saveFileV2(CollectionConstants.AVAYA_AGENT_WORK_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "4", createDate);
        saveFileV2(CollectionConstants.AVAYA_AGENT_WORK_DAY_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "5", createDate);
        saveFileV2(CollectionConstants.AVAYA_AGENT_WORK_HOUR_REPORT_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.REPORT, "6", createDate);
    }

    private void downOriginalFileV2(String sftpFolder, String s3Folder, Date createDate) {
        saveFileV2(CollectionConstants.AVAYA_AGENT_ORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "1", createDate);
        saveFileV2(CollectionConstants.AVAYA_YCWHORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "2", createDate);
        saveFileV2(CollectionConstants.AVAYA_MANUAL_ORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "3", createDate);
        saveFileV2(CollectionConstants.AVAYA_TASK_ORIGINAL_FILE_NAME, sftpFolder, s3Folder, AvayaFileTypeEnum.ORIGINAL, "4", createDate);
    }

    /**
     *
     * @author changyong
     * @date 2018/9/11 | 下午5:28
     *
     * @Description:
     *      保存文件到s3
     *
     * @param:
     * @return:
     */
    public void saveFileV2(String avayaFileName, String sftpFolder, String s3Folder, AvayaFileTypeEnum fileTypeEnum, String subType, Date createDate) {

        String downAvayaLockKey = CollectionConstants.AVAYA + "_DOWN_FILE_" + s3Folder + avayaFileName;

        distributedLock.lock(downAvayaLockKey);
        try {

            // 定义文件名称
            String fileName = CollectionConstants.AVAYA + s3Folder + "_" + avayaFileName;

            logger.info("avaya文件{}处理开始", fileName);

            // 查询是否sftp上传s3，没有就上传
            List<AvayaFileProcess> avayaFileProcessesList = getFileProcessByFileName(fileName);
            if (CollectionUtils.isEmpty(avayaFileProcessesList)) {
                SftpServer sftpServer = configs.getSftpServer();

                // 定义文件路径
                String folderName = CollectionConstants.AVAYA + "/" + s3Folder;

                // 定义sftp文件名路径
                String sftpName = sftpServer.getNewpath() + "/" + sftpFolder + "/" + fileTypeEnum.name().toLowerCase() + "/" + subType + "/" + avayaFileName;

                // avaya原始拨打结果
                InputStream fileStream = sftpService.get(sftpName);

                if (fileStream != null) {
                    s3Service.uploadFile(avayaBucketName, folderName, fileName, fileStream, "cvs", 150000000);
                    saveFileProcessForCreate(CollectionConstants.AVAYA + "/" + s3Folder + "/" + fileName, fileName, fileTypeEnum, subType, createDate);
                }

            }

            logger.info("avaya文件{}处理结束", fileName);

        } catch (Exception e) {
            logger.error("sftp文件{}传输到s3异常：", downAvayaLockKey, e);
        } finally {
            distributedLock.unlock(downAvayaLockKey);
        }

    }

    public void transAvayaSftp2S3(String externalStr) {
        List<AvayaSftp2S3Conf> avayaSftp2S3ConfList = configs.getAvayaSftp2S3ConfList();

        File folder = new File(CollectionConstants.TMP_AVAYA_SFTP_FILE_2_s3_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();

        }

        for (AvayaSftp2S3Conf avayaSftp2S3Conf : avayaSftp2S3ConfList) {

            long min = avayaSftp2S3Conf.getMin();
            long max = avayaSftp2S3Conf.getMax();

            long currIdx = min;

            while (currIdx <= max) {

                String sftpFolder = avayaSftp2S3Conf.getSftpPath()+"/"+currIdx;
                logger.info("开始迁移avaya sftp文件：{}", sftpFolder);

                String downAvayaLockKey = CollectionConstants.AVAYA_SFTP + "_SFTP_2_S3_" + sftpFolder;

                try {
                    distributedLock.lock(downAvayaLockKey);
                    logger.info("avaya迁移sftp文件到s3处理开始", sftpFolder);
                    sftpService.tranSftp2S3(sftpFolder, s3Service, avayaBucketName);
                    logger.info("avaya迁移sftp文件到s3{}处理结束", sftpFolder);
                }finally {
                    distributedLock.unlock(downAvayaLockKey);
                }

                logger.info("结束迁移avaya sftp文件：{}", sftpFolder);

                currIdx ++;

                try {
                    folder.deleteOnExit();
                } catch (Exception e) {
                }
            }


        }

    }

}
