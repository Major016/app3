package cn.caijiajia.collection.controller;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.collectionengine.domain.CollectionCaseInfo;
import cn.caijiajia.collection.collectionengine.mapper.CollectionCaseInfoMapper;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.common.resp.yundianmao.ImportCaseBaseInfoResp;
import cn.caijiajia.collection.delegator.YdmDelegator;
import cn.caijiajia.collection.pgsql.mapper.PartitionTableRecord;
import cn.caijiajia.collection.pgsql.mapper.PartitionTableRecordMapper;
import cn.caijiajia.collection.service.FetchCollectionPushService;
import cn.caijiajia.collection.service.SupplierDpService;
import cn.caijiajia.collection.service.pgsql.PartitionTableService;
import cn.caijiajia.collection.util.DateUtils;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.assertj.core.util.DateUtil.now;

@RestController
@RequestMapping(value = "/dp")
@Api(description = "dp")
public class TestDpOssController {

    @Autowired
    private OssService ossService;
    @Autowired
    private SupplierDpService supplierDpService;
    @Autowired
    private CollectionCaseInfoMapper collectionCaseInfoMapper;
    @Autowired
    private YdmDelegator ydmDelegator;


    @Autowired
    private PartitionTableService partitionTableService;

    @Autowired
    FetchCollectionPushService fetchCollectionPushService;
    @Autowired
    PartitionTableRecordMapper partitionTableRecordMapper;
    @ApiOperation(value = "工作手机导入模板文件下载", notes = "工作手机导入模板文件下载")
    @GetMapping("/fileList")
    public ResponseEntity getFileList(@RequestParam String path) {

        AliyunVaultContext.setAccount("bigdata");
        try{
            return ResponseEntity.ok().body(ossService.listObjects("lattebank-bigdata-dp-ads-app-collect-sit",path));
        }finally {
            AliyunVaultContext.removeAccount();
        }

    }

    @ApiOperation(value = "工作手机导入模板文件下载", notes = "工作手机导入模板文件下载")
    @GetMapping("/fileInfo")
    public ResponseEntity getFileInfo(@RequestParam String path) throws Exception{

        AliyunVaultContext.setAccount("bigdata");
        try{
            InputStream inputStream = ossService.downloadFile("lattebank-bigdata-dp-ads-app-collect-sit",path);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuffer sb = new StringBuffer();
            String str;
            while (true) {
                str = reader.readLine();
                if(str != null) {
                    sb.append(str);
                    sb.append("\\n\\r");
                    System.out.println(str);
                }else{
                    break;
                }
            }
            return ResponseEntity.ok().body(sb.toString());
        }finally {
            AliyunVaultContext.removeAccount();
        }

    }

    @GetMapping("/sendM1")
    public ResponseEntity sendM1(@RequestParam String path) {

        supplierDpService.lawsuitFileSend(path);
        return ResponseEntity.ok("1");
    }

    @GetMapping("/sendM2")
    public ResponseEntity sendM2(@RequestParam String path) {

        supplierDpService.lawsuitOssSend();
        return ResponseEntity.ok("1");
    }


    @GetMapping("/testCollectionCaseInfo")
    public ResponseEntity testCollectionCaseInfo(@RequestParam String path) {
        List<String> ruleCodes = Arrays.asList("AI_5046", "AI_5052", "AI_5056");
        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.queryCaseInfoByDateRuleId(DateUtils.getTimeAtStartOfDay(now())
                ,DateUtils.getTimeAtEndOfDay(now()),ruleCodes,0l);
        return ResponseEntity.ok(collectionCaseInfos);
    }

    @PostMapping("/testKunli")
    public ImportCaseBaseInfoResp testKunli(@RequestBody ImportCaseBaseInfoReq importCaseReq){
        return ydmDelegator.importCase(importCaseReq);
    }



    @GetMapping("/testpg")
    public String testpg(@RequestParam String type){

        partitionTableService.initPartitionTablesRangeForMonth(new Date());
        partitionTableService.initPartitionTablesRangeForWeek(new Date());
        PartitionTableRecord ptr = new PartitionTableRecord();
        ptr.setType(1);
        ptr.setExtra("{\"tenantId\":\"1\"}");
        ptr.setTenantId("1");
        ptr.setRemark("测试");
        ptr.setCreateDate(new Date());
        ptr.setCreateBy("1");
        ptr.setSuccess(true);
        ptr.setId(IdUtil.fastSimpleUUID());
        partitionTableRecordMapper.insertPartitionTableRecord(ptr);
        return type;
    }

    @GetMapping("/tesBpm")
    public String testBpm(){
        fetchCollectionPushService.execute("");
        return "ok";
    }

}
