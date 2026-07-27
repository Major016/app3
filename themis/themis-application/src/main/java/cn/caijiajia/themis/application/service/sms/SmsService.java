package cn.caijiajia.themis.application.service.sms;

import cn.caijiajia.themis.application.converter.sms.SmsRecordConverter;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.sms.SmsRecordQueryReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.sms.SmsRecordResp;
import cn.caijiajia.themis.infrastructure.themis.dao.SmsRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecord;
import cn.caijiajia.themis.infrastructure.themis.pojo.SmsRecordExample;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 短信
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SmsService {
    @Resource
    private SmsRecordDAO smsRecordDAO;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private SmsRecordConverter smsRecordConverter;

    /**
     * 短信记录分页查询
     *
     * @param req req
     * @return PageResp<LawSmsRecordResp> page resp
     */
    public PageResp<SmsRecordResp> querySmsRecordPage(SmsRecordQueryReq req) {
        // 构造查询条件
        SmsRecordExample smsRecordExample = this.assembleSmsRecordExample(req);
        if (smsRecordExample == null) {
            return PageResp.empty();
        }
        // 分页查询
        try (Page<SmsRecord> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            // 查询
            List<SmsRecord> smsRecordList = smsRecordDAO.selectByExample(smsRecordExample);
            if (CollectionUtils.isEmpty(smsRecordList)) {
                return PageResp.empty();
            }
            // 组装
            List<SmsRecordResp> list = smsRecordList.stream()
                    .map(smsRecord -> {
                        // 转换
                        SmsRecordResp resp = smsRecordConverter.smsRecord2LawSmsRecordResp(smsRecord);
                        // 转换债权主体
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(smsRecord.getTransferSubject());
                        resp.setTransferSubject(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), list);
        }
    }

    /**
     * 构造查询条件
     *
     * @param req req
     * @return SmsRecordExample
     */
    private SmsRecordExample assembleSmsRecordExample(SmsRecordQueryReq req) {
        // 数据权限
        if (sysRoleDataAuthManger.isDataAuthSelf()) {
            return null;
        }
        SmsRecordExample smsRecordExample = new SmsRecordExample();
        SmsRecordExample.Criteria criteria = smsRecordExample.createCriteria();
        if (sysRoleDataAuthManger.isDataAuthDepartment()) {
            // 用户
            SysUserBO sysUserBO = UserContext.get();
            List<String> dataAuthCompanyCode = sysUserBO.getDataAuthCompanyCode();
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        // 查询条件
        if (StringUtils.isNotBlank(req.getBizNo())) {
            criteria.andBizNoEqualTo(req.getBizNo());
        }
        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo());
        }
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameLike(StringConvertUtil.escapeAllLike_(req.getCompanyShortName()));
        }
        if (StringUtils.isNotBlank(req.getTransferSubject())) {
            criteria.andTransferSubjectEqualTo(req.getTransferSubject().trim());
        }
        if (StringUtils.isNotBlank(req.getAssignedSubject())) {
            criteria.andAssignedSubjectLike(StringConvertUtil.escapeAllLike_(req.getAssignedSubject()));
        }
        if (StringUtils.isNotBlank(req.getOrderNo())) {
            criteria.andOrderNoEqualTo(req.getOrderNo());
        }
        if (StringUtils.isNotBlank(req.getSmsType())) {
            criteria.andSmsTypeEqualTo(req.getSmsType());
        }
        if (StringUtils.isNotBlank(req.getSmsStatus())) {
            criteria.andSmsStatusEqualTo(req.getSmsStatus());
        }
        if (Objects.nonNull(req.getStartTime())) {
            criteria.andSendAtGreaterThanOrEqualTo(req.getStartTime());
        }
        if (Objects.nonNull(req.getEndTime())) {
            criteria.andSendAtLessThanOrEqualTo(req.getEndTime());
        }
        // 排序
        smsRecordExample.setOrderByClause("id desc");
        return smsRecordExample;
    }

}
