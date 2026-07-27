//package cn.caijiajia.aresplus;
//
//import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
//import cn.caijiajia.aresplus.application.repository.user.UserSchedulingRepository;
//import cn.caijiajia.aresplus.domain.bo.personmgm.PlcUserSchedulingWithUserName;
//import okhttp3.Call;
//import okhttp3.OkHttpClient;
//import okhttp3.Request;
//import okhttp3.Response;
//import org.apache.commons.io.IOUtils;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
//import javax.annotation.Resource;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.OutputStream;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.Map;
//
//@SpringBootTest(classes = AresplusApplication.class)
//@RunWith(SpringJUnit4ClassRunner.class)
//public class FindSchedulingTest {
//
//    @Resource
//    private UserSchedulingRepository userSchedulingRepository;
//
//    @Resource
//    private DepartmentRepository departmentRepository;
//
//    @Test
//    public void testFind(){
//        ArrayList<String> objects = new ArrayList<>();
//        objects.add("TST001");
//        objects.add("yiji");
//        Map<String, List<PlcUserSchedulingWithUserName>> scheduling = userSchedulingRepository.findSchedulingByNamesInRange(objects, new Date(), new Date());
//    }
//
//    @Test
//    public void queryRootDepartment(){
//        String departments = departmentRepository.queryAllRootDepartments(210L);
//        System.out.println(departments);
//    }
//
//    @Test
//    public void queryFileUrl(){
//        String url = "https://lattebank-aresplus-sit.oss-cn-beijing.aliyuncs.com/excel/upload/20230607e8eee08c-021e-40fa-b81a-bd9e3e966f49.xlsx?OSSAccessKeyId=STS.NU4uv1uZwtWovYNwtfv4mBc7R&Expires=1686302905&Signature=h9T8umU1%2FiyPagvlXX4yz2vgRco%3D&security-token=CAIShQJ1q6Ft5B2yfSjIr5aBPsyFmIVWw5WEdH%2F%2Fk3QzertBraacsDz2IH1Kf3JgCOwftv80nWtV6f0flrZ6U4dfQkjJKNd99YhQ6hjkOtSR5ZbkvOZY19j8STPIU8h7WVwzOreXdsjUX9vwQXKm%2F3YB7NmXXDGmWEPfQv%2FtoJV7b9MRcxClZD5dfrl%2FLRdjr8loXhm4d4zaUHjQj3HXEVBjtydllGp78t7f%2BMCH7QfEh1CIoY185aaJe8H6P5QybcohCI3vg7crLZCsinAAt0J4k45tl7FB9Dv9udWQPkJc%2BR3uMZCPr4M0d18oOvFiQPUd96WjzqBi1fDejJjw0A1djEDl1qBupeoagAFZ8Cy686GCHshcc%2F9rp99VKdxYPx%2BbC10ayEIId1alpJb0V2RsGRrm3QCM0hwO%2Fa2rNx30rlRvHnQHMNxLwggkfH9wY3jDJmbXxtfOvCj6i7y5wkRVRtLEkA8HwcWsgS0HC%2BMO%2FLAM7YRWAzavvREFcFI8BBvBFn4JY9TYfeDZXg%3D%3D";
//        OkHttpClient client = new OkHttpClient();
//
//        Request req = new Request.Builder()
//                .url(url)
//                .build();
//
//        Call call = client.newCall(req);
//        Response response;
//        try {
//            response = call.execute();
//            System.out.println();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//
//    }
//}
