package cn.caijiajia.themis.application.manager.system;

import cn.caijiajia.themis.application.service.system.context.IpContext;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.dao.OperationLogDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.OperationLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * OperationLogManger
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class OperationLogManger {
    @Resource
    private OperationLogDAO operationLogDAO;

    /**
     * 添加操作日志
     *
     * @param logOperation logOperation
     * @param createdBy    createdBy
     */
    public void addOperationLog(LogOperation logOperation, String createdBy) {
        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setOperation(logOperation.getDesc());
            operationLog.setIp(IpContext.get());
            operationLog.setCreatedBy(createdBy);
            operationLogDAO.insertSelective(operationLog);
        } catch (Exception e) {
            log.error("添加操作日志异常,logOperation:{},createdBy:{}", logOperation, createdBy, e);
        }
    }

    /**
     * 添加操作日志
     *
     * @param logOperation logOperation
     */
    public void addOperationLog(LogOperation logOperation) {
        try {
            SysUserBO sysUserBO = UserContext.get();
            OperationLog operationLog = new OperationLog();
            operationLog.setOperation(logOperation.getDesc());
            operationLog.setIp(IpContext.get());
            operationLog.setCreatedBy(sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName());
            operationLogDAO.insertSelective(operationLog);
        } catch (Exception e) {
            log.error("添加操作日志异常,logOperation:{}", logOperation, e);
        }
    }

    /**
     * 添加操作日志
     *
     * @param logOperation logOperation
     * @param param        param
     */
    public void addOperationLog(LogOperation logOperation, Map<String, String> param) {
        try {
            // 处理占位符
            String desc = logOperation.getDesc();
            for (Map.Entry<String, String> entry : param.entrySet()) {
                desc = desc.replaceAll(entry.getKey(), entry.getValue());
            }
            SysUserBO sysUserBO = UserContext.get();
            OperationLog operationLog = new OperationLog();
            operationLog.setOperation(desc);
            operationLog.setIp(IpContext.get());
            operationLog.setCreatedBy(sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName());
            operationLogDAO.insertSelective(operationLog);
        } catch (Exception e) {
            log.error("添加操作日志异常,logOperation:{},param:{}", logOperation, param, e);
        }
    }

}
