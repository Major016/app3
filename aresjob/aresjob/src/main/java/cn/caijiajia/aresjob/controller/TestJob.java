package cn.caijiajia.aresjob.controller;

import cn.caijiajia.aresjob.job.*;
import cn.caijiajia.aresjob.job.context.CollectionContext;
import cn.caijiajia.aresjob.job.impl.MedCaseInfoImportService;
import cn.caijiajia.aresjob.service.NotaryApplyExpiredService;
import cn.caijiajia.aresjob.service.NotaryExecuteExpiredService;
import cn.caijiajia.callassist.common.req.CallAssistReq;
import cn.caijiajia.callassist.common.resp.CallAssistResp;
import cn.caijiajia.callassist.common.vo.CallAssistVo;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * The type Test job.
 */
@RestController
public class TestJob {
    @Resource
    private TenantBatchUpdateUidJob tenantBatchUpdateUidJob;
    /**
     * The Tenant update rule code job.
     */
    @Autowired
    TenantUpdateRuleCodeJob tenantUpdateRuleCodeJob;
    /**
     * The Tenant case info import job.
     */
    @Autowired
    TenantCaseInfoImportJob tenantCaseInfoImportJob;

    /**
     * The Tenant order info import job.
     */
    @Autowired
    TenantOrderInfoImportJob tenantOrderInfoImportJob;

    /**
     * The Contact info import job.
     */
    @Autowired
    TenantContactInfoImportJob contactInfoImportJob;
    /**
     * The Tenant case distribute job.
     */
    @Autowired
    TenantCaseDistributeJob tenantCaseDistributeJob;
    /**
     * The Tenant case auth job.
     */
    @Autowired
    TenantCaseAuthJob tenantCaseAuthJob;

    @Autowired
    private CallAssistFeignClient callAssistFeignClient;

    @Autowired
    private PlcSyncDataJob plcSyncDataJob;

    @Autowired
    private PlcDataGenerationPlanJob plcDataGenerationPlanJob;

    @Autowired
    private TenantOutCollectionJob tenantOutCollectionJob;

    @Autowired
    private RecommendDistributeJob recommendDistributeJob;


    /**
     * The Person mgm task schedule job.
     */
    @Autowired
    PersonMgmTaskScheduleJob personMgmTaskScheduleJob;

    @Autowired
    private OutFollowupCallBackJob outFollowupCallBackJob;

    @Autowired
    private NotaryExecuteExpiredService notaryExecuteExpiredService;
    @Autowired
    private NotaryApplyExpiredService notaryApplyExpiredService;

    @Autowired
    private TenantCaseDecisionResultJob tenantCaseDecisionResultJob;
    @Autowired
    private CaseInfoRecordExtClearJob caseInfoRecordExtClearJob;

    @Autowired
    private AiCaseDayClear aiCaseDayClear;

    @Autowired
    private AiCaseDistributeJob aiCaseDistributeJob;
    @Autowired
    private AiCaseTurnRecordJob aiCaseTurnRecordJob;

    @Autowired
    private CaseResultInfoImportJob caseResultInfoImportJob;

    @Autowired
    private MedCaseInfoImportService medCaseInfoImportService;
    @Resource
    private CollectionMonitorJob collectionMonitorJob;

    @Autowired
    private ViolationImportJob violationImportJob;

    @Autowired
    private ContactInfoScheduleImprotJob contactInfoScheduleImportJob;

    @Autowired
    private CustInfoScheduleImportJob custInfoScheduleImportJob;

    @Autowired
    private OrderInfoScheduleImprotJob orderInfoImportJob;
    @Resource
    private TenantCaseAssistDistributeJob tenantCaseAssistDistributeJob;
    @Resource
    private FaceRecognizeCompensateJob faceRecognizeCompensateJob;
    @Resource
    private ViolationUserLockJob violationUserLockJob;

    @Resource
    private AiAutoSummaryJob aiAutoSummaryJob;

    /**
     * Person mgm task schedule job object.
     *
     * @return the object
     */
    @GetMapping("/personMgmTaskScheduleJob")
    public Object personMgmTaskScheduleJob(){
        ShardingContext build = ShardingContext.builder()
                    .shardingTotal(1)
                    .shardingItem(0).build();
       return personMgmTaskScheduleJob.execute(build,"");
    }


    /**
     * Job rule code object.
     *
     * @return the object
     */
    @GetMapping("/jobRuleCode")
    public Object jobRuleCode() {
        String msg = "{\"tenantCode\":\"zxxj\"}";
        return tenantUpdateRuleCodeJob.execute(msg);
    }

    /**
     * Case auth job object.
     *
     * @param tenantCode    the tenant code
     * @param shardingTotal the sharding total
     * @param shardingItem  the sharding item
     * @return the object
     */
    @GetMapping("/caseAuthJob")
    public Object caseAuthJob(String tenantCode, Integer shardingTotal, Integer shardingItem) {
        String msg = "{\"tenantCode\":\"" + tenantCode + "\"}";
        ShardingContext context = ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build();
        return tenantCaseAuthJob.execute(context, msg);
    }

    /**
     * tenantBatchUpdateUidJob
     *
     * @param tenantCode    the tenant code
     * @param shardingTotal the sharding total
     * @param shardingItem  the sharding item
     * @return the object
     */
    @GetMapping("/tenantBatchUpdateUidJob")
    public Object tenantBatchUpdateUidJob(String tenantCode, Integer shardingTotal, Integer shardingItem) {
        String msg = "{\"tenantCode\":\"" + tenantCode + "\"}";
        ShardingContext context = ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build();
        return tenantBatchUpdateUidJob.execute(context, msg);
    }

    /**
     * tenantBatchUpdateUidJob
     *
     * @param tenantCode    the tenant code
     * @param shardingTotal the sharding total
     * @param shardingItem  the sharding item
     * @return the object
     */
    @GetMapping("/tenantCaseInfoImportJob")
    public Object tenantCaseInfoImportJob(String tenantCode, Integer shardingTotal, Integer shardingItem) {
        String msg = "{\"tenantCode\":\"" + tenantCode + "\"}";
        ShardingContext context = ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build();
        return tenantCaseInfoImportJob.execute(context, msg);
    }

    /**
     * Test tenant case info import job object.
     *
     * @param ShardingItem  the sharding item
     * @param shardingTotal the sharding total
     * @return the object
     */
    @GetMapping("/testTenantCaseInfoImportJob")
    public Object testTenantCaseInfoImportJob(int ShardingItem,int shardingTotal) {
        ShardingContext shardingContext = ShardingContext.builder().build();
        shardingContext.setShardingItem(ShardingItem);
        shardingContext.setShardingTotal(shardingTotal);
        String msg = "{\"tenantCode\":\"zxxj\"}";
        CollectionContext c = new CollectionContext();
        c.setBatchNo("20221124001");
        c.setTenantCode("zxxj");
        return tenantCaseInfoImportJob.execute(shardingContext,msg);

    }

    /**
     * Test tenant order info import job object.
     *
     * @param ShardingItem  the sharding item
     * @param shardingTotal the sharding total
     * @return the object
     */
    @GetMapping("/testTenantOrderInfoImportJob")
    public Object testTenantOrderInfoImportJob(int ShardingItem,int shardingTotal) {
       ShardingContext shardingContext = ShardingContext.builder().build();
       shardingContext.setShardingItem(ShardingItem);
       shardingContext.setShardingTotal(shardingTotal);
        String msg = "{\"tenantCode\":\"zxxj\"}";
        CollectionContext c = new CollectionContext();
        c.setBatchNo("20221124001");
        c.setTenantCode("zxxj");
        return tenantOrderInfoImportJob.execute(shardingContext,msg);

    }

    /**
     * Test tenant contact info import job object.
     *
     * @param ShardingItem  the sharding item
     * @param shardingTotal the sharding total
     * @return the object
     */
    @GetMapping("/tenantContactInfoImportJob")
    public Object testTenantContactInfoImportJob(int ShardingItem,int shardingTotal) {
        ShardingContext shardingContext = ShardingContext.builder().build();
        shardingContext.setShardingItem(ShardingItem);
        shardingContext.setShardingTotal(shardingTotal);
        String msg = "{\"tenantCode\":\"zxxj\"}";
        CollectionContext c = new CollectionContext();
        c.setBatchNo("20221129001");
        c.setTenantCode("zxxj");
        return contactInfoImportJob.execute(shardingContext,msg);

    }

    /**
     * Tenant case distribute job object.
     *
     * @return the object
     */
    @GetMapping("/tenantCaseDistributeJob")
    public Object tenantCaseDistributeJob() {
        String msg = "{\"tenantCode\":\"zxxj\"}";
        return tenantCaseDistributeJob.execute(msg);

    }


    /**
     * Test callassist object.
     *
     * @return the object
     */
    @GetMapping("/testCallassist")
    public Object testCallassist() {

        List<CallAssistVo> callAssistVos = new ArrayList<>();
        CallAssistVo callAssistVo = new CallAssistVo();
        callAssistVo.setBizCode("1");
        callAssistVo.setBizSerial("2");
        callAssistVo.setUid("3");
        callAssistVo.setPhone("4");
        callAssistVos.add(callAssistVo);



        CallAssistResp callAssistResp = null;
        CallAssistReq req = CallAssistReq.builder().data(callAssistVos).build();

        callAssistResp = callAssistFeignClient.outBoundAssist(req);
        return null;
    }


    /**
     * Sync job test object.
     *
     * @return the object
     */
    @GetMapping("/syncJobTest")
    public Object syncJobTest() {
        String externalData = "{\"businessName\":\"plcCaseTurnRecordSyncDataService\"}";
        return plcSyncDataJob.execute(externalData);

    }

    /**
     * Generat job test object.
     *
     * @return the object
     */
    @GetMapping("/generatJobTest")
    public Object generatJobTest() {
        String externalData = "{\"businessName\":\"plcCaseTurnRecordSyncDataService\",\"syncLevel\":20,\"minDay\":-30,\"cuteType\":\"D\"}";
        return plcDataGenerationPlanJob.execute(externalData);

    }

    /**
     * Case handle object.
     *
     * @return the object
     */
    @GetMapping("/caseHandle")
    public Object caseHandle() {
        return recommendDistributeJob.execute("");
    }

    /**
     * Shuhe out collection object.
     *
     * @return the object
     */
    @GetMapping("/shuheOutCollection")
    public Object shuheOutCollection() {
        String externalData = "{\"tenantCode\":\"shuhe\"}";
        return tenantOutCollectionJob.execute(externalData);

    }

    /**
     * Out followup call back job object.
     *
     * @return the object
     */
    @GetMapping("/outFollowupCallBackJob")
    public Object outFollowupCallBackJob() {
        return outFollowupCallBackJob.execute(null);

    }

    /**
     * Notary execute expired service.
     */
    @GetMapping("/notaryExecuteExpired")
    public void NotaryExecuteExpiredService() {
        notaryExecuteExpiredService.execute();
    }

    /**
     * Notary apply expired service.
     */
    @GetMapping("/notaryApplyExpired")
    public void NotaryApplyExpiredService() {
        notaryApplyExpiredService.execute();
    }

    /**
     * Tenant case decision result job.
     *
     * @param ShardingItem  the sharding item
     * @param shardingTotal the sharding total
     */
    @GetMapping("/zxxjCaseDecisionResultJobTest")
    public void tenantCaseDecisionResultJob(int ShardingItem,int shardingTotal){
        ShardingContext shardingContext = ShardingContext.builder().build();
        shardingContext.setShardingItem(ShardingItem);
        shardingContext.setShardingTotal(shardingTotal);
        String externalData = "{\"tenantCode\":\"zxxj\"}";
        tenantCaseDecisionResultJob.execute(shardingContext,externalData);
    }

    /**
     * Ai case day clear.
     */
    @GetMapping("/aiCaseDayClear")
    public void aiCaseDayClear(){
        aiCaseDayClear.execute("");
    }

    /**
     * Ai case distribute job.
     */
    @GetMapping("/aiCaseDistributeJob")
    public void aiCaseDistributeJob(){
        aiCaseDistributeJob.execute("");
    }

    /**
     * Ai case turn record job.
     *
     * @param item the item
     */
    @GetMapping("/aiCaseTurnRecordJob")
    public void aiCaseTurnRecordJob(@RequestParam("item") String item){
        aiCaseTurnRecordJob.execute(item);
    }

    /**
     * Case result info import job.
     *
     * @param item the item
     */
    @GetMapping("/caseResultInfoImportJob")
    public void caseResultInfoImportJob(@RequestParam("item") String item){
        caseResultInfoImportJob.execute(item);
    }


    /**
     * Case info record ext clear job.
     */
    @GetMapping("/caseInfoRecordExtClearJob")
    public void caseInfoRecordExtClearJob(){
        caseInfoRecordExtClearJob.execute("");
    }

    /**
     * Med oss job.
     */
    @GetMapping("/medOssJob")
    public void medOssJob(){
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();

        medCaseInfoImportService.runJob("",shardingContext);
    }

    /**
     * Violation import job.
     */
    @GetMapping("/violationImportJob")
    public void violationImportJob(){
        violationImportJob.execute("");
    }

    /**
     * collectionMonitorJob
     */
    @GetMapping("/collectionMonitorJob")
    public void collectionMonitorJob() {
        collectionMonitorJob.execute("");
    }

    /**
     * contactInfoImportJob
     */
    @GetMapping("/contactInfoImportJob")
    public void contactInfoImportJob() {
        contactInfoScheduleImportJob.execute("");
    }

    /**
     * contactInfoImportJob
     */
    @GetMapping("/custInfoScheduleImprotJob")
    public void custInfoScheduleImprotJob() {
        custInfoScheduleImportJob.execute("");
    }

    /**
     * orderInfoImportJob
     */
    @GetMapping("/orderInfoImportJob")
    public void orderInfoImportJob() {
        orderInfoImportJob.execute("");
    }

    /**
     * tenantCaseAssistDistributeJob
     *
     * @param shardingTotal the sharding total
     * @param shardingItem  the sharding item
     * @param externalData  the external data
     */
    @GetMapping("/tenantCaseAssistDistributeJob")
    public void tenantCaseAssistDistributeJob(int shardingTotal, int shardingItem, String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build();
        tenantCaseAssistDistributeJob.execute(shardingContext, externalData);
    }

    /**
     * faceRecognizeCompensateJob
     *
     * @param shardingTotal the sharding total
     * @param shardingItem  the sharding item
     * @param externalData  the external data
     */
    @GetMapping("/faceRecognizeCompensateJob")
    public void faceRecognizeCompensateJob(int shardingTotal, int shardingItem, String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build();
        faceRecognizeCompensateJob.execute(shardingContext, externalData);
    }

    /**
     * aiAutoSummaryJob
     *
     * @param externalData externalData
     */
    @GetMapping("/aiAutoSummaryJob")
    public void faceRecognizeCompensateJob(String externalData) {
        aiAutoSummaryJob.execute(externalData);
    }

    /**
     * violationUserLockJob
     *
     * @param shardingTotal shardingTotal
     * @param shardingItem  shardingItem
     * @param externalData  externalData
     */
    @GetMapping("/violationUserLockJob")
    public void violationUserLockJob(int shardingTotal, int shardingItem, String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build();
        violationUserLockJob.execute(shardingContext, externalData);
    }

}
