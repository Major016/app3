package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcOutSourceFollowupSftpLog;
import cn.caijiajia.aresjob.ares.domain.PlcOutSourceFollowupSftpLogExample;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceFollowupSftpLogMapper;
import cn.caijiajia.aresjob.enums.FollowupSftpLogStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PlcOutSourceFollowupSftpLogService {


    @Autowired
    PlcOutSourceFollowupSftpLogMapper plcOutSourceFollowupSftpLogMapper;



    public void init(String date, String companyCode, String fileName, String remark){
        PlcOutSourceFollowupSftpLog followupSftpLog = new PlcOutSourceFollowupSftpLog();
        followupSftpLog.setFileDate(date);
        followupSftpLog.setCompanyCode(companyCode);
        followupSftpLog.setFileName(fileName);
        followupSftpLog.setRemark(remark);
        followupSftpLog.setStatus(FollowupSftpLogStatus.INIT.getCode());
        plcOutSourceFollowupSftpLogMapper.insertSelective(followupSftpLog);

    }

    public void update(String date, String companyCode, String fileName, String remark, String status){
        PlcOutSourceFollowupSftpLog followupSftpLog = new PlcOutSourceFollowupSftpLog();
        followupSftpLog.setStatus(status);
        followupSftpLog.setRemark(remark);
        PlcOutSourceFollowupSftpLogExample example = new PlcOutSourceFollowupSftpLogExample();
        example.createCriteria().
                andFileDateEqualTo(date).
                andCompanyCodeEqualTo(companyCode).
                andFileNameEqualTo(fileName);
        plcOutSourceFollowupSftpLogMapper.updateByExampleSelective(followupSftpLog, example);
    }


    public int isExists(String date, String companyCode, String fileName){
        PlcOutSourceFollowupSftpLogExample example = new PlcOutSourceFollowupSftpLogExample();
        example.createCriteria().
                andFileDateEqualTo(date).
                andCompanyCodeEqualTo(companyCode).
                andFileNameEqualTo(fileName);
        return plcOutSourceFollowupSftpLogMapper.selectByExample(example).size();
    }


}
