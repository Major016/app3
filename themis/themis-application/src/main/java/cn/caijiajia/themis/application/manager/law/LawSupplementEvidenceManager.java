package cn.caijiajia.themis.application.manager.law;

import cn.caijiajia.themis.domain.enums.FileUploadLinkType;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.dao.FileUploadInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawSupplementEvidenceInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawSupplementEvidenceInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 补充证据材料
 *
 * @author shijianpeng
 */
@Service
public class LawSupplementEvidenceManager {
    @Resource
    private LawSupplementEvidenceInfoDAO lawSupplementEvidenceInfoDAO;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;

    /**
     * 保存补充证据材料
     *
     * @param lawSupplementEvidenceInfo 补充证据材料
     * @param fileUploadInfo            文件
     * @param sysUserBO                 操作人
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void saveSupplementEvidence(LawSupplementEvidenceInfo lawSupplementEvidenceInfo,
                                       FileUploadInfo fileUploadInfo,
                                       SysUserBO sysUserBO) {
        // 更新
        lawSupplementEvidenceInfoDAO.insertSelective(lawSupplementEvidenceInfo);
        // 更新文件关联
        fileUploadInfo.setLinkId(lawSupplementEvidenceInfo.getId());
        fileUploadInfo.setLinkType(FileUploadLinkType.SUPPLEMENT_LAWSUIT_INFO.getCode());
        fileUploadInfo.setUpdatedBy(sysUserBO.getRealName());
        fileUploadInfoDAO.updateByPrimaryKeySelective(fileUploadInfo);
    }

}
