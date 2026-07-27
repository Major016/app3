package cn.fintecher.fplms.service.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.utils.Snowflake;
import cn.fintecher.fplms.entity.common.UploadLocalFile;
import cn.fintecher.fplms.service.repository.UploadLocalFileRepository;
import org.apache.commons.io.input.BrokenInputStream;
import org.apache.commons.io.input.NullInputStream;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UploadFileServiceTest {

    @Mock
    private UploadLocalFileRepository mockUploadLocalFileRepository;
    @Mock
    private Snowflake mockSnowflake;
    @Mock
    private OssService mockOssService;

    @InjectMocks
    private UploadFileService uploadFileServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(uploadFileServiceUnderTest, "fileDir", "filePath");
        ReflectionTestUtils.setField(uploadFileServiceUnderTest, "baseUrl", "baseUrl");
        ReflectionTestUtils.setField(uploadFileServiceUnderTest, "bucketName", "bucketName");
    }

    @Test
    public void testFindOne() {
        // Setup
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        // Configure UploadLocalFileRepository.findById(...).
        final UploadLocalFile uploadLocalFile1 = new UploadLocalFile();
        uploadLocalFile1.setId(0L);
        uploadLocalFile1.setFileName("fileName");
        uploadLocalFile1.setOriginalName("fileName");
        uploadLocalFile1.setExtensionName("extensionName");
        uploadLocalFile1.setUrl("url");
        uploadLocalFile1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<UploadLocalFile> uploadLocalFile = Optional.of(uploadLocalFile1);
        when(mockUploadLocalFileRepository.findById(0L)).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.findOne(0L);


    }

    @Test(expected = NoSuchElementException.class)
    public void testFindOne_UploadLocalFileRepositoryReturnsAbsent() {
        // Setup
        when(mockUploadLocalFileRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        uploadFileServiceUnderTest.findOne(0L);
    }

    @Test
    public void testFindAllByIds() {
        // Setup
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        final List<UploadFile> expectedResult = Arrays.asList(uploadFile);

        // Configure UploadLocalFileRepository.findAllById(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UploadLocalFile> uploadLocalFiles = Arrays.asList(uploadLocalFile);
        when(mockUploadLocalFileRepository.findAllById(anyList())).thenReturn(uploadLocalFiles);

        // Run the test
        final List<UploadFile> result = uploadFileServiceUnderTest.findAllByIds("1,2,3");

    }

    @Test
    public void testFindAllByIds_UploadLocalFileRepositoryReturnsNoItems() {
        // Setup
        when(mockUploadLocalFileRepository.findAllById(anyList())).thenReturn(Collections.emptyList());

        // Run the test
        final List<UploadFile> result = uploadFileServiceUnderTest.findAllByIds("1,2");

    }

    @Test
    public void testFindOneFileById() {
        // Setup
        final File expectedResult = new File("filename.txt");

        // Configure UploadLocalFileRepository.findById(...).
        final UploadLocalFile uploadLocalFile1 = new UploadLocalFile();
        uploadLocalFile1.setId(0L);
        uploadLocalFile1.setFileName("fileName");
        uploadLocalFile1.setOriginalName("fileName");
        uploadLocalFile1.setExtensionName("extensionName");
        uploadLocalFile1.setUrl("url");
        uploadLocalFile1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<UploadLocalFile> uploadLocalFile = Optional.of(uploadLocalFile1);
        when(mockUploadLocalFileRepository.findById(anyLong())).thenReturn(uploadLocalFile);

        // Run the test
        final File result = uploadFileServiceUnderTest.findOneFileById(0L);

    }

    @Test(expected = NoSuchElementException.class)
    public void testFindOneFileById_UploadLocalFileRepositoryReturnsAbsent() {
        // Setup
        when(mockUploadLocalFileRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Run the test
        uploadFileServiceUnderTest.findOneFileById(0L);
    }

    @Test
    public void testFileUpload1() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.fileUpload(file);

    }

    @Test
    public void testFileUploadOss() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        MockMultipartFile mockFile = new MockMultipartFile(
                "file", // 参数名，对应前端上传时form表单中的name属性
                "test.jpg", // 文件名
                "image/jpeg", // 内容类型，例如图片则为'image/jpeg'
                "This is the content of the file".getBytes() // 文件内容，这里以字节数组形式给出
        );
        when(mockOssService.uploadFile(anyString(), anyString(), any(File.class))).thenReturn(false);

        // Run the test
        final Boolean result = uploadFileServiceUnderTest.fileUploadOss(mockFile);

    }

    @Test
    public void testDownOss() throws Exception {
        // Setup
        // Configure OssService.downloadFile(...).
        final InputStream spyInputStream = spy(new ByteArrayInputStream("content".getBytes()));
        when(mockOssService.downloadFile(anyString(), anyString())).thenReturn(spyInputStream);

        // Run the test
        final InputStream result = uploadFileServiceUnderTest.downOss("fileName");

    }


    @Test
    public void testDownOss_OssServiceReturnsBrokenIo() throws Exception {
        // Setup
        // Configure OssService.downloadFile(...).
        final InputStream spyInputStream = spy(new BrokenInputStream());
//        when(mockOssService.downloadFile("bucketName", "s1")).thenReturn(spyInputStream);

        // Run the test
        final InputStream result = uploadFileServiceUnderTest.downOss("fileName");

    }

    @Test
    public void testFileUploadName1() throws Exception {
        // Setup
        MockMultipartFile file = new MockMultipartFile(
                "file", // 参数名，对应前端上传时form表单中的name属性
                "test.jpg", // 文件名
                "image/jpeg", // 内容类型，例如图片则为'image/jpeg'
                "This is the content of the file".getBytes() // 文件内容，这里以字节数组形式给出
        );

        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName.txt");
        expectedResult.setExtensionName("extensionName.txt");
        expectedResult.setUrl("url");

        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName.txt");
        uploadLocalFile.setOriginalName("fileName.txt");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.fileUploadName(file);

    }

    @Test
    public void testFileUpload2() throws Exception {
        // Setup
        final InputStream inputStream = new ByteArrayInputStream("content".getBytes());
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.fileUpload(inputStream, "fileName.txt");

    }

    @Test
    public void testFileUpload2_EmptyInputStream() throws Exception {
        // Setup
        final InputStream inputStream = new NullInputStream(0L);
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.fileUpload(inputStream, "fileName");

    }

    @Test(expected = Exception.class)
    public void testFileUpload2_BrokenInputStream() throws Exception {
        // Setup
        final InputStream inputStream = new BrokenInputStream();
        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockUploadLocalFileRepository.save(s)).thenReturn(uploadLocalFile);

        // Run the test
        uploadFileServiceUnderTest.fileUpload(inputStream, "fileName");
    }

    @Test
    public void testFileUploadName2() throws Exception {
        // Setup
        final InputStream inputStream = new ByteArrayInputStream("content".getBytes());
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.fileUploadName(inputStream, "fileName.txt");

    }

    @Test
    public void testFileUploadName2_EmptyInputStream() throws Exception {
        // Setup
        final InputStream inputStream = new NullInputStream(0L);
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.fileUploadName(inputStream, "fileName.txt");

    }

    @Test(expected = Exception.class)
    public void testFileUploadName2_BrokenInputStream() throws Exception {
        // Setup
        final InputStream inputStream = new BrokenInputStream();
        when(mockSnowflake.next()).thenReturn(0L);

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockUploadLocalFileRepository.save(s)).thenReturn(uploadLocalFile);

        // Run the test
        uploadFileServiceUnderTest.fileUploadName(inputStream, "fileName");
    }

    @Test
    public void testSaveUploadFile() throws Exception {
        // Setup
        final UploadFile expectedResult = new UploadFile();
        expectedResult.setId(0L);
        expectedResult.setFileName("fileName");
        expectedResult.setOriginalName("originalName");
        expectedResult.setExtensionName("extensionName");
        expectedResult.setUrl("url");

        // Configure UploadLocalFileRepository.save(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final UploadLocalFile s = new UploadLocalFile();
        s.setId(0L);
        s.setFileName("fileName");
        s.setOriginalName("fileName");
        s.setExtensionName("extensionName");
        s.setUrl("url");
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockUploadLocalFileRepository.save(any(UploadLocalFile.class))).thenReturn(uploadLocalFile);

        // Run the test
        final UploadFile result = uploadFileServiceUnderTest.saveUploadFile(0L, "fileName", "fileName",
                "extensionName");

    }

    @Test
    public void testDeleteAllByIds() {
        // Setup
        // Configure UploadLocalFileRepository.findAllById(...).
        final UploadLocalFile uploadLocalFile = new UploadLocalFile();
        uploadLocalFile.setId(0L);
        uploadLocalFile.setFileName("fileName");
        uploadLocalFile.setOriginalName("fileName");
        uploadLocalFile.setExtensionName("extensionName");
        uploadLocalFile.setUrl("url");
        uploadLocalFile.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UploadLocalFile> uploadLocalFiles = Arrays.asList(uploadLocalFile);
        when(mockUploadLocalFileRepository.findAllById(Arrays.asList(0L))).thenReturn(uploadLocalFiles);

        // Run the test
        uploadFileServiceUnderTest.deleteAllByIds(Arrays.asList(0L));


    }

    @Test
    public void testDeleteAllByIds_UploadLocalFileRepositoryFindAllByIdReturnsNoItems() {
        // Setup
        when(mockUploadLocalFileRepository.findAllById(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        uploadFileServiceUnderTest.deleteAllByIds(Arrays.asList(0L));


    }

    @Test
    public void testDeleteById() {
        // Setup
        // Configure UploadLocalFileRepository.findById(...).
        final UploadLocalFile uploadLocalFile1 = new UploadLocalFile();
        uploadLocalFile1.setId(0L);
        uploadLocalFile1.setFileName("fileName");
        uploadLocalFile1.setOriginalName("fileName");
        uploadLocalFile1.setExtensionName("extensionName");
        uploadLocalFile1.setUrl("url");
        uploadLocalFile1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<UploadLocalFile> uploadLocalFile = Optional.of(uploadLocalFile1);
        when(mockUploadLocalFileRepository.findById(0L)).thenReturn(uploadLocalFile);

        // Run the test
        uploadFileServiceUnderTest.deleteById(0L);


    }

    @Test
    public void testDeleteById_UploadLocalFileRepositoryFindByIdReturnsAbsent() {
        // Setup
        when(mockUploadLocalFileRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        uploadFileServiceUnderTest.deleteById(0L);

    }

    @Test
    public void testGetFileStreamById() {
        // Setup
        final MockHttpServletResponse response = new MockHttpServletResponse();

        // Configure UploadLocalFileRepository.findById(...).
        final UploadLocalFile uploadLocalFile1 = new UploadLocalFile();
        uploadLocalFile1.setId(0L);
        uploadLocalFile1.setFileName("fileName");
        uploadLocalFile1.setOriginalName("fileName");
        uploadLocalFile1.setExtensionName("extensionName");
        uploadLocalFile1.setUrl("url");
        uploadLocalFile1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Optional<UploadLocalFile> uploadLocalFile = Optional.of(uploadLocalFile1);
        when(mockUploadLocalFileRepository.findById(0L)).thenReturn(uploadLocalFile);

        // Run the test
        uploadFileServiceUnderTest.getFileStreamById(0L, response);

        // Verify the results
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetFileStreamById_UploadLocalFileRepositoryReturnsAbsent() {
        // Setup
        final MockHttpServletResponse response = new MockHttpServletResponse();
        when(mockUploadLocalFileRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        uploadFileServiceUnderTest.getFileStreamById(0L, response);
    }

    @Test
    public void testDownLoad() throws Exception {
        // Setup
        final MockHttpServletResponse response = new MockHttpServletResponse();

        // Configure OssService.downloadFile(...).
        final InputStream spyInputStream = spy(new ByteArrayInputStream("content".getBytes()));
        when(mockOssService.downloadFile(anyString(), anyString())).thenReturn(spyInputStream);

        // Run the test
        uploadFileServiceUnderTest.downLoad("fileName.txt", response);

    }


}
