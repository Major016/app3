package cn.fintecher.fplms.service.utils;

import com.alibaba.excel.metadata.Head;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class HeadStyleWriteHandlerTest {
    @Mock
    ArrayBlockingQueue<ComplexHeadStyles> headStylesQueue;
    @Mock
    Workbook workbook;
    @InjectMocks
    HeadStyleWriteHandler headStyleWriteHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInitCellStyle() throws Exception {
        headStyleWriteHandler.initCellStyle(null);
    }

    @Test
    public void testSetContentCellStyle() throws Exception {
        headStyleWriteHandler.setContentCellStyle(null, new Head(Integer.valueOf(0), "fieldName", Arrays.<String>asList("headNameList"), Boolean.TRUE, Boolean.TRUE), Integer.valueOf(0));
    }

    @Test
    public void testUniqueValue() throws Exception {
        String result = headStyleWriteHandler.uniqueValue();
    }

    @Test
    public void testBeforeWorkbookCreate() throws Exception {
        headStyleWriteHandler.beforeWorkbookCreate();
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme