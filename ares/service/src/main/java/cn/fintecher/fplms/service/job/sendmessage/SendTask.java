package cn.fintecher.fplms.service.job.sendmessage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

@Service
public class SendTask {
    @Autowired
    private MessageTemplateSendJob messageTemplateSendJob;
    //进行初始化
    private static ThreadPoolTaskScheduler threadPoolTaskScheduler = new ThreadPoolTaskScheduler();
    //存储定时任务编号及任务
    private static Map<String,ScheduledFuture<?>> map = new HashMap<>();
    //使用静态代码块来初始化ThreadPoolTaskScheduler
    static {
        threadPoolTaskScheduler.initialize();
    }
    //开启定时任务的方法
    public void startCron(String tNo) {
        if(map.get(tNo)!=null){
            return;
        }
        //通过使用它的方法来对任务进行开启和关闭，使用Cron表达式，表示时间间隔并重复执行
        ScheduledFuture<?> future = threadPoolTaskScheduler.schedule(new MyRunnable(tNo,messageTemplateSendJob), new CronTrigger("0 */1 * * * ?"));
        map.put(tNo, future);
    }

    //停关闭定时任务
    public void closeCron(ScheduledFuture<?> future) {
        if (future != null) {
            future.cancel(true);
        }
    }

    //定时任务线程
    private static class MyRunnable implements Runnable {
        private String tNo;
        MessageTemplateSendJob messageTemplateSendJob;
        public MyRunnable(String tNo,MessageTemplateSendJob messageTemplateSendJob) {
            this.tNo = tNo;
            this.messageTemplateSendJob=messageTemplateSendJob;
        }
        @Override
        public void run() {
            messageTemplateSendJob.createdMsg();
            messageTemplateSendJob.createLawyersLetter();
        }
    }
}
