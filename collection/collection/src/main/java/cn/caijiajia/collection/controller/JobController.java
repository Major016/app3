package cn.caijiajia.collection.controller;

import cn.caijiajia.collection.job.batch.Data2AmqueJob;
import cn.caijiajia.collection.service.pipeline.PipelineTaskService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author changyong
 * @date 2019/3/25 | 上午11:19
 *
 * @Description:
 */
@RestController
@RequestMapping("/job")
public class JobController {

    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    PipelineTaskService pipelineTaskService;

    @RequestMapping(value = "/{job}", method = RequestMethod.GET)
    public String test(@PathVariable("job") String job,
                       @RequestParam("externalData") String externalData) {
        JobExecutor jobExecutor = (JobExecutor) applicationContext.getBean(job);
        jobExecutor.execute(externalData);
        return "job is run ok";
    }

    @Autowired
    Data2AmqueJob data2AmqueJob;
    @RequestMapping(value = "/testJob", method = RequestMethod.GET)
    public String test111(@RequestParam("externalData") String externalData) {
        externalData = "{\"batchType\":\"USER_LABEL\" ,\"handlerBeanName\":\"userLabelBatchHandler\"}";
        data2AmqueJob.execute(externalData);
        return "ok";

    }


    @RequestMapping(value = "/pipline/{serial}/reset", method = RequestMethod.GET)
    public String test(@PathVariable("serial") String serial) {
        pipelineTaskService.resetPipelineTask(serial);
        return "pipline reset ok";
    }


}
