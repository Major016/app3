package cn.fintecher.fplms.service.web;

import cn.caijiajia.collectionchannel.dto.req.file.BpoFileCheckReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileListReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileUploadReq;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileCheckResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileListResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileUploadResp;
import cn.caijiajia.collectionchannel.dto.vo.file.BpoFileVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.constant.DayBatchImportConstant;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/1/30 10:56
 */
@RestController
@RequestMapping("/api/file")
@Api(value = "文件校验")
public class BpoController {

    private final static Logger logger = LoggerFactory.getLogger(BpoController.class);

    @Autowired
    CollectionChannelFeignClient collectionChannelFeignClient;

    @Autowired
    CaseInfoRepository caseInfoRepository;

    @Autowired
    BatchJobStatusRepository batchJobStatusRepository;

    @ApiOperation(value = "文件检验", notes = "文件检验")
    @PostMapping("/check")
    public BpoFileCheckResp check(@RequestParam("file") MultipartFile file,
                                   @RequestParam("fileType") List<String> fileType,
                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        try {

            BpoFileCheckReq bpoFileCheckReq=new BpoFileCheckReq();
            bpoFileCheckReq.setFileName(file.getOriginalFilename());
            bpoFileCheckReq.setTenantCode(userModel.getSelectTenantCode());
            bpoFileCheckReq.setFileType(fileType);
            bpoFileCheckReq.setOperatorName(userModel.getUserName());
            bpoFileCheckReq.setFileContent(file.getBytes());
            return collectionChannelFeignClient.checkBpoFile(bpoFileCheckReq);
        } catch (Exception e) {
            logger.error("调用collectionchannel文件校验接口异常", e);
        }
        return null;
    }


    @ApiOperation(value = "文件上传", notes = "文件上传")
    @PostMapping("/updateLoad")
    public BpoFileUploadResp upload(@RequestParam("file") MultipartFile file,
                                    @RequestParam("fileType") List<String> fileType,
                                    @RequestParam("outDate") Date outDate,
                                    @ApiIgnore @CurrentOperator UserModel userModel) {
        try {

            BpoFileUploadReq bpoFileUploadReq=new BpoFileUploadReq();
            bpoFileUploadReq.setFileName(file.getOriginalFilename());
            bpoFileUploadReq.setTenantCode(userModel.getSelectTenantCode());
            bpoFileUploadReq.setFileType(fileType);
            bpoFileUploadReq.setOperatorName(userModel.getUserName());
            bpoFileUploadReq.setOutDate(outDate);
            bpoFileUploadReq.setFileContent(file.getBytes());
            return collectionChannelFeignClient.uploadBpoFile(bpoFileUploadReq);
        } catch (Exception e) {
            logger.error("调用collectionchannel文件上传接口异常", e);
        }
        return null;
    }

    @ApiOperation(value = "文件列表查询", notes = "文件列表查询")
    @PostMapping ("/fileList")
    public BpoFileListResp fileList(@RequestParam(value = "fileName",required = false)  String fileName,
                                    @RequestParam(value ="status",required = false) String status,
                                    @RequestParam(value ="operatorName",required = false) String operatorName,
                                    @RequestParam(value ="startCreateAt",required = false) Date startCreateAt,
                                    @RequestParam(value ="endCreateAt",required = false) Date endCreateAt,
                                    @RequestParam("page") Integer page,
                                    @RequestParam("size") Integer size,@ApiIgnore @CurrentOperator UserModel userModel) {
        BpoFileListResp bpoFileListResp=new BpoFileListResp();
        try {
            BpoFileListReq bpoFileListReq=new BpoFileListReq();
            bpoFileListReq.setFileName(fileName);
            bpoFileListReq.setOperatorName(operatorName);
            bpoFileListReq.setTenantCode(userModel.getSelectTenantCode());
            bpoFileListReq.setEndCreateAt(endCreateAt);
            bpoFileListReq.setStartCreateAt(startCreateAt);
            bpoFileListReq.setStatus(status);
            bpoFileListReq.setPageNum(page);
            bpoFileListReq.setPageSize(size);
            bpoFileListResp= collectionChannelFeignClient.getBpoFileList(bpoFileListReq);
        } catch (Exception e) {
            logger.error("调用collectionchannel获取文件列表接口异常", e);
        }
        if(bpoFileListResp.getResponseCode()==200){
            List<BpoFileVO> bpoFileVOList=bpoFileListResp.getData();
            if(CollectionUtils.isNotEmpty(bpoFileVOList)){
                bpoFileVOList.forEach(e->{
                    //1.查询导入的当前批次的案件数据
                    List<Integer> counts=batchJobStatusRepository.findCompleteCount(e.getBatchNo(),e.getTenantCode(), "TENANT_CASE_INFO_JOB");
                    if(CollectionUtils.isNotEmpty(counts)){
                        e.setCaseCount((Long.valueOf(counts.get(0))));
                    }
                    //2.查询当前批次的分案状态
                    List<String> distribateStatus=batchJobStatusRepository.findStatusByBatchNoWithTenantCode(e.getBatchNo(),e.getTenantCode(), "TENANT_CASE_DISTRIBUTE_JOB");
                    if(CollectionUtils.isNotEmpty(distribateStatus) && "DONE".equals(distribateStatus.get(0))){
                        e.setCaseDistributeFlag("是");
                    }else{
                        e.setCaseDistributeFlag("否");
                    }
                });

            }


        }
        return bpoFileListResp;
    }


}
