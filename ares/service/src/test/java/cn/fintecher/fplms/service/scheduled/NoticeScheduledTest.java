package cn.fintecher.fplms.service.scheduled;

import cn.fintecher.fplms.common.utils.Constants;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.*;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class NoticeScheduledTest {
    @Mock
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;


    @InjectMocks
    private NoticeScheduled noticeScheduled;

    @Test
    public void testautoDeleteTags(){
        Map<Object, Object> map = new HashMap<>();
        map.put("1","2");
        HashOperations hashOperations = new HashOperations() {
            @Override
            public Long delete(Object o, Object... objects) {
                return null;
            }

            @Override
            public Boolean hasKey(Object o, Object o2) {
                return null;
            }

            @Override
            public Object get(Object o, Object o2) {
                Map<Object, Object> map = new HashMap<>();
                map.put("1","2");
                return map;
            }

            @Override
            public List multiGet(Object o, Collection collection) {
                return null;
            }

            @Override
            public Long increment(Object o, Object o2, long l) {
                return null;
            }

            @Override
            public Double increment(Object o, Object o2, double v) {
                return null;
            }

            @Override
            public Set keys(Object o) {
                return null;
            }

            @Override
            public Long lengthOfValue(Object o, Object o2) {
                return null;
            }

            @Override
            public Long size(Object o) {
                return null;
            }

            @Override
            public void putAll(Object o, Map map) {

            }

            @Override
            public void put(Object o, Object o2, Object o3) {

            }

            @Override
            public Boolean putIfAbsent(Object o, Object o2, Object o3) {
                return null;
            }

            @Override
            public List values(Object o) {
                return null;
            }

            @Override
            public Map entries(Object o) {
                Map<Object, Object> map = new HashMap<>();
                map.put("1","2");
                return map;
            }

            @Override
            public Cursor<Map.Entry> scan(Object o, ScanOptions scanOptions) {
                return null;
            }

            @Override
            public RedisOperations getOperations() {
                return null;
            }
        };
        when(jacksonObjectRedisTemplate.opsForHash()).thenReturn(hashOperations);
        noticeScheduled.autoDeleteTags();
    }
}
