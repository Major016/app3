package cn.caijiajia.themis.application.service.file;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.file.SftpPushRecordConverter;
import cn.caijiajia.themis.application.manager.asset.AssetBatchAuthManager;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.DownLoadWay;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.file.SftpPushRecordFileReq;
import cn.caijiajia.themis.dto.req.file.SftpPushRecordListReq;
import cn.caijiajia.themis.dto.req.file.SftpPushRecordPasswordReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordFileResp;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordListResp;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordPasswordResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.SftpPushRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecord;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecordExample;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Sftp推送管理
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class SftpPushRecordService {
    @Resource
    private SftpPushRecordDAO sftpPushRecordDAO;
    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private AssetBatchAuthManager assetBatchAuthManager;
    @Resource
    private OssManager ossManager;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private SftpPushRecordConverter sftpPushRecordConverter;
    @Resource
    private Configs configs;

    /**
     * 批次材料列表
     *
     * @param req req
     * @return PageResp < SftpPushRecordListResp>
     */
    public PageResp<SftpPushRecordListResp> batchList(SftpPushRecordListReq req) {
        // 构建查询条件
        SftpPushRecordExample example = this.assembleSftpPushRecordExample(req);
        if (example == null) {
            return PageResp.empty();
        }
        // 分页查询
        return this.querySftpPushRecordPageByExample(example, req.getPageNum(), req.getPageSize());
    }

    /**
     * 批次材料密码获取
     *
     * @param req req
     * @return SftpPushRecordPasswordResp
     */
    public SftpPushRecordPasswordResp getBatchPassword(SftpPushRecordPasswordReq req) {
        Long id = req.getId();
        // 根据Id查询
        SftpPushRecord sftpPushRecord = sftpPushRecordDAO.selectSimpleById(id);
        if (sftpPushRecord == null) {
            // 查询为空
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 鉴权
        String companyCode = sftpPushRecord.getCompanyCode();
        Long operatorId = sftpPushRecord.getOperatorId();
        assetBatchAuthManager.checkBatchAuth(companyCode, operatorId);
        // 密码
        String filePassword = sftpPushRecord.getFilePassword();
        if (StringUtils.isBlank(filePassword)) {
            // 未查询到密码
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该记录下未查询到密码，请确认后重试！");
        }
        String batchNo = sftpPushRecord.getBatchNo();
        // 操作日志
        Map<String, String> param = new HashMap<>(2);
        param.put("batchNo", batchNo);
        param.put("id", String.valueOf(id));
        operationLogManger.addOperationLog(LogOperation.SFTP_PUSH_RECORD_VIEW_PASSWORD, param);
        // 返回数据
        SftpPushRecordPasswordResp resp = new SftpPushRecordPasswordResp();
        resp.setId(id);
        resp.setFilePassword(filePassword);
        return resp;
    }

    /**
     * 组装查询条件
     *
     * @param req req
     * @return SftpPushRecordExample
     */
    private SftpPushRecordExample assembleSftpPushRecordExample(SftpPushRecordListReq req) {
        SftpPushRecordExample example = new SftpPushRecordExample();
        SftpPushRecordExample.Criteria criteria = example.createCriteria();
        // 批次号
        String batchNo = req.getBatchNo();
        if (StringUtils.isNotBlank(batchNo)) {
            criteria.andBatchNoEqualTo(batchNo.trim());
        }
        // 债权主体
        String transferSubject = req.getTransferSubject();
        if (StringUtils.isNotBlank(transferSubject)) {
            criteria.andTransferSubjectEqualTo(transferSubject.trim());
        }
        // 更新时间开始
        Date updatedAtStart = req.getUpdatedAtStart();
        if (updatedAtStart != null) {
            criteria.andUpdatedAtGreaterThanOrEqualTo(updatedAtStart);
        }
        // 更新时间结束
        Date updatedAtEnd = req.getUpdatedAtEnd();
        if (updatedAtEnd != null) {
            criteria.andUpdatedAtLessThanOrEqualTo(updatedAtEnd);
        }
        // 数据权限
        // 用户信息
        SysUserBO sysUserBO = UserContext.get();
        if (sysRoleDataAuthManger.isDataAuthSelf()) {
            Long userId = sysUserBO.getUserId();
            criteria.andOperatorIdEqualTo(userId);
        }
        if (sysRoleDataAuthManger.isDataAuthDepartment()) {
            // 无任何公司
            List<String> dataAuthCompanyCode = sysUserBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                // 返回空
                return null;
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        return example;
    }

    /**
     * 查询列表
     *
     * @param example  条件
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return PageResp<SftpPushRecordListResp>
     */
    private PageResp<SftpPushRecordListResp> querySftpPushRecordPageByExample(SftpPushRecordExample example, int pageNum, int pageSize) {
        try (Page<SftpPushRecordListResp> page = PageHelper.startPage(pageNum, pageSize)) {
            // 默认排序
            example.setOrderByClause("id desc");
            // 查询
            List<SftpPushRecord> list = sftpPushRecordDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(list)) {
                // 未查询的数据
                return PageResp.empty();
            }
            // 组装数据
            List<SftpPushRecordListResp> respList = list.stream().map(sftpPushRecord -> {
                // 数据转换
                SftpPushRecordListResp resp = sftpPushRecordConverter.toSftpPushRecordListResp(sftpPushRecord);
                // 债转主体
                String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(resp.getTransferSubject());
                resp.setTransferSubjectDesc(transferSubjectDesc);
                return resp;
            }).collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), respList);
        }
    }

    /**
     * 批次材料文件获取
     *
     * @param req req
     * @return SftpPushRecordFileResp
     */
    public SftpPushRecordFileResp getBatchFile(SftpPushRecordFileReq req) {
        // 查询
        Long id = req.getId();
        SftpPushRecord sftpPushRecord = sftpPushRecordDAO.selectByPrimaryKey(id);
        if (sftpPushRecord == null) {
            // 查询为空
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 是否支持生成下载链接
        if (!DownLoadWay.isSupportGenerateUrl(sftpPushRecord.getDownloadWay())) {
            // 不支持
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 过期时间
        Date now = new Date();
        Date overdueTime = sftpPushRecord.getOverdueTime();
        boolean isOverdue = overdueTime.before(now);
        if (isOverdue) {
            // 查询为空
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "下载地址已过期，请重新操作！");
        }
        // 鉴权
        String companyCode = sftpPushRecord.getCompanyCode();
        Long operatorId = sftpPushRecord.getOperatorId();
        assetBatchAuthManager.checkBatchAuth(companyCode, operatorId);
        // 获取Oss地址
        String filePath = sftpPushRecord.getFilePath();
        // 生成下载临时Url
        OssConfig ossConfig = configs.getOssConfig();
        String bucketName = ossConfig.getHuanbeiBucketName();
        // 有效期
        Date expiration = OldDateUtil.getTimeAtEndOfDay(new Date());
        String downloadUrl = ossManager.generateUrl(Constants.HUAN_BEI, bucketName, filePath, expiration);
        // 组装返回
        SftpPushRecordFileResp resp = new SftpPushRecordFileResp();
        resp.setFileUrl(downloadUrl);
        return resp;
    }

}
