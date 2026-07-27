package cn.caijiajia.collection.controller.repair;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.RepairBatchConf;
import cn.caijiajia.collection.constant.repair.DetailRepairStatusEnum;
import cn.caijiajia.collection.domain.RepairBatchDetail;
import cn.caijiajia.collection.form.CommonResp;
import cn.caijiajia.collection.form.req.RepairBatchListReq;
import cn.caijiajia.collection.form.resp.RepairBatchListResp;
import cn.caijiajia.collection.service.repair.RepairBatchDetailService;
import cn.caijiajia.collection.service.repair.RepairBatchService;
import cn.caijiajia.collection.util.DateUtils;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.collection.configuration.RepairBatchConf.BATCH_DETAIL_DOWNLOAD_FILENAME;
import static cn.caijiajia.collection.configuration.RepairBatchConf.WRITE_LINE;
import static cn.caijiajia.collection.util.DateUtils.YMDHMS2;

/**
 * @author xun.wang
 * @description RepairBatchController
 * @date 2021/3/10 上午10:43
 */
@RestController
@RequestMapping(value = "/repair/batch")
public class RepairBatchController {
    @Resource
    private Configs configs;
    @Resource
    private RepairBatchService repairBatchService;
    @Resource
    private RepairBatchDetailService repairBatchDetailService;

    @RequestMapping("/list")
    public CommonResp<PageInfo<RepairBatchListResp>> list(@RequestBody RepairBatchListReq batchListReq){
        PageInfo<RepairBatchListResp> pageInfo=repairBatchService.list(batchListReq);
        return CommonResp.success(pageInfo);
    }
    @RequestMapping("/save")
    public CommonResp save(@RequestParam("file") MultipartFile file) throws IOException {
        RepairBatchConf conf =configs.getRepairBatchConf();
        long fileSize=file.getSize();
        if(fileSize>=conf.getFileMaxSize()){
            return CommonResp.failure("文件过大！");
        }
        File newFile=new File(file.getName());
        //通过CommonsMultipartFile的方法直接写文件（注意这个时候）
        file.transferTo(newFile);
        List<String> list=FileUtils.readLines(newFile, StandardCharsets.UTF_8);
        if(list.size()<(conf.getUploadMinRecord()+1)){
            return CommonResp.failure("最少上传"+conf.getUploadMinRecord()+"条！");
        }
        if(list.size() > (conf.getUploadMaxRecord()+1)){
            return CommonResp.failure("最多上传"+conf.getUploadMaxRecord()+"条！");
        }
        return repairBatchService.save(list);
    }

    @RequestMapping("/download")
    public void update(String batchNo, HttpServletResponse response) throws IOException {
        List<RepairBatchDetail> list=repairBatchDetailService.list(batchNo);
        String day=DateTime.now().toString(DateUtils.YMD);
        String fileName=String.format(BATCH_DETAIL_DOWNLOAD_FILENAME,batchNo,day);

        //创建csv文件
        File file=cn.caijiajia.collection.util.FileUtils.createFile(fileName);
        List<String> lines=Lists.newArrayList("案件编号,客户号,uid,客户姓名,修复状态,最近更新时间,修复的号码数量");
        list.forEach(item->{
            String updateTimeStr=DateUtils.convert2Str(item.getUpdatedAt(),YMDHMS2);
            String repairStatus=DetailRepairStatusEnum.findDesc(item.getRepairStatus());
            String line=String.format(WRITE_LINE,item.getCaseNo(),item.getCustomNo(),item.getUid(),item.getCustomName(),repairStatus,updateTimeStr,item.getPhoneNum());
            lines.add(line);
        });
        //将内容写到csv文件
        FileUtils.writeLines(file,lines,true);

        response.setHeader("Content-Disposition", "attachment;filename="+ new String(fileName.getBytes(),"ISO-8859-1"));
        //把文件写出去
        cn.caijiajia.collection.util.FileUtils.writeFileToOutput(file,response.getOutputStream());
    }
    @RequestMapping("/back")
    public CommonResp back(@RequestBody Map<String,String> param){
        String id=param.get("id");
        if(StringUtils.isBlank(id)){
            return CommonResp.failure("id不能为空");
        }
        repairBatchService.repairBatchBack(Long.valueOf(id));
        return CommonResp.success();
    }
    @RequestMapping("/sync")
    public CommonResp sync(@RequestBody Map<String,String> param){
        String id=param.get("id");
        if(StringUtils.isBlank(id)){
            return CommonResp.failure("id不能为空");
        }
        return repairBatchService.repairBatchSync(Long.valueOf(id));
    }

}
