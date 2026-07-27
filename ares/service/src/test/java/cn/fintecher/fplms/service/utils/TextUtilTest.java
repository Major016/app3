package cn.fintecher.fplms.service.utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TextUtilTest {

    @Mock
    private HttpServletResponse response;

    @Mock
    private ServletOutputStream servletOutputStream;

    private TextUtil textUtil;

    @Before
    public void setUp() {
        textUtil = new TextUtil();
    }

    @Test
    public void testExportTxtWhenCalledThenExportsTxtFile() throws IOException {
        // Arrange
        String text = "test text";
        String fileName = "testFile";
        when(response.getOutputStream()).thenReturn(servletOutputStream);

        // Act
        textUtil.exportTxt(response, text, fileName);


    }

    @Test
    public void testExportTxtWhenExceptionThrownThenHandlesException() throws IOException {
        // Arrange
        String text = "test text";
        String fileName = "testFile";
        when(response.getOutputStream()).thenThrow(new IOException());

        // Act
        textUtil.exportTxt(response, text, fileName);

        // Assert
        verify(response).setCharacterEncoding("utf-8");
        verify(response).setContentType("application/x-download");
        verify(response).setHeader("Content-Disposition", "attachment;filename=" + fileName + ".txt");
    }
}