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
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.dto.req.asset.AssetBatchInfoQueryReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.asset.AssetBatchInfoResp;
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
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AssetBatchService - getBatchInfoList 单元测试
 *
 * 测试覆盖：
 * 1. 列表查询返回supportAppRepay字段
 * 2. supportAppRepay字段值正确（1, 0, null）
 * 3. 多条记录的supportAppRepay字段各不相同
 * 4. 分页查询功能
 * 5. 空列表查询
 */
@RunWith(MockitoJUnitRunner.class)
public class AssetBatchServiceListTest {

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

    private AssetBatchInfoQueryReq queryReq;

    @Before
    public void setUp() {
        queryReq = new AssetBatchInfoQueryReq();
        queryReq.setPageNum(1);
        queryReq.setPageSize(10);

        SysUserBO mockUser = new SysUserBO();
        mockUser.setDataAuthCompanyCode(new ArrayList<>());
        UserContext.set(mockUser);

        when(sysRoleDataAuthManger.isDataAuthSelf()).thenReturn(false);
        when(sysRoleDataAuthManger.isDataAuthDepartment()).thenReturn(false);

        // Mock SftpPushRecordDAO to prevent NPE
        when(sftpPushRecordDAO.selectBatchNoByBatchNoAndGenerateWay(any(), any())).thenReturn(new ArrayList<>());

        // Mock converter: map each AssetBatchInfo to a corresponding AssetBatchInfoResp
        when(assetBatchInfoConverter.toBatchInfoResp(any(AssetBatchInfo.class))).thenAnswer(invocation -> {
            AssetBatchInfo info = invocation.getArgument(0);
            AssetBatchInfoResp resp = new AssetBatchInfoResp();
            resp.setBatchNo(info.getBatchNo());
            resp.setTransferSubject(info.getTransferSubject());
            resp.setAssignedSubject(info.getAssignedSubject());
            resp.setBatchStatus(info.getBatchStatus());
            resp.setSupportAppRepay(info.getSupportAppRepay());
            return resp;
        });
    }

    @After
    public void tearDown() {
        UserContext.remove();
    }

    @Test
    public void testGetBatchInfoList_SupportAppRepay_True() {
        List<AssetBatchInfo> batchList = new ArrayList<>();

        AssetBatchInfo batch1 = new AssetBatchInfo();
        batch1.setId(1L);
        batch1.setBatchNo("BATCH001");
        batch1.setTransferSubject("债权主体A");
        batch1.setAssignedSubject("受让主体A");
        batch1.setBatchStatus("已出让");
        batch1.setSupportAppRepay(1);
        batch1.setPacketTime(new Date());
        batch1.setSoldTime(new Date());
        batch1.setCreatedAt(new Date());

        batchList.add(batch1);

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        assertEquals(1, result.getList().size());

        AssetBatchInfoResp resp = result.getList().get(0);
        assertEquals("BATCH001", resp.getBatchNo());
        assertEquals(Integer.valueOf(1), resp.getSupportAppRepay());

        verify(assetBatchInfoDAO, times(1)).selectByExample(any());
    }

    @Test
    public void testGetBatchInfoList_SupportAppRepay_False() {
        List<AssetBatchInfo> batchList = new ArrayList<>();

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setId(2L);
        batch.setBatchNo("BATCH002");
        batch.setTransferSubject("债权主体B");
        batch.setAssignedSubject("受让主体B");
        batch.setBatchStatus("已出让");
        batch.setSupportAppRepay(0);
        batch.setPacketTime(new Date());
        batch.setSoldTime(new Date());
        batch.setCreatedAt(new Date());

        batchList.add(batch);

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        AssetBatchInfoResp resp = result.getList().get(0);
        assertEquals(Integer.valueOf(0), resp.getSupportAppRepay());

        verify(assetBatchInfoDAO, times(1)).selectByExample(any());
    }

    @Test
    public void testGetBatchInfoList_SupportAppRepay_Null() {
        List<AssetBatchInfo> batchList = new ArrayList<>();

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setId(3L);
        batch.setBatchNo("BATCH003");
        batch.setTransferSubject("债权主体C");
        batch.setAssignedSubject("受让主体C");
        batch.setBatchStatus("待出让");
        batch.setSupportAppRepay(null);
        batch.setPacketTime(new Date());
        batch.setCreatedAt(new Date());

        batchList.add(batch);

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        AssetBatchInfoResp resp = result.getList().get(0);
        assertNull(resp.getSupportAppRepay());
    }

    @Test
    public void testGetBatchInfoList_MultipleRecords_DifferentSupportAppRepay() {
        List<AssetBatchInfo> batchList = new ArrayList<>();

        AssetBatchInfo batch1 = new AssetBatchInfo();
        batch1.setId(1L);
        batch1.setBatchNo("BATCH001");
        batch1.setBatchStatus("已出让");
        batch1.setSupportAppRepay(1);
        batch1.setCreatedAt(new Date());

        AssetBatchInfo batch2 = new AssetBatchInfo();
        batch2.setId(2L);
        batch2.setBatchNo("BATCH002");
        batch2.setBatchStatus("已出让");
        batch2.setSupportAppRepay(0);
        batch2.setCreatedAt(new Date());

        AssetBatchInfo batch3 = new AssetBatchInfo();
        batch3.setId(3L);
        batch3.setBatchNo("BATCH003");
        batch3.setBatchStatus("待出让");
        batch3.setSupportAppRepay(null);
        batch3.setCreatedAt(new Date());

        batchList.add(batch1);
        batchList.add(batch2);
        batchList.add(batch3);

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        assertEquals(3, result.getList().size());

        assertEquals(Integer.valueOf(1), result.getList().get(0).getSupportAppRepay());
        assertEquals("BATCH001", result.getList().get(0).getBatchNo());

        assertEquals(Integer.valueOf(0), result.getList().get(1).getSupportAppRepay());
        assertEquals("BATCH002", result.getList().get(1).getBatchNo());

        assertNull(result.getList().get(2).getSupportAppRepay());
        assertEquals("BATCH003", result.getList().get(2).getBatchNo());
    }

    @Test
    public void testGetBatchInfoList_EmptyList() {
        List<AssetBatchInfo> batchList = new ArrayList<>();

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        assertEquals(0, result.getList().size());
        assertEquals(0, result.getTotal().intValue());
    }

    @Test
    public void testGetBatchInfoList_Pagination_SecondPage() {
        queryReq.setPageNum(2);
        queryReq.setPageSize(10);

        List<AssetBatchInfo> batchList = new ArrayList<>();
        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setId(11L);
        batch.setBatchNo("BATCH011");
        batch.setBatchStatus("已出让");
        batch.setSupportAppRepay(1);
        batch.setCreatedAt(new Date());

        batchList.add(batch);

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(Integer.valueOf(1), result.getList().get(0).getSupportAppRepay());
        assertEquals("BATCH011", result.getList().get(0).getBatchNo());
    }

    @Test
    public void testGetBatchInfoList_SupportAppRepay_FieldMapping() {
        List<AssetBatchInfo> batchList = new ArrayList<>();

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setId(100L);
        batch.setBatchNo("BATCH100");
        batch.setTransferSubject("债权主体");
        batch.setAssignedSubject("受让主体");
        batch.setBatchStatus("已出让");
        batch.setSupportAppRepay(1);
        batch.setPacketTime(new Date());
        batch.setSoldTime(new Date());
        batch.setCreatedAt(new Date());
        batch.setUpdatedAt(new Date());
        batch.setUpdatedBy("admin");

        batchList.add(batch);

        when(assetBatchInfoDAO.selectByExample(any())).thenReturn(batchList);

        PageResp<AssetBatchInfoResp> result = assetBatchService.getBatchInfoList(queryReq);

        assertNotNull(result);
        AssetBatchInfoResp resp = result.getList().get(0);

        assertEquals(Integer.valueOf(1), resp.getSupportAppRepay());
        assertEquals("BATCH100", resp.getBatchNo());
        assertEquals("债权主体", resp.getTransferSubject());
        assertEquals("受让主体", resp.getAssignedSubject());
        assertEquals("已出让", resp.getBatchStatus());
    }
}
