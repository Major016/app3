package cn.fintecher.fplms.service.job;

import cn.fintecher.fplms.service.repository.MsgNoticePushRepository;
import cn.fintecher.fplms.service.repository.MsgNoticeRepository;
import cn.fintecher.fplms.service.service.MsgNoticeService;
import cn.fintecher.fplms.service.service.WebSocketService;
import junit.framework.TestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * MsgNoticeJobTest
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class MsgNoticeJobTest extends TestCase {
    @Mock
    private MsgNoticeRepository msgNoticeRepository;
    @Mock
    private WebSocketService webSocketService;
    @Mock
    private MsgNoticePushRepository msgNoticePushRepository;
    @InjectMocks
    private MsgNoticeJob msgNoticeJob;
    @Mock
    private MsgNoticeService msgNoticeService;

    @Test
    public void testExecute() {
        msgNoticeJob.execute("");
    }
}