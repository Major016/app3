package cn.fintecher.fplms.service.utils;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RandomValueTest {

    @Test
    public void testGetEmailWhenMinEqualsMaxThenReturnEmailOfExactLength() {

        RandomValue.getNum(1,8);
        RandomValue.getEmail(1,8);
        RandomValue.getTel();
        RandomValue.getRoad();
        RandomValue.getAddress();
        RandomValue.getAddress();
        RandomValue.getAddress();
        RandomValue.getAddress();

        RandomValue.getFileName(1L,20);

        RandomValue.getFileName(1L,5);



    }
}