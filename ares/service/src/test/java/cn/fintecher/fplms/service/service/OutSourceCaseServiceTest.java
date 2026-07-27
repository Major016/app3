package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.OutSourceCasePoolResponse;


import cn.fintecher.fplms.service.repository.*;
import com.github.pagehelper.PageInfo;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import org.junit.*;
import static org.junit.Assert.*;
import cn.fintecher.fplms.service.model.response.CasePoolAmountResponse;
import cn.fintecher.fplms.service.model.response.OutSourceBatchRecordResponse;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import cn.fintecher.fplms.service.model.response.PageDataResponse;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;

@RunWith(MockitoJUnitRunner.class)
public class OutSourceCaseServiceTest {
	@InjectMocks
	private OutSourceCaseService outSourceCaseService;

	@Mock
	private DepartmentService departmentService;

	@Mock
	private OutSourceTurnRecordService outSourceTurnRecordService;

	@Mock
	private MsgNoticeService msgNoticeService;

	@Mock
	private CaseInfoRecordService caseInfoRecordService;

	@Mock
	private UserRoleDataAuthService userRoleDataAuthService;

	@Mock
	private CaseInfoRepository caseInfoRepository;

	@Mock
	private ModelMapper modelMapper;

	@Mock
	private OutSourceBatchRecordRepository batchRecordRepository;
	@Mock
	private RedisTemplate redisTemplate;

	@Mock
	private Configs configs;

	@Mock
	private OutSourceCustomerRepository customerRepository;

	@Mock
	private ConstantConfigRepository constantConfigRepository;

	@Mock
	private CaseInfoRecordRepository caseInfoRecordRepository;

	@Mock
	private HorizontalUltraViresAuth horizontalUltraViresAuth;

	@Mock
	private AresPlusFeignClient aresPlusFeignClient;

	@Mock
	private CaseTurnRecordService caseTurnRecordService;
	@Mock
	private CaseTurnRecordRepository caseTurnRecordRepository;
	@Test
	public void tobeDistributedForOutSourceCasePool() {
		OutSourceBaseSearchRequest outSourceBaseSearchRequest = new OutSourceBaseSearchRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setSelectTenantCode("shuhe");
		Pageable pageable = PageRequest.of(1,2);

		List<CaseInfo> caseInfoList = new ArrayList<>();
		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setCaseNumber("123");
		caseInfoList.add(caseInfo);
		Page<CaseInfo> caseInfoPage = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());

		when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(caseInfoPage);

		Type type = new TypeToken<List<OutSourceCasePoolResponse>>() {
		}.getType();

		List<OutSourceCasePoolResponse> casePoolResponses = new ArrayList<>();

		when(modelMapper.map(caseInfoPage.getContent(), type)).thenReturn(casePoolResponses);


		outSourceCaseService.tobeDistributedForOutSourceCasePool(outSourceBaseSearchRequest, userModel, pageable);

	}

	@Test
	public void viewOutSourceBatchRecord() {
		OutSourceBatchRequest sourceBatchRequest = new OutSourceBatchRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setSelectTenantCode("shuhe");
		Pageable pageable = PageRequest.of(1,2);

		OutSourceBatchRecord outSourceBatchRecord = new OutSourceBatchRecord();
		List<OutSourceBatchRecord> outSourceBatchRecordList = new ArrayList<>();
		outSourceBatchRecordList.add(outSourceBatchRecord);

		Page<OutSourceBatchRecord> search = new PageImpl<OutSourceBatchRecord>(outSourceBatchRecordList, pageable, outSourceBatchRecordList.size());
		when(batchRecordRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(search);

		when(configs.getAresOutsourceHandLevel()).thenReturn("123");
		Type type = new TypeToken<List<OutSourceBatchRecordResponse>>() {
		}.getType();

		List<OutSourceBatchRecordResponse> sourceBatchRecordResponses = new ArrayList<>();
		OutSourceBatchRecordResponse outSourceBatchRecordResponse = new OutSourceBatchRecordResponse();
		sourceBatchRecordResponses.add(outSourceBatchRecordResponse);


		when(modelMapper.map(search.getContent(), type)).thenReturn(sourceBatchRecordResponses);


		ValueOperations valueOperations = new ValueOperations() {
			@Override
			public void set(Object o, Object o2) {

			}

			@Override
			public void set(Object o, Object o2, long l, TimeUnit timeUnit) {

			}

			@Override
			public Boolean setIfAbsent(Object o, Object o2) {
				return null;
			}

			@Override
			public Boolean setIfAbsent(Object o, Object o2, long l, TimeUnit timeUnit) {
				return null;
			}

			@Override
			public Boolean setIfPresent(Object o, Object o2) {
				return null;
			}

			@Override
			public Boolean setIfPresent(Object o, Object o2, long l, TimeUnit timeUnit) {
				return null;
			}

			@Override
			public void multiSet(Map map) {

			}

			@Override
			public Boolean multiSetIfAbsent(Map map) {
				return null;
			}

			@Override
			public Object get(Object o) {
				Map<String, String> map = new HashMap<>();
				map.put("1","2");
				return map;
			}

			@Override
			public Object getAndSet(Object o, Object o2) {
				return null;
			}

			@Override
			public List multiGet(Collection collection) {
				return null;
			}

			@Override
			public Long increment(Object o) {
				return null;
			}

			@Override
			public Long increment(Object o, long l) {
				return null;
			}

			@Override
			public Double increment(Object o, double v) {
				return null;
			}

			@Override
			public Long decrement(Object o) {
				return null;
			}

			@Override
			public Long decrement(Object o, long l) {
				return null;
			}

			@Override
			public Integer append(Object o, String s) {
				return null;
			}

			@Override
			public String get(Object o, long l, long l1) {
				return "1";
			}

			@Override
			public void set(Object o, Object o2, long l) {

			}

			@Override
			public Long size(Object o) {
				return null;
			}

			@Override
			public Boolean setBit(Object o, long l, boolean b) {
				return null;
			}

			@Override
			public Boolean getBit(Object o, long l) {
				return null;
			}

			@Override
			public List<Long> bitField(Object o, BitFieldSubCommands bitFieldSubCommands) {
				return null;
			}

			@Override
			public RedisOperations getOperations() {
				return null;
			}
		};
		when(redisTemplate.opsForValue()).thenReturn(valueOperations);


		outSourceCaseService.viewOutSourceBatchRecord(sourceBatchRequest, userModel, pageable);

	}

	@Test
	public void viewOutSourceCustomer() {
		OutSourceCustomerRequest customerRequest = new OutSourceCustomerRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setSelectTenantCode("shuhe");
		Pageable pageable = PageRequest.of(1,2);


		OutSourceCustomer outSourceCustomer = new OutSourceCustomer();
		outSourceCustomer.setHandLevel("1");
		List<OutSourceCustomer> outSourceCustomerList = new ArrayList<>();
		outSourceCustomerList.add(outSourceCustomer);

		Page<OutSourceCustomer> search = new PageImpl<OutSourceCustomer>(outSourceCustomerList, pageable, outSourceCustomerList.size());
		when(customerRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(search);


		when(constantConfigRepository.findParamNameByCode(outSourceCustomer.getHandLevel())).thenReturn("123");

		outSourceCaseService.viewOutSourceCustomer(customerRequest, userModel, pageable);

	}

	@Test
	public void cancelAllot() {
		List<String> caseNumbers = new ArrayList<>();
		caseNumbers.add("123");

		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setSelectTenantCode("shuhe");

		CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setCaseNumber("123");
		caseInfoRecord.setCaseInfo(caseInfo);
		caseInfoRecord.setCurrentCollectorId(1L);

		when(caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq("123"))).thenReturn(Optional.of(caseInfoRecord));

//		doNothing().when(msgNoticeService).sendMessageForCaseTurn(caseInfoRecord,true);
//
//		doNothing().when(caseInfoRepository).updatedCaseInfoForCancelAllot(AllocatedStatus.TO_BE_DISTRIBUTED.toString(),caseNumbers);
//
//		doNothing().when(caseInfoRecordRepository).clearCollectorInfo(anyList());
//		doNothing().when(outSourceTurnRecordService).saveOutCaseTurnRecord(anyList());

		doNothing().when(horizontalUltraViresAuth).updateCaseListAuth(caseNumbers);
		doNothing().when(caseTurnRecordService).setCaseTurnInTime(any());

		HandRecoveryRequest handRecoveryRequest = new HandRecoveryRequest();
		handRecoveryRequest.setCaseNumber(caseNumbers);
		handRecoveryRequest.setType("2");
		outSourceCaseService.cancelAllot(handRecoveryRequest, userModel);
	}

	@Test
	public void personalCasePool() {
		Pageable pageable = PageRequest.of(1,2);


		OutSourceCasePoolRequest request = new OutSourceCasePoolRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setToken("123");
		userModel.setSelectTenantCode("shuhe");

		BaseOutSourceCasePoolRequest req = new BaseOutSourceCasePoolRequest();
		Type type = new TypeToken<BaseOutSourceCasePoolRequest>() {
		}.getType();
		when(modelMapper.map(request,type)).thenReturn(req);
		OutsourceCaseInfoResponse outsourceCaseInfoResponse = new OutsourceCaseInfoResponse();

		List<OutsourceCaseInfoResponse> outsourceCaseInfoResponseList = new ArrayList<>();
		outsourceCaseInfoResponseList.add(outsourceCaseInfoResponse);


		PageInfo<OutsourceCaseInfoResponse> response = new PageInfo<OutsourceCaseInfoResponse>(outsourceCaseInfoResponseList);

		when(aresPlusFeignClient.queryPersonalCaseInfo(req, userModel.getToken())).thenReturn(response);


		outSourceCaseService.personalCasePool(pageable, request, userModel);

	}

	@Test
	public void teamCasePool() {
		Pageable pageable = PageRequest.of(1,2);


		OutSourceCasePoolRequest request = new OutSourceCasePoolRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setToken("123");
		userModel.setSelectTenantCode("shuhe");

		BaseOutSourceCasePoolRequest req = new BaseOutSourceCasePoolRequest();
		Type type = new TypeToken<BaseOutSourceCasePoolRequest>() {
		}.getType();
		when(modelMapper.map(request,type)).thenReturn(req);
		OutsourceCaseInfoResponse outsourceCaseInfoResponse = new OutsourceCaseInfoResponse();

		List<OutsourceCaseInfoResponse> outsourceCaseInfoResponseList = new ArrayList<>();
		outsourceCaseInfoResponseList.add(outsourceCaseInfoResponse);


		PageInfo<OutsourceCaseInfoResponse> response = new PageInfo<OutsourceCaseInfoResponse>(outsourceCaseInfoResponseList);

		when(aresPlusFeignClient.queryTeamCaseInfo(req, userModel.getToken())).thenReturn(response);





		outSourceCaseService.teamCasePool(pageable, request, userModel);

	}

	@Test
	public void allCasePool() {
		Pageable pageable = PageRequest.of(1,2);


		OutSourceAllCasePoolRequest request = new OutSourceAllCasePoolRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setToken("123");
		userModel.setSelectTenantCode("shuhe");

		BaseOutSourceCasePoolRequest req = new BaseOutSourceCasePoolRequest();
		Type type = new TypeToken<BaseOutSourceCasePoolRequest>() {
		}.getType();
		when(modelMapper.map(request,type)).thenReturn(req);
		OutsourceCaseInfoResponse outsourceCaseInfoResponse = new OutsourceCaseInfoResponse();

		List<OutsourceCaseInfoResponse> outsourceCaseInfoResponseList = new ArrayList<>();
		outsourceCaseInfoResponseList.add(outsourceCaseInfoResponse);


		PageInfo<OutsourceCaseInfoResponse> response = new PageInfo<OutsourceCaseInfoResponse>(outsourceCaseInfoResponseList);

		when(aresPlusFeignClient.queryAllCaseInfo(req, userModel.getToken())).thenReturn(response);




		outSourceCaseService.allCasePool(pageable, request, userModel);

	}

	@Test
	public void queryNextCase() {
		Pageable pageable = PageRequest.of(1,2);


		OutSourceCasePoolRequest request = new OutSourceCasePoolRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);
		userModel.setToken("123");
		userModel.setSelectTenantCode("shuhe");

		BaseOutSourceCasePoolRequest req = new BaseOutSourceCasePoolRequest();
		Type type = new TypeToken<BaseOutSourceCasePoolRequest>() {
		}.getType();
		when(modelMapper.map(request,type)).thenReturn(req);
		OutsourceCaseInfoResponse outsourceCaseInfoResponse = new OutsourceCaseInfoResponse();

		Map<String, Object> map = new HashMap<>();

		when(aresPlusFeignClient.queryNextCaseInfo(req, userModel.getToken())).thenReturn(map);


		outSourceCaseService.queryNextCase(pageable, request, userModel);

	}


}
