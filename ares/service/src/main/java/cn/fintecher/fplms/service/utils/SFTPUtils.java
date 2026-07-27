package cn.fintecher.fplms.service.utils;

import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.job.caseinit.ResourceClearConstant;
import cn.fintecher.fplms.service.model.request.ModifyCallRecordRequest;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcCaseDaycallRepository;
import cn.fintecher.fplms.service.service.CallRecordService;
import cn.fintecher.fplms.service.service.DayJobLogService;
import com.jcraft.jsch.*;
import com.jcraft.jsch.ChannelSftp.LsEntry;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * sftp工具类
 * Created by liang on 2020/12/3.
 */
@Slf4j
@Component
public class SFTPUtils {
    private static final Logger logger = LoggerFactory.getLogger(SFTPUtils.class);

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;
    @Autowired
    private PersonalContactRepository personalContactRepository;
    @Autowired
    private PlcCaseDaycallRepository plcCaseDaycallRepository;
    @Autowired
    private CallRecordService callRecordService;
    @Autowired
    private DayJobLogService dayJobLogService;
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    private ChannelSftp sftp = null;
    private Session sshSession = null;

    @Value("${sftp.username}")
    private String username;

    @Value("${sftp.password}")
    private String password;

    @Value("${sftp.host}")
    private String host;

    @Value("${sftp.port}")
    private int port;


    public SFTPUtils() {
    }

    public SFTPUtils(String host, int port, String username, String password) {
        this.host = host;
        this.username = username;
        this.password = password;
        this.port = port;
    }

    public SFTPUtils(String host, String username, String password) {
        this.host = host;
        this.username = username;
        this.password = password;
    }

    /**
     * 通过SFTP连接服务器
     */
    public void connect() {
        try {
            JSch jsch = new JSch();
            jsch.getSession(username, host, port);
            sshSession = jsch.getSession(username, host, port);
            if (logger.isInfoEnabled()) {
                logger.info("Session created.");
            }
            sshSession.setPassword(password);
            Properties sshConfig = new Properties();
            sshConfig.put("StrictHostKeyChecking", "no");
            sshSession.setConfig(sshConfig);
            sshSession.connect();
            if (logger.isInfoEnabled()) {
                logger.info("Session connected.");
            }
            Channel channel = sshSession.openChannel("sftp");
            channel.connect();
            if (logger.isInfoEnabled()) {
                logger.info("Opening Channel.");
            }
            sftp = (ChannelSftp) channel;
            if (logger.isInfoEnabled()) {
                logger.info("Connected to {}.", host);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 关闭连接
     */
    public void disconnect() {
        if (this.sftp != null && this.sftp.isConnected()) {
            this.sftp.disconnect();
            if (logger.isInfoEnabled()) {
                logger.info("sftp is closed already");
            }
        }
        if (this.sshSession != null && this.sshSession.isConnected()) {
            this.sshSession.disconnect();
            if (logger.isInfoEnabled()) {
                logger.info("sshSession is closed already");
            }
        }
    }



    /**
     * 批量读取文件
     *
     * @param remotePath：远程下载目录(以路径符号结束,可以为相对路径eg:/assess/sftp/jiesuan_2/2014/)
     * @return
     */
    public void readFirstLoadFile(String remotePath) {
        try {
            sftp.cd(remotePath);
            Vector v = sftp.ls("*.csv");
            if (v.size() > 0) {
                logger.info("本次处理文件行数={}", v.size());
                Iterator it = v.iterator();
                while (it.hasNext()) {
                    LsEntry entry = (LsEntry) it.next();
                    String filename = entry.getFilename();
                    InputStream inputStream = sftp.get(remotePath + filename);
                    if (null != inputStream) {
                        // 记录日志
                        DayJobLog dayJobLog = new DayJobLog();
                        dayJobLogService.saveJobLog(dayJobLog);

                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, "GBK"));
                        String line;
                        Long[] arr = new Long[2];
                        long count = 0L;
                        long countAll = 0L;
                        while ((line = bufferedReader.readLine()) != null) {
                            countAll += 1;
                            logger.info("文件第{}，内容：{}", countAll, line);
                            try {
                                if (line.split(",").length == 8) {
                                    String[] split = line.split(",");
                                    /*
                                     * 1、新建电话流水
                                     * 2、添加催记
                                     * 3、联系人信息更新
                                     * 4、拨打次数（不做）
                                     * */
                                    boolean exists = plcCallRecordReposittory.exists(QPlcCallRecord.plcCallRecord.connId.eq(split[1]));
                                    if (!exists) {
                                        // 通过联系人id查询联系人
                                        Optional<PersonalContact> contactOptional = personalContactRepository.findById(split[3] == null ? 0 : Long.parseLong(split[3]));
                                        PersonalContact personalContact = contactOptional.orElseGet(PersonalContact::new);
                                        //新增电话流水
                                        PlcCallRecord plcCallRecord = addCsvCallRecord(split, personalContact);
                                        //添加催记
                                        addCsvCaseFollowupRecord(plcCallRecord, personalContact);
                                        //联系人信息更新
                                        callRecordService.saveLatelyContactTimeAndCaseInfo(plcCallRecord != null, contactOptional.isPresent(), plcCallRecord, personalContact, ZwDateUtil.getFormatDateTime(split[7]));
                                        // 统计次数
                                        // addCsvDayCallRecord(personalContact);
                                    }
                                } else {
                                    count += 1;
                                    logger.info("长度不对的内容，无法自动催记和记录流水 = {}", line);
                                }
                            } catch (Exception e) {
                                count += 1;
                                logger.error("自动催记和记录流水失败{}", line,e);
                            }
                        }
                        arr[0] = countAll - count;
                        arr[1] = count;
                        ResourceClearConstant.resourceMap.put(ResourceClearConstant.CASE_STOP_CALL_RECORD, arr);
                        if (ResourceClearConstant.resourceMap.get(ResourceClearConstant.CASE_STOP_CALL_RECORD) == null) {
                            ResourceClearConstant.resourceMap.put(ResourceClearConstant.CASE_STOP_CALL_RECORD, arr);
                        }
                    }
                    return;

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            this.disconnect();
        }
    }




















    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public ChannelSftp getSftp() {
        return sftp;
    }

    public void setSftp(ChannelSftp sftp) {
        this.sftp = sftp;
    }



    /**
     * 构建电话流水csv更新对象
     *
     * @param str
     * @return
     */
    public PlcCallRecord addCsvCallRecord(String[] str, PersonalContact personalContact) {
//        String s = ShortUUID.generateShortUuid();
        PlcCallRecord plcCallRecord = new PlcCallRecord();
        try {
            Date date = ZwDateUtil.getFormatDateTime(str[7]);
            plcCallRecord.setCallId(ShortUUID.generateCallId());
            //亿讯uuid
            plcCallRecord.setCallUuid(str[0]);
            //易迅唯一id
            plcCallRecord.setConnId(str[1]);
            //客户号
            plcCallRecord.setCaseNumber(str[2]);
            //联系人id
            plcCallRecord.setContId(personalContact.getId());
            //主叫号码
            plcCallRecord.setAni(str[4]);
            //被叫号码
            plcCallRecord.setDnis(str[5]);
            if (null != personalContact) {
                //被叫号码
                plcCallRecord.setDnis(personalContact.getContValue());
                plcCallRecord.setSocialRelations(personalContact.getSocialRelation());
                plcCallRecord.setPhoneType(personalContact.getContactRelation());
                plcCallRecord.setContName(personalContact.getContName());
            }
            /*流水记录类型 9预测外呼*/
            plcCallRecord.setCallType("9");
            plcCallRecord.setOperatorId(0L);
            plcCallRecord.setDeptId(0L);
            plcCallRecord.setDeptName(Constants.SYSTEM_STR);
            plcCallRecord.setCreatedAt(date);
            plcCallRecord.setUpdatedAt(date);
            if (null == str[6]) {
                plcCallRecord.setRingingResult("-2");
            } else if ("".equals(str[6])) {
                plcCallRecord.setRingingResult("-1");
            } else {
                plcCallRecord.setRingingResult(str[6]);
            }
            //拨打时间
            plcCallRecord.setCallTime(date);
            plcCallRecord.setTelService(CallServiceType.GENESYS.getCode());
            plcCallRecord.setTalkLength("0");
            plcCallRecordReposittory.save(plcCallRecord);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return plcCallRecord;
    }

    /**
     * 构建CaseFollowupRecord
     */
    private CaseFollowupRecord addCsvCaseFollowupRecord(PlcCallRecord plcCallRecord, PersonalContact personalContact) {
        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        Date cuDate = plcCallRecord.getCreatedAt();
        //电话流水id
        caseFollowupRecord.setCallId(plcCallRecord.getCallId());
        //创建时间
        caseFollowupRecord.setCreatedAt(cuDate);
        //修改时间
        caseFollowupRecord.setUpdatedAt(cuDate);
        caseFollowupRecord.setOperatorTime(cuDate);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecord.setCallType(3);
        // 设置phoneCode
        ModifyCallRecordRequest modifyCallRecordRequest = new ModifyCallRecordRequest();
        modifyCallRecordRequest.setCallResult(plcCallRecord.getRingingResult());
        modifyCallRecordRequest.setCallType("3");
        callRecordService.setPhoneCode(modifyCallRecordRequest, personalContact, caseFollowupRecord);
        if (personalContact == null) {
            // 联系电话
            caseFollowupRecord.setTargetPhone(plcCallRecord.getDnis());
        } else {
            // 社会关系
            caseFollowupRecord.setRelationShip(personalContact.getSocialRelation());
            // 联系人姓名
            caseFollowupRecord.setContName(personalContact.getContName());
            // 联系电话
            caseFollowupRecord.setTargetPhone(personalContact.getContValue());
        }
        // 客户号
        caseFollowupRecord.setCaseNumber(plcCallRecord.getCaseNumber());
        // 操作人id
        caseFollowupRecord.setOperatorId(0L);
        caseFollowupRecord.setOperatorRealName("system");
        caseFollowupRecordRepository.save(caseFollowupRecord);
        return caseFollowupRecord;
    }
}
