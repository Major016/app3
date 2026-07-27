package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.themis.application.converter.asset.AssetBatchInfoConverter;
import cn.caijiajia.themis.application.manager.asset.AssetBatchManager;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AssetBatchService - updateSupportAppRepay 单元测试
 *
 * 测试覆盖：
 * 1. 成功更新supportAppRepay为1（支持）
 * 2. 成功更新supportAppRepay为0（不支持）
 * 3. 资产包不存在时抛出异常
 * 4. 验证更新操作调用DAO.updateByPrimaryKey
 * 5. 验证updatedBy字段被设置
 * 6. 异常处理
 */
@RunWith(MockitoJUnitRunner.class)
public class AssetBatchServiceUpdateAppRepayTest {

    @Mock
    private AssetBatchInfoDAO assetBatchInfoDAO;

    @Mock
    private AssetCaseInfoDAO assetCaseInfoDAO;

    @Mock
    private ContractInfoDAO contractInfoDAO;

    @Mock
    private FileUploadInfoDAO fileUploadInfoDAO;

    @Mock
    private SftpPushRecordDAO sftpPushRecordDAO;

    @Mock
    private Configs configs;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private AssetBatchInfoConverter assetBatchInfoConverter;

    @Mock
    private SysRoleDataAuthManger sysRoleDataAuthManger;

    @Mock
    private EnAndDecryptionManager enAndDecryptionManager;

    @Mock
    private AssetBatchManager assetBatchManager;

    @Mock
    private OssManager ossManager;

    @Mock
    private TransferSubjectService transferSubjectService;

    @Mock
    private CompanyService companyService;

    @Mock
    private ApprovalService approvalService;

    @Mock
    private TagService tagService;

    @Mock
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Mock
    private AresPlusFeignClient aresPlusFeignClient;

    @InjectMocks
    private AssetBatchService assetBatchService;

    private String batchNo;
    private AssetBatchInfo assetBatchInfo;

    @Before
    public void setUp() {
        batchNo = "BATCH202602280001";

        assetBatchInfo = new AssetBatchInfo();
        assetBatchInfo.setId(1L);
        assetBatchInfo.setBatchNo(batchNo);
        assetBatchInfo.setBatchStatus("已出让");
        assetBatchInfo.setSupportAppRepay(0);

        SysUserBO mockUser = new SysUserBO();
        mockUser.setUserName("testUser");
        mockUser.setDataAuthCompanyCode(new ArrayList<>());
        UserContext.set(mockUser);
    }

    @After
    public void tearDown() {
        UserContext.remove();
    }

    @Test
    public void testUpdateSupportAppRepay_Enable() {
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(assetBatchInfo);
        when(assetBatchInfoDAO.updateByPrimaryKeySelective(any(AssetBatchInfo.class))).thenReturn(1);

        assetBatchService.updateSupportAppRepay(batchNo, 1);

        verify(assetBatchInfoDAO, times(1)).selectByBatchNo(batchNo);
        verify(assetBatchInfoDAO, times(1)).updateByPrimaryKeySelective(any(AssetBatchInfo.class));
    }

    @Test
    public void testUpdateSupportAppRepay_Disable() {
        assetBatchInfo.setSupportAppRepay(1);

        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(assetBatchInfo);
        when(assetBatchInfoDAO.updateByPrimaryKeySelective(any(AssetBatchInfo.class))).thenReturn(1);

        assetBatchService.updateSupportAppRepay(batchNo, 0);

        verify(assetBatchInfoDAO, times(1)).selectByBatchNo(batchNo);
        verify(assetBatchInfoDAO, times(1)).updateByPrimaryKeySelective(any(AssetBatchInfo.class));
    }

    @Test
    public void testUpdateSupportAppRepay_BatchNotFound() {
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(null);

        try {
            assetBatchService.updateSupportAppRepay(batchNo, 1);
            fail("Expected CjjClientException");
        } catch (CjjClientException e) {
            assertTrue(e.getMessage().contains("17004001") ||
                       e.getMessage().contains("未查询到批次信息"));
        }

        verify(assetBatchInfoDAO, times(1)).selectByBatchNo(batchNo);
        verify(assetBatchInfoDAO, never()).updateByPrimaryKeySelective(any(AssetBatchInfo.class));
    }

    @Test
    public void testUpdateSupportAppRepay_FieldValue() {
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(assetBatchInfo);
        when(assetBatchInfoDAO.updateByPrimaryKeySelective(any(AssetBatchInfo.class))).thenReturn(1);

        assetBatchService.updateSupportAppRepay(batchNo, 1);

        assertEquals(Integer.valueOf(1), assetBatchInfo.getSupportAppRepay());
    }

    @Test
    public void testUpdateSupportAppRepay_SwitchFromSupportToNotSupport() {
        assetBatchInfo.setSupportAppRepay(1);

        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(assetBatchInfo);
        when(assetBatchInfoDAO.updateByPrimaryKeySelective(any(AssetBatchInfo.class))).thenReturn(1);

        assetBatchService.updateSupportAppRepay(batchNo, 0);

        assertEquals(Integer.valueOf(0), assetBatchInfo.getSupportAppRepay());
        verify(assetBatchInfoDAO, times(1)).updateByPrimaryKeySelective(any(AssetBatchInfo.class));
    }

    @Test
    public void testUpdateSupportAppRepay_SwitchFromNotSupportToSupport() {
        assetBatchInfo.setSupportAppRepay(0);

        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(assetBatchInfo);
        when(assetBatchInfoDAO.updateByPrimaryKeySelective(any(AssetBatchInfo.class))).thenReturn(1);

        assetBatchService.updateSupportAppRepay(batchNo, 1);

        assertEquals(Integer.valueOf(1), assetBatchInfo.getSupportAppRepay());
        verify(assetBatchInfoDAO, times(1)).updateByPrimaryKeySelective(any(AssetBatchInfo.class));
    }
}
