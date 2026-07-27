package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.service.model.request.CaseNumberListRequest;
import cn.fintecher.fplms.service.model.request.OutCompanySyncRequest;
import cn.fintecher.fplms.service.model.request.PersonalAddressSyncRequest;
import cn.fintecher.fplms.service.model.request.PersonalContactSyncRequest;
import cn.fintecher.fplms.service.service.OutsourceSyncService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @Auther: xiaqun
 * @Description: 外包数据同步测试相关接口
 * @Date: 16:57 2020/12/27
 */

@RestController
@RequestMapping("/api/outsourceSyncController")
@Api(value = "外包数据同步测试相关接口")
public class OutsourceSyncController {
    private static final Logger log = LoggerFactory.getLogger(OutsourceSyncController.class);

    @Autowired
    private OutsourceSyncService outsourceSyncService;

    /**
     * 测试数据同步
     */
    @GetMapping("/testSync")
    @ApiOperation(value = "测试数据同步", notes = "测试数据同步")
    public ResponseEntity<Void> testSync() {
        log.debug("REST request to test sync");
        outsourceSyncService.dataToOutsource();
        return ResponseEntity.ok().build();
    }

    /**
     * 测试外包数据删除
     */
    @PostMapping("/testDelete")
    @ApiOperation(value = "测试外包数据删除", notes = "测试外包数据删除")
    public ResponseEntity<Void> testDelete(@RequestBody CaseNumberListRequest request) {
        log.debug("REST request to test delete");
        outsourceSyncService.dataDelete(request.getCaseNumbers());
        return ResponseEntity.ok().build();
    }

    /**
     * 测试发送催记信息
     */
    @PostMapping("/testRecordSync")
    @ApiOperation(value = "测试发送催记信息", notes = "测试发送催记信息")
    public ResponseEntity<Void> testRecordSync(@RequestBody CaseFollowupRecord caseFollowupRecord) {
        log.debug("Rest request to test record sync");
        outsourceSyncService.recordToOutsource(caseFollowupRecord);
        return ResponseEntity.ok().build();
    }

    /**
     * 测试发送联系人信息
     */
    @PostMapping("/testPersonalContactSync")
    @ApiOperation(value = "测试发送联系人信息", notes = "测试发送联系人信息")
    public ResponseEntity<Void> testPersonalContactSync(@RequestBody PersonalContactSyncRequest request) {
        log.debug("REST request to test personal contact sync");
        outsourceSyncService.contactToOutsource(request);
        return ResponseEntity.ok().build();
    }

    /**
     * 测试发送地址信息
     */
    @PostMapping("/testPersonalAddressSync")
    @ApiOperation(value = "测试发送地址信息", notes = "测试发送地址信息")
    public ResponseEntity<Void> testPersonalAddressSync(@RequestBody PersonalAddressSyncRequest request) {
        log.debug("REST request to test personal address sync");
        outsourceSyncService.addressToOutsource(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/testOutCompanyOrgSync")
    @ApiOperation(value = "测试发送外包公司到外包平台", notes = "测试发送外包公司到外包平台")
    public ResponseEntity<Void> testOutCompanyOrgSync(@RequestBody OutCompanySyncRequest request){
        log.debug("同步外包公司到外包平台机构树，请求参数:[{}]", request);
        outsourceSyncService.outCompanyToOrg(request);
        return ResponseEntity.ok().build();
    }
}
