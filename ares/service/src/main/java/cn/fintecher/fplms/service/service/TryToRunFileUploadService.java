package cn.fintecher.fplms.service.service;



import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.model.response.TryRunAllotDataSource;
import cn.fintecher.fplms.service.model.response.TryRunCollectionDetail;
import cn.fintecher.fplms.service.model.response.TryToRunAllotDetail;
import cn.fintecher.fplms.service.repository.BatchJobStatusRepository;
import com.alibaba.excel.EasyExcel;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

/**  试跑文件上传到oss
 *
 * @Author: chenyuhu
 * @Date: 2021/8/2 16:38
 * @Description:
 */
@Service
public class TryToRunFileUploadService {

    private final Logger logger = LoggerFactory.getLogger(TryToRunFileUploadService.class);

    @Value("${ares.oss.bucketName}")
    private String bucketName;

    @Value("${file.base.url}")
    private String baseUrl;

    @Autowired
    private OssService ossService;

    @Autowired
    private AllotDataSourceService allotDataSourceService;
    @Autowired
    private BatchJobStatusRepository batchJobStatusRepository;

    /**
     *
     * @param taskLog
     * @param userMap
     * @param runAllotDetails
     * @param ruleCodes
     */
    public void uploadTryFile(Long taskLog, Map<String,List<User>> userMap, List<TryToRunAllotDetail> runAllotDetails, List<String> ruleCodes){
         //上传 催收资源信息
        uploadUserInfo(userMap,taskLog);
        // 上传 试跑结果
        uploadAllotDetail(runAllotDetails,taskLog);
        // 试跑源文件
        String batchNo = batchJobStatusRepository.findBatchJobStatus();
        List<TryRunAllotDataSource> allotDataSources = allotDataSourceService.tryRunAllotDataSources(batchNo,ruleCodes);
        uploadAllotDataSource(allotDataSources,taskLog);
    }

    /**
     * 上传 催收资源信息
     * @param userMap
     * @param taskLog
     */
    public void uploadUserInfo(Map<String,List<User>> userMap, Long taskLog){
        try {
            if (!userMap.isEmpty()){
                List<TryRunCollectionDetail> collectionDetails = new ArrayList<>();
                for (Map.Entry<String,List<User>> entry:userMap.entrySet()){
                    String ruleCode = entry.getKey();
                    List<User> userList = entry.getValue();
                    userList.forEach(user -> {
                        TryRunCollectionDetail detail = new TryRunCollectionDetail();
                        detail.setUserId(user.getId());
                        detail.setRealName(user.getRealName());
                        detail.setCaseSwitch(user.getCaseSwitch().name());
                        detail.setProportion(user.getProportion());
                        detail.setRuleCode(ruleCode);
                        collectionDetails.add(detail);
                    });
                }
                String fileName = taskLog + "催收资源文件"+".csv";
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                EasyExcel.write(out, TryRunCollectionDetail.class).sheet("催收资源文件").doWrite(collectionDetails);
                byte[] bytes = out.toByteArray();
                InputStream in = new ByteArrayInputStream(bytes);
                File ossFile = new File(fileName);
                FileUtils.copyInputStreamToFile(in, ossFile);
                Boolean isSuccess = ossService.uploadFile(bucketName, Constant.OSS_PATH,ossFile);
                logger.info("上传文件是否成功,{}", isSuccess);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.info("催收资源文件上传oss异常：{}", e);
        }
    }

    /**
     * 上传 试跑结果
     * @param runAllotDetails
     * @param taskLog
     */
    public void uploadAllotDetail(List<TryToRunAllotDetail> runAllotDetails, Long taskLog) {
        try {
            if (!runAllotDetails.isEmpty()) {
                String fileName = taskLog + "试跑结果文件"+".csv";
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                EasyExcel.write(out, TryToRunAllotDetail.class).sheet("试跑结果文件").doWrite(runAllotDetails);
                byte[] bytes = out.toByteArray();
                InputStream in = new ByteArrayInputStream(bytes);
                File ossFile = new File(fileName);
                FileUtils.copyInputStreamToFile(in, ossFile);
                Boolean isSuccess = ossService.uploadFile(bucketName, Constant.OSS_PATH, ossFile);
                logger.info("上传文件是否成功,{}", isSuccess);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.info("试跑结果明细上传oss异常：{}",e);
        }
    }

    /**
     * 上传 试跑源文件
     * @param allotDataSources
     * @param taskLog
     */
    public void uploadAllotDataSource(List<TryRunAllotDataSource> allotDataSources, Long taskLog) {
        try {
            if (!allotDataSources.isEmpty()) {
                String fileName = taskLog + "试跑源文件"+".csv";
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                EasyExcel.write(out, TryRunAllotDataSource.class).sheet("试跑源文件").doWrite(allotDataSources);
                byte[] bytes = out.toByteArray();
                InputStream in = new ByteArrayInputStream(bytes);
                File ossFile = new File(fileName);
                FileUtils.copyInputStreamToFile(in, ossFile);
                Boolean isSuccess = ossService.uploadFile(bucketName, Constant.OSS_PATH, ossFile);
                logger.info("上传文件是否成功,{}", isSuccess);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.info("试跑源文件上传oss异常：{}",e);
        }
    }
}
