package cn.fintecher.fplms.service.utils;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import org.junit.Before;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.File;
import java.io.IOException;
@RunWith(MockitoJUnitRunner.class)
public class Zip4jUtilTest {


    private File testFile;
    private String zipFilePath = "testZipFile.zip";
    private String password = "password";

    @Before
    public void setUp() throws IOException {
        testFile = File.createTempFile("testFile", ".txt");
    }



    @Test
    public void testZipFileWithPasswordWhenFileExistsThenZipFileCreated() throws ZipException {
        // Arrange
        String filePath = testFile.getAbsolutePath();

        // Act
        Zip4jUtil.zipFileWithPassword(filePath, zipFilePath, password);

        // Assert
        ZipFile zipFile = new ZipFile(zipFilePath, password.toCharArray());
    }


}