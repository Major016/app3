package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionEngineFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseRecommendBaseResponse;
import cn.fintecher.fplms.service.model.response.RecommendCaseInfoResponse;
import cn.fintecher.fplms.service.model.response.RecommendFeignCaseInfoVO;
import cn.fintecher.fplms.service.model.response.RecommendFeignPollCaseVO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.RecommendActionRecordRepository;
import cn.fintecher.fplms.service.service.enums.RecommendActionEnum;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class CaseRecommendServiceTest {
	@InjectMocks
	private CaseRecommendService caseRecommendService;

	@Mock
	private CaseInfoService caseInfoService;

	@Mock
	private RecommendActionRecordRepository recommendActionRecordRepository;

	@Mock
	private UserService userService;

	@Mock
	private RuleCodeService ruleCodeService;

	@Mock
	private Configs configs;

	@Mock
	private CollectionEngineFeignClient collectionEngineFeignClient;


	@Mock
	private CaseInfoRecordRepository caseInfoRecordRepository;

	@Mock
	private DistributedLock distributedLock;

	@Mock
	private TnqBillClientV2 tnqBillClientV2;


	@Test
	public void pollCase() {
		RecommendPollCaseRequest request = new RecommendPollCaseRequest();
		UserModel userModel = new UserModel();
		userModel.setUserId(1L);

		Map<String, String> config = new HashMap<>();
		config.put("start","00:0");
		config.put("end","23:59");

		when(configs.getAresRecommendDurationConfig()).thenReturn(config);


		RecommendFeignPollCaseVO recommendFeignPollCaseVO = new RecommendFeignPollCaseVO();
		recommendFeignPollCaseVO.setCode(HttpStatus.OK.value());
		recommendFeignPollCaseVO.setCaseNumber("123");

		when(collectionEngineFeignClient.getRecommend(userModel.getUserId())).thenReturn(recommendFeignPollCaseVO);
		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setCaseNumber("123");
		when(caseInfoService.findCaseInfo(recommendFeignPollCaseVO.getCaseNumber())).thenReturn(caseInfo);

		request.setNextFlag(true);


		List<RecommendActionRecord> list = new ArrayList<>();

		BooleanBuilder query = new BooleanBuilder();
		query.and(QRecommendActionRecord.recommendActionRecord.caseNumber.eq("123"))
				.and(QRecommendActionRecord.recommendActionRecord.userId.eq(1L))
				.and(QRecommendActionRecord.recommendActionRecord.action.in(RecommendActionEnum.LIKE.name(), RecommendActionEnum.CANCEL_LIKE.name()));
		PageRequest page = PageRequest.of(0, 1, Sort.by(new Sort.Order(Sort.Direction.DESC, "id")));

		Iterable<RecommendActionRecord> recordIterable = new ArrayList<>();
//		when(recommendActionRecordRepository.findAll(query, page)).thenReturn(recordIterable);
		caseRecommendService.pollCase(request,userModel);
	}

	@Test
	public void dealCaseLike() {
		RecommendCaseLikeRequest request=new RecommendCaseLikeRequest();
		UserModel userModel= new UserModel();
		userModel.setUserId(1L);
		request.setCaseNumber("123");
		request.setType(1);
		RecommendFeignCaseInfoVO vo = new RecommendFeignCaseInfoVO();
		vo.setCaseNumber("123");
		when(collectionEngineFeignClient.queryCaseInfo(request.getCaseNumber())).thenReturn(vo);

		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setUid("123");
		caseInfo.setCaseNumber("123");
		caseInfo.setRuleCode("123");
		when(caseInfoService.findCaseInfo(vo.getCaseNumber())).thenReturn(caseInfo);

		caseRecommendService.dealCaseLike(request,userModel);

	}


	@Test
	public void dealCaseSave() {
		RecommendCaseSaveRequest request=new RecommendCaseSaveRequest();
		UserModel userModel= new UserModel();
		userModel.setUserId(1L);
		request.setCaseNumber("123");


		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setUid("123");
		caseInfo.setCaseNumber("123");
		caseInfo.setStopCollectionStatus("NO");
		caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
		caseInfo.setRuleCode("123");
		when(caseInfoService.findCaseInfo(request.getCaseNumber())).thenReturn(caseInfo);


		RecommendFeignCaseInfoVO vo = new RecommendFeignCaseInfoVO();
		vo.setRecentCollectorId(1L);
		vo.setCaseNumber("123");
		vo.setCaseStatus("PROCESSED");
		when(collectionEngineFeignClient.queryCaseInfo(request.getCaseNumber())).thenReturn(vo);

		CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
		when(caseInfoRecordRepository.queryByCaseNumber(vo.getCaseNumber())).thenReturn(null);

		RuleCode ruleCode = new RuleCode();
		ruleCode.setCodeDistributeParam("{\"saveDays\":\"1\"}");
		when(ruleCodeService.queryByCode(caseInfo.getRuleCode())).thenReturn(ruleCode);


		when(caseInfoRecordRepository.count(any(BooleanBuilder.class))).thenReturn(1L);

		String result = "{\"code\":\"200\"}";
		when(collectionEngineFeignClient.updateCase(any(RecommendUpdateCaseInfoRequest.class))).thenReturn(result);


		caseRecommendService.dealCaseSave(request,userModel);
	}


	@Test
	public void releaseCaseRecommend() {
		RecommendCaseReleaseRequest request=new RecommendCaseReleaseRequest();
		UserModel userModel= new UserModel();
		userModel.setUserId(1L);
		request.setCaseNumber("123");


		RecommendFeignCaseInfoVO vo = new RecommendFeignCaseInfoVO();
		vo.setRecentCollectorId(1L);
		vo.setCaseStatus("PROCESSING");

		when(collectionEngineFeignClient.queryCaseInfo(request.getCaseNumber())).thenReturn(vo);


		String result = "{\"code\":\"200\"}";
		when(collectionEngineFeignClient.updateCase(any(RecommendUpdateCaseInfoRequest.class))).thenReturn(result);



		caseRecommendService.releaseCaseRecommend(request,userModel);
	}


	@Test
	public void saveAction() {
		RecommendActionRequest request=new RecommendActionRequest();
		UserModel userModel= new UserModel();
		userModel.setUserId(1L);

		request.setCaseNumber("123");
		request.setEndTime("2024-01-18 19:00:00");
		request.setStartTime("2024-01-18 12:00:00");
		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setUid("123");
		caseInfo.setCaseNumber("123");
		caseInfo.setStopCollectionStatus("NO");
		caseInfo.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED);
		caseInfo.setRuleCode("123");
		when(caseInfoService.findCaseInfo(request.getCaseNumber())).thenReturn(caseInfo);

		caseRecommendService.saveAction(request,userModel);

	}


	@Test
	public void updateCaseRecommendCasePaidOff() {
		CaseInfo caseInfo = new CaseInfo();
		caseInfo.setUid("123");
		caseInfo.setCaseNumber("123");
		caseInfo.setCollectionStatus("入催");


		TnqBillRespFeignV2 tnqBillRespFeignV2 = new TnqBillRespFeignV2();
		List<LoanInfoNewItemFeignV2> loanList = new ArrayList<>();
		LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
		loanList.add(loanInfoNewItemFeignV2);

		tnqBillRespFeignV2.setLoanList(loanList);
		when(tnqBillClientV2.tnqBillV2(any(TNQBillReqFeign.class))).thenReturn(tnqBillRespFeignV2);



		caseRecommendService.updateCaseRecommendCasePaidOff(caseInfo);

	}
}
