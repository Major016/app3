package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.themis.application.service.asset.impl.AssigneeQueryServiceImpl;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.asset.AssigneeInfoResp;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.AssetCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyAssignedSubjectInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyExtraInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyAssignedSubjectInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.CompanyExtraInfo;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * AssigneeQueryServiceImpl 单元测试
 *
 * 测试覆盖：
 * 1. 订单号为空的参数校验 (返回code 10001)
 * 2. 订单不存在的场景 (返回code 10004)
 * 3. 订单未关联资产包的场景 (返回code 10004)
 * 4. 资产包不存在的场景 (返回code 10004)
 * 5. 案件状态不是已出让的场景 (返回code 10004)
 * 6. 成功返回受让方信息（包含supportAppRepay）(返回code 0)
 * 7. 电话功能
 * 8. supportAppRepay 字段转换（1->true, 0->false, null->null）
 */
@RunWith(MockitoJUnitRunner.class)
public class AssigneeQueryServiceImplTest {

    @Mock
    private AssetCaseInfoDAO assetCaseInfoDAO;

    @Mock
    private AssetBatchInfoDAO assetBatchInfoDAO;

    @Mock
    private CompanyAssignedSubjectInfoDAO companyAssignedSubjectInfoDAO;

    @Mock
    private CompanyExtraInfoDAO companyExtraInfoDAO;

    @InjectMocks
    private AssigneeQueryServiceImpl assigneeQueryService;

    @Before
    public void setUp() {
    }

    @Test
    public void testQueryAssigneeInfo_BlankOrderNo() {
        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo("");

        assertNotNull(result);
        assertEquals(10001, result.getCode());
        assertEquals("订单号不能为空", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    public void testQueryAssigneeInfo_NullOrderNo() {
        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(null);

        assertNotNull(result);
        assertEquals(10001, result.getCode());
        assertEquals("订单号不能为空", result.getMessage());
        assertNull(result.getData());
    }

    @Test
    public void testQueryAssigneeInfo_CaseNotFound() {
        String orderNo = "ORD202602280001";

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(null);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(10004, result.getCode());
        assertEquals("订单不存在", result.getMessage());
        assertNull(result.getData());
        verify(assetCaseInfoDAO, times(1)).selectByOrderNo(orderNo);
        verify(assetBatchInfoDAO, never()).selectByBatchNo(anyString());
    }

    @Test
    public void testQueryAssigneeInfo_NoBatchNo() {
        String orderNo = "ORD202602280001";
        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus("INIT");
        caseInfo.setBatchNo(null);

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(10004, result.getCode());
        assertEquals("订单未关联资产包", result.getMessage());
        assertNotNull(result.getData());
        assertEquals(orderNo, result.getData().getOrderNo());
        assertEquals("INIT", result.getData().getCaseStatus());
        assertNull(result.getData().getAssetPackageBatchNo());
        assertNull(result.getData().getAssigneeCode());
        verify(assetBatchInfoDAO, never()).selectByBatchNo(anyString());
    }

    @Test
    public void testQueryAssigneeInfo_BatchNotFound() {
        String orderNo = "ORD202602280001";
        String batchNo = "BATCH001";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        caseInfo.setBatchNo(batchNo);

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(null);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(10004, result.getCode());
        assertEquals("资产包不存在", result.getMessage());
        assertNotNull(result.getData());
        assertEquals(orderNo, result.getData().getOrderNo());
        assertEquals(AssetCaseStatus.SOLD.getCode(), result.getData().getCaseStatus());
        assertNull(result.getData().getAssetPackageBatchNo());
        verify(assetBatchInfoDAO, times(1)).selectByBatchNo(batchNo);
    }

    @Test
    public void testQueryAssigneeInfo_CaseStatusNotSold() {
        String orderNo = "ORD202602280001";
        String batchNo = "BATCH001";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.WAIT_PACKET.getCode());
        caseInfo.setBatchNo(batchNo);

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setBatchNo(batchNo);
        batch.setCompanyCode("COMP001");
        batch.setAssignedSubject("XX公司");

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(batch);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(10004, result.getCode());
        assertEquals("案件状态不是已出让", result.getMessage());
        assertNotNull(result.getData());
        assertEquals(orderNo, result.getData().getOrderNo());
        assertEquals(AssetCaseStatus.WAIT_PACKET.getCode(), result.getData().getCaseStatus());
        assertNull(result.getData().getAssetPackageBatchNo());
    }

    @Test
    public void testQueryAssigneeInfo_FullInfo_SupportAppRepay_True() {
        String orderNo = "ORD202602280001";
        String batchNo = "BATCH001";
        String companyCode = "COMP001";
        String fullName = "XX资产管理公司";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        caseInfo.setBatchNo(batchNo);

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setBatchNo(batchNo);
        batch.setCompanyCode(companyCode);
        batch.setAssignedSubject(fullName);
        batch.setSoldTime(new Date());
        batch.setSupportAppRepay(1);

        CompanyAssignedSubjectInfo companyInfo = new CompanyAssignedSubjectInfo();
        companyInfo.setCompanyCode(companyCode);
        companyInfo.setFullName(fullName);

        CompanyExtraInfo extraInfo = new CompanyExtraInfo();
        extraInfo.setCompanyCode(companyCode);
        extraInfo.setOfficialTel("400-1234-5678");

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(batch);
        when(companyAssignedSubjectInfoDAO.selectByCompanyCodeAndFullName(companyCode)).thenReturn(companyInfo);
        when(companyExtraInfoDAO.selectByCompanyCode(companyCode)).thenReturn(extraInfo);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getData());
        assertEquals(orderNo, result.getData().getOrderNo());
        assertEquals(AssetCaseStatus.SOLD.getCode(), result.getData().getCaseStatus());
        assertEquals(batchNo, result.getData().getAssetPackageBatchNo());
        assertEquals(companyCode, result.getData().getAssigneeCode());
        assertEquals(fullName, result.getData().getAssigneeName());
        assertEquals("400-1234-5678", result.getData().getAssigneePhone());
        assertTrue(result.getData().getSupportAppRepay());

        verify(assetCaseInfoDAO, times(1)).selectByOrderNo(orderNo);
        verify(assetBatchInfoDAO, times(1)).selectByBatchNo(batchNo);
        verify(companyAssignedSubjectInfoDAO, times(1)).selectByCompanyCodeAndFullName(companyCode);
        verify(companyExtraInfoDAO, times(1)).selectByCompanyCode(companyCode);
    }

    @Test
    public void testQueryAssigneeInfo_FullInfo_SupportAppRepay_False() {
        String orderNo = "ORD202602280002";
        String batchNo = "BATCH002";
        String companyCode = "COMP002";
        String fullName = "YY资产管理有限公司";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        caseInfo.setBatchNo(batchNo);

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setBatchNo(batchNo);
        batch.setCompanyCode(companyCode);
        batch.setAssignedSubject(fullName);
        batch.setSoldTime(new Date());
        batch.setSupportAppRepay(0);

        CompanyAssignedSubjectInfo companyInfo = new CompanyAssignedSubjectInfo();
        companyInfo.setCompanyCode(companyCode);
        companyInfo.setFullName(fullName);

        CompanyExtraInfo extraInfo = new CompanyExtraInfo();
        extraInfo.setCompanyCode(companyCode);
        extraInfo.setOfficialTel("010-1111-2222");

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(batch);
        when(companyAssignedSubjectInfoDAO.selectByCompanyCodeAndFullName(companyCode)).thenReturn(companyInfo);
        when(companyExtraInfoDAO.selectByCompanyCode(companyCode)).thenReturn(extraInfo);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getData());
        assertEquals(orderNo, result.getData().getOrderNo());
        assertEquals(AssetCaseStatus.SOLD.getCode(), result.getData().getCaseStatus());
        assertFalse(result.getData().getSupportAppRepay());

        verify(companyExtraInfoDAO, times(1)).selectByCompanyCode(companyCode);
    }

    @Test
    public void testQueryAssigneeInfo_SupportAppRepay_Null() {
        String orderNo = "ORD202602280003";
        String batchNo = "BATCH003";
        String companyCode = "COMP003";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        caseInfo.setBatchNo(batchNo);

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setBatchNo(batchNo);
        batch.setCompanyCode(companyCode);
        batch.setAssignedSubject("ZZ公司");
        batch.setSoldTime(new Date());
        batch.setSupportAppRepay(null);

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(batch);
        when(companyAssignedSubjectInfoDAO.selectByCompanyCodeAndFullName(companyCode)).thenReturn(null);
        when(companyExtraInfoDAO.selectByCompanyCode(companyCode)).thenReturn(null);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        assertEquals("success", result.getMessage());
        assertNotNull(result.getData());
        assertNull(result.getData().getSupportAppRepay());
    }

    @Test
    public void testPhoneReturned() {
        String orderNo = "ORD202602280004";
        String batchNo = "BATCH004";
        String companyCode = "COMP004";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        caseInfo.setBatchNo(batchNo);

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setBatchNo(batchNo);
        batch.setCompanyCode(companyCode);
        batch.setAssignedSubject("测试公司");
        batch.setSoldTime(new Date());
        batch.setSupportAppRepay(1);

        CompanyExtraInfo extraInfo = new CompanyExtraInfo();
        extraInfo.setCompanyCode(companyCode);
        extraInfo.setOfficialTel("18800008888");

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(batch);
        when(companyAssignedSubjectInfoDAO.selectByCompanyCodeAndFullName(companyCode)).thenReturn(null);
        when(companyExtraInfoDAO.selectByCompanyCode(companyCode)).thenReturn(extraInfo);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        assertNotNull(result.getData());
        assertEquals("18800008888", result.getData().getAssigneePhone());
    }

    @Test
    public void testPhoneEmpty() {
        String orderNo = "ORD202602280005";
        String batchNo = "BATCH005";
        String companyCode = "COMP005";

        AssetCaseInfo caseInfo = new AssetCaseInfo();
        caseInfo.setOrderNo(orderNo);
        caseInfo.setCaseStatus(AssetCaseStatus.SOLD.getCode());
        caseInfo.setBatchNo(batchNo);

        AssetBatchInfo batch = new AssetBatchInfo();
        batch.setBatchNo(batchNo);
        batch.setCompanyCode(companyCode);
        batch.setAssignedSubject("测试公司");
        batch.setSoldTime(new Date());
        batch.setSupportAppRepay(1);

        when(assetCaseInfoDAO.selectByOrderNo(orderNo)).thenReturn(caseInfo);
        when(assetBatchInfoDAO.selectByBatchNo(batchNo)).thenReturn(batch);
        when(companyAssignedSubjectInfoDAO.selectByCompanyCodeAndFullName(companyCode)).thenReturn(null);
        when(companyExtraInfoDAO.selectByCompanyCode(companyCode)).thenReturn(null);

        CommonResp<AssigneeInfoResp> result = assigneeQueryService.queryAssigneeInfo(orderNo);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        assertNotNull(result.getData());
        assertEquals("", result.getData().getAssigneePhone());
    }
}
