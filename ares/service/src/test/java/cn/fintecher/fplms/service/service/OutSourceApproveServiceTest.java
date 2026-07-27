package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.repository.*;
import com.mysema.commons.lang.CloseableIterator;
import com.querydsl.core.Fetchable;
import com.querydsl.core.QueryResults;
import com.querydsl.core.support.FetchableQueryBase;
import com.querydsl.core.support.FetchableSubQueryBase;
import com.querydsl.core.support.QueryBase;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.JPAQueryBase;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.stubbing.OngoingStubbing;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static cn.fintecher.fplms.entity.domain.QCaseInfo.caseInfo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


@RunWith(PowerMockRunner.class)
public class OutSourceApproveServiceTest {
    @InjectMocks
    private OutSourceApproveService outSourceApproveService;

    @Mock
    private  JPAQueryFactory jpaQueryFactory;

    @Mock
    private OutSourceBatchRecordRepository batchRecordRepository;

    @Mock
    private OutsourceSyncService outsourceSyncService;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private OutSourceCustomerTempRepository customerTempRepository;

    @Mock
    private OutSourceBatchRecordTempRepository batchRecordTempRepository;

    @Test
    public void testOutSourceAllotApprove(){
        String applyNo="123";
        OutSourceBatchRecordTemp outSourceBatchRecordTemp = new OutSourceBatchRecordTemp();
        outSourceBatchRecordTemp.setTenantCode("shuhe");
        outSourceBatchRecordTemp.setBatchNo("123");
        outSourceBatchRecordTemp.setDeptId(1L);
        List<OutSourceBatchRecordTemp > recordTemps=new ArrayList<>();
        recordTemps.add(outSourceBatchRecordTemp);
        UserModel userModel = new UserModel();

        List<OutSourceCustomerTemp> customerTemps = new ArrayList<>();
        OutSourceCustomerTemp  outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setCaseNumber("123");
        customerTemps.add(outSourceCustomerTemp);

        QOutSourceCustomerTemp customerTemp = QOutSourceCustomerTemp.outSourceCustomerTemp;
        JPAQuery<OutSourceCustomerTemp> jpaQuery = PowerMockito.mock(JPAQuery.class);
        when(jpaQueryFactory.selectFrom(customerTemp)).thenReturn(jpaQuery);
        when(jpaQuery.where(customerTemp.batchNo.eq(outSourceBatchRecordTemp.getBatchNo()))).thenReturn(jpaQuery);

        QueryResults<OutSourceCustomerTemp> queryResults = new QueryResults<OutSourceCustomerTemp>(customerTemps,1L,1L,1L);
        when(jpaQuery.fetchResults()).thenReturn(queryResults);

       doNothing().when(outsourceSyncService).handleOutsourceDataAfterApprove(any(),any());
        Department department = new Department();
        department.setDeptName("123");

        when(departmentRepository.findById(outSourceBatchRecordTemp.getDeptId())).thenReturn(Optional.of(department));

        outSourceApproveService.outSourceAllotApprove(applyNo,recordTemps,userModel);
    }

    @Test
    public void testInitCaseInfoRecordForPass(){
        OutSourceCustomerTemp customerTemp = new OutSourceCustomerTemp();
        customerTemp.setCaseNumber("123");
        OutSourceBatchRecordTemp batchRecordTemp = new OutSourceBatchRecordTemp();
        UserModel userModel = new UserModel();
        List<OutSourceCustomerTemp> customerTemps = Arrays.asList(customerTemp);
        QCaseInfo qcaseInfo = QCaseInfo.caseInfo;

        CaseInfo caseInfo1 = new CaseInfo();
        Department department = new Department();
        when(caseInfoRepository.findOne(qcaseInfo.caseNumber.eq(customerTemp.getCaseNumber()))).thenReturn(Optional.of(caseInfo1));
        when(departmentRepository.findById(any())).thenReturn(Optional.of(department));

        outSourceApproveService.initCaseInfoRecordForPass(customerTemps, batchRecordTemp, userModel);

    }

    @Test
    public void outSourceAllotReject() {
        String applyNo = "123456";
        List<OutSourceBatchRecordTemp> recordTemps = new ArrayList<>();
        OutSourceBatchRecordTemp outSourceBatchRecordTemp = new OutSourceBatchRecordTemp();
        outSourceBatchRecordTemp.setBatchNo("123456");
        recordTemps.add(outSourceBatchRecordTemp);
        UserModel userModel = new UserModel();
        userModel.setUserName("123");

        List<String> caseNumbers = new ArrayList<>();

        List<OutSourceCustomerTemp> customerTemps = new ArrayList<>();
        OutSourceCustomerTemp  outSourceCustomerTemp = new OutSourceCustomerTemp();
        outSourceCustomerTemp.setCaseNumber("123");
        customerTemps.add(outSourceCustomerTemp);

        QOutSourceCustomerTemp customerTemp = QOutSourceCustomerTemp.outSourceCustomerTemp;
        JPAQuery<OutSourceCustomerTemp> jpaQuery = PowerMockito.mock(JPAQuery.class);
        when(jpaQueryFactory.selectFrom(customerTemp)).thenReturn(jpaQuery);
        when(jpaQuery.where(customerTemp.batchNo.eq(outSourceBatchRecordTemp.getBatchNo()))).thenReturn(jpaQuery);

        QueryResults<OutSourceCustomerTemp> queryResults = new QueryResults<OutSourceCustomerTemp>(customerTemps,1L,1L,1L);
        when(jpaQuery.fetchResults()).thenReturn(queryResults);


        outSourceApproveService.outSourceAllotReject(applyNo, recordTemps, userModel);

    }

}
