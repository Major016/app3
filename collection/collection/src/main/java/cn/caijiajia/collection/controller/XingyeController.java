package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.service.xingye.XingYeProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 用于接收avaya的回调文件
 * Created by xxx on 2016/12/26.
 */
@RestController
@RequestMapping(value = "/xingye")
public class XingyeController {

    @Autowired
    private XingYeProcessService xingYeProcessService;

    /**
     *
     * 下载兴业打包文件
     *
     * @param batchNo
     * @return
     */
    @RequestMapping(value = "/pack/{batchNo}", method = RequestMethod.GET)
    public void pack(@PathVariable String batchNo, HttpServletResponse response) throws IOException {
        xingYeProcessService.downloadByBatchNo(batchNo, response);
    }


}
