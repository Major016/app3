package cn.caijiajia.collection.service.sftp;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.SftpCleanParamConf;
import cn.caijiajia.collection.domain.OutSourceHands;
import cn.caijiajia.collection.domain.SftpCleanBatch;
import cn.caijiajia.collection.mapper.OutSourceHandsMapper;
import cn.caijiajia.collection.mapper.SftpCleanBatchMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.SFTPUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.SftpATTRS;
import com.jcraft.jsch.SftpException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Vector;

/**
 * sftp逻辑处理类 版本2
 * @author fanisty
 */
@Service
@Slf4j
public class SftpV2Service {

    @Autowired
    private OutSourceHandsMapper outSourceHandsMapper;
    @Autowired
    private SftpCleanBatchMapper sftpCleanBatchMapper;
    @Autowired
    private S3Service s3Service;
    @Value("${aws.s3.bucketName.sftp}")
    private String bucketName;

    @Autowired
    private Configs configs;

    private static final String PLACEHOLDER_PREFIX = "#{";
    private static final String PLACEHOLDER_SUFFIX = "}";

    /**
     * 委外自动化-sftp文件清理（默认为10天前）
     */
    public void outsourceCleaner(int days) {

        List<OutSourceHands> sftpList = outSourceHandsMapper.selectSftpPath();
        if (CollectionUtils.isEmpty(sftpList)) {
            return;
        }

        List<SftpCleanBatch> batchList = Lists.newArrayList();
        Date deleteDate = LocalDate.now().minusDays(days).toDate();
        for (OutSourceHands sftp : sftpList) {

            SFTPUtil sftpUtil = new SFTPUtil(sftp.getSftpAccount(), sftp.getSftpPwd(), sftp.getSftpHost(), sftp.getSftpPort());
            SftpCleanBatch batch = SftpCleanBatch.builder()
                    .host(sftp.getSftpHost())
                    .username(sftp.getSftpAccount())
                    .port(sftp.getSftpPort())
                    .path(sftp.getSftpPath())
                    .days(days)
                    .build();
            try {
                sftpUtil.login();
                this.removeFiles(deleteDate, sftp.getSftpPath(), null, sftpUtil);
                batch.setStatus("SUCCESS");
            } catch (Exception e) {
                batch.setStatus("FAILURE");
                log.warn("[sftpCleanerJob]：发生异常", e);
            } finally {
                sftpUtil.logout();
            }
            batchList.add(batch);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            sftpCleanBatchMapper.saveAllByHints(batchList, new Hints());
        }
    }

    /**
     * 通用化sftp文件清理
     * 注意：目前只能取到sftp文件或文件夹的修改时间，所以删除是根据修改时间来计算的
     */
    public void commonCleaner() {

        List<SftpCleanParamConf> paramConfList = configs.getSftpCleanParamConfList();
        if (CollectionUtils.isEmpty(paramConfList)) {
            return;
        }

        List<SftpCleanBatch> batchList = Lists.newArrayList();
        for (SftpCleanParamConf conf : paramConfList) {
            try {
                // 前值有效性校验
                conf.validityCheck();
            } catch (CjjClientException e) {
                continue;
            }

            LocalDate now = LocalDate.now();
            // 如果有"#{"和"}"，则为日期占位字段(默认规则)，对于目录存在日期时间的情况，目前默认清理的时间间隔特指目录
            String path;
            String dateFormat = StringUtils.substringBetween(conf.getPath(), PLACEHOLDER_PREFIX, PLACEHOLDER_SUFFIX);
            if (StringUtils.isNotBlank(dateFormat)) {
                String dateStr = DateUtils.convert2Str(now.toDate(), dateFormat);
                path = StringUtils.replaceOnce(conf.getPath(), PLACEHOLDER_PREFIX + dateFormat + PLACEHOLDER_SUFFIX, dateStr);
            } else {
                path = conf.getPath();
            }

            Integer days = conf.getDays() != null ? conf.getDays() : 10;
            Date deleteDate = now.minusDays(days).toDate();

            SFTPUtil sftpUtil = new SFTPUtil(conf.getUsername(), conf.getPassword(), conf.getHost(), conf.getPort());
            SftpCleanBatch batch = SftpCleanBatch.builder()
                    .host(conf.getHost())
                    .username(conf.getUsername())
                    .port(conf.getPort())
                    .path(conf.getFileName() != null ? conf.getPath() + "/" + conf.getFileName() : conf.getPath())
                    .days(conf.getDays())
                    .build();
            try {
                sftpUtil.login();
                this.removeFiles(deleteDate, path, conf.getFileName(), sftpUtil);
                batch.setStatus("SUCCESS");
            } catch (Exception e) {
                batch.setStatus("FAILURE");
                log.warn("sftp通用化清理失败", e);
            } finally {
                sftpUtil.logout();
            }
            batchList.add(batch);
        }
        if (CollectionUtils.isNotEmpty(batchList)) {
            sftpCleanBatchMapper.saveAllByHints(batchList, new Hints());
        }
    }


    /**
     * 删除文件及文件夹
     * 如果文件夹中有文件则先删除文件再删除文件夹
     *
     * @param deleteDate 清理截止时间
     * @param sftpPath 路径
     * @param fileName 文件名
     * @param sftpUtil sftpUtil对象
     * @throws SftpException sftp异常
     */
    private void removeFiles(Date deleteDate, String sftpPath, String fileName, SFTPUtil sftpUtil) throws SftpException, IOException {
        @SuppressWarnings("unchecked") Vector<ChannelSftp.LsEntry> vector = (Vector<ChannelSftp.LsEntry>) sftpUtil.listFiles(sftpPath);
        if (CollectionUtils.isEmpty(vector)) {
            return;
        }

        boolean isSpecified = StringUtils.isNotBlank(fileName);

        for (ChannelSftp.LsEntry lsEntry : vector) {
            String lsFileName = lsEntry.getFilename();
            if (".".equals(lsFileName) || "..".equals(lsFileName)) {
                continue;
            }

            if (isSpecified && !fileName.equals(lsFileName)) {
                continue;
            }

            SftpATTRS attrs = lsEntry.getAttrs();
            // 判断不是否是文件夹
            if (!attrs.isDir()) {

                int mTime = attrs.getMTime();
                Date date = new Date((long) mTime * 1000);
                if (date.after(deleteDate)) {
                    continue;
                }

                // 待删除文件先在s3保存一份
                File file = null;
                try {
                    file = sftpUtil.downloadFileWithoutLogin(sftpPath, lsFileName);
                    String folderName = "sftp_cleaner" +  (sftpPath.startsWith("/") ?  "" : "/" )  + sftpPath;
                    Preconditions.checkState(s3Service.uploadFile(bucketName, folderName, file), "上传待删除文件到s3失败：" + sftpPath + "/" + lsFileName);
                } finally {
                    if (file != null) {
                        file.delete();
                    }
                }
                // 删除文件
                sftpUtil.delete(sftpPath, lsFileName);
            } else {
                this.removeFiles(deleteDate, sftpPath + "/" + lsFileName, fileName, sftpUtil);
            }
        }
    }
}
