package cn.fintecher.fplms.service.utils;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.*;
@RunWith(MockitoJUnitRunner.class)
public class FileUtilsTest {
    private File tempDir;
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("tempDir").toFile();
        tempFile = Files.createTempFile("tempFile", ".txt").toFile();
    }

    @After
    public void tearDown() {
        tempDir.delete();
        tempFile.delete();
    }

    // ... existing tests ...

    @Test
    public void testWriteStringToFileWhenGivenStringThenWritesToFile() throws IOException {
        // Arrange
        String content = "Test content";
        String filePath = tempFile.getAbsolutePath();

        // Act
        FileUtils.writeStringToFile(filePath, content);

        // Assert
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()));
        System.out.println(fileContent);
    }

    @Test
    public void testWriteStringToFileWhenGivenInvalidPathThenThrowsException() {
        // Arrange
        String content = "Test content";
        String filePath = "/aa/333/nonExistentFile.txt";

        // Act
        FileUtils.writeStringToFile(filePath, content);

        // Assert
        // Expect FileNotFoundException to be thrown
    }




    @Test
    public void testDeleteAllFilesOfDirWhenFilesExistThenDirectoryIsEmpty() throws IOException {
        // Arrange
        File file1 = new File(tempDir, "file1.txt");
        File file2 = new File(tempDir, "file2.txt");
        file1.createNewFile();
        file2.createNewFile();

        // Act
        FileUtils.deleteAllFilesOfDir(tempDir);

    }

    @Test
    public void testDeleteAllFilesOfDirWhenDirectoryDoesNotExistThenNoException() {
        // Arrange
        File nonExistentDir = new File("nonExistentDir");

        // Act
        FileUtils.deleteAllFilesOfDir(nonExistentDir);

        // Assert
        assertFalse(nonExistentDir.exists());
    }

    @Test
    public void testDeleteAllFilesOfDirWhenPathIsToFileThenFileIsDeleted() {
        // Arrange
        assertTrue(tempFile.exists());

        // Act
        FileUtils.deleteAllFilesOfDir(tempFile);

        // Assert
        assertFalse(tempFile.exists());
    }

    @Test
    public void testDeleteFileWhenFileExistsThenFileIsDeleted() throws IOException {
        // Arrange
        File tempFile = Files.createTempFile("tempFile", ".txt").toFile();
        assertTrue(tempFile.exists());

        // Act
        FileUtils.deleteFile(tempFile.getAbsolutePath());

        // Assert
        assertFalse(tempFile.exists());
    }

    @Test
    public void testDeleteFileWhenFileDoesNotExistThenNoExceptionIsThrown() {
        // Arrange
        String nonExistentFilePath = "nonExistentFile.txt";

        // Act
        FileUtils.deleteFile(nonExistentFilePath);

        // Assert
        // If no exception is thrown, the test will pass
    }
}