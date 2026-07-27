package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.common.req.mashang.OpenBatchCallListReq;
import cn.caijiajia.collection.common.req.yundianmao.ImportCaseBaseInfoReq;
import cn.caijiajia.collection.domain.ColOutsourceTaskMock;
import cn.caijiajia.collection.service.ColMockService;
import cn.caijiajia.collection.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.csvreader.CsvReader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author changyong
 * @date 2021/2/19 | 5:32 下午
 *
 * @Description:
 * 用于mock委外接口，做新老数据对比
 */
@RestController
@RequestMapping(value = "/mock")
@Slf4j
public class ColMockController {

    @Autowired
    private ColMockService colMockService;

    /**
     *
     *  腾讯云推送请求
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/tencent", method = RequestMethod.POST)
    public void tencentPush(HttpServletRequest request) throws IOException {
        // 创建一个通用的多部分解析器
        CommonsMultipartResolver multipartResolver = new CommonsMultipartResolver(
                request.getSession().getServletContext());
        // 判断 request 是否有文件上传,即多部分请求
        if (multipartResolver.isMultipart(request)) {
            // 转换成多部分request
            MultipartHttpServletRequest multiRequest = (MultipartHttpServletRequest) request;
            // 取得request中的所有文件名
            Iterator<String> iter = multiRequest.getFileNames();
            MultipartFile file = null;
            while (iter.hasNext()) {
                // 取得上传文件
                file = multiRequest.getFile(iter.next());
            }
            if (file != null) {
                CsvReader csvReader = new CsvReader(file.getInputStream(), ',', Charset.forName("GBK"));
                try {
                    List<ColOutsourceTaskMock> colOutsourceTaskMockList = Lists.newArrayList();
                    while (csvReader.readRecord()) {
                        String rawRecord = csvReader.getRawRecord();
                        ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                        colOutsourceTaskMock.setAcctUid(csvReader.get("ACCT_UID"));
                        colOutsourceTaskMock.setSourceId("TENCENT");
                        colOutsourceTaskMock.setType("new");
                        colOutsourceTaskMock.setUploadJson(rawRecord);
                        colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                        colOutsourceTaskMockList.add(colOutsourceTaskMock);
                    }
                    colMockService.saveMockData(colOutsourceTaskMockList);
                } catch (Exception e) {
                    log.warn("插入tencent mock数据异常：", e);
                }
                csvReader.close();
            }

        }
    }

    /**
     *
     *  马上推送请求
     *
     * @param openBatchCallListReq
     * @return
     */
    @RequestMapping(value = "/mashang", method = RequestMethod.POST)
    public void mashangPush(@RequestBody OpenBatchCallListReq openBatchCallListReq) {
        List<OpenBatchCallListReq.OpenCallListDTO> list = openBatchCallListReq.getList();
        try {
            List<ColOutsourceTaskMock> colOutsourceTaskMockList
                    = list
                    .stream()
                    .map(item -> {
                        ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                        colOutsourceTaskMock.setAcctUid(item.getAudioRecordCode());
                        colOutsourceTaskMock.setSourceId("MASHANG");
                        colOutsourceTaskMock.setType("new");
                        colOutsourceTaskMock.setUploadJson(JSON.toJSONString(item));
                        colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                        return colOutsourceTaskMock;
                    })
                    .collect(Collectors.toList());
            colMockService.saveMockData(colOutsourceTaskMockList);
        } catch (Exception e) {
            log.warn("插入mashang mock数据异常：", e);
        }
    }

    /**
     *
     *  鲲鲤推送请求
     *
     * @param importCaseReq
     * @return
     */
    @RequestMapping(value = "/kunli", method = RequestMethod.POST)
    public void kunliPush(@RequestBody ImportCaseBaseInfoReq importCaseReq) {
        List<ImportCaseBaseInfoReq.CaseBaseInfoVo> caseBaseInfoList = importCaseReq.getCaseBaseInfoList();
        try {
            List<ColOutsourceTaskMock> colOutsourceTaskMockList
                    = caseBaseInfoList
                    .stream()
                    .map(item -> {
                        ColOutsourceTaskMock colOutsourceTaskMock = new ColOutsourceTaskMock();
                        colOutsourceTaskMock.setAcctUid(item.getACaseId());
                        colOutsourceTaskMock.setSourceId("KUNLI");
                        colOutsourceTaskMock.setType("new");
                        colOutsourceTaskMock.setUploadJson(JSON.toJSONString(item));
                        colOutsourceTaskMock.setEnterNumDate(Long.parseLong(DateUtils.convert2Str(new Date())));
                        return colOutsourceTaskMock;
                    })
                    .collect(Collectors.toList());
            colMockService.saveMockData(colOutsourceTaskMockList);
        } catch (Exception e) {
            log.warn("插入kunli mock数据异常：", e);
        }
    }

}
