package cn.fintecher.fplms.service.service.casedistribute.allotv2.factory;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.service.service.casedistribute.allotv2.handler.AlgorithmAbstractHandler;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AlgorithmHandlerFactoryTest {

    @Mock
    private Map<String, AlgorithmAbstractHandler> handlerMap;

    @InjectMocks
    private AlgorithmHandlerFactory algorithmHandlerFactory;

    @Before
    public void setUp() {
    }

    @Test
    public void testGetHandlerMapWhenAlgorithmIsValidThenReturnsCorrectHandler() {
        // Arrange
        String validAlgorithm = AlgorithmHandlerEnum.NUM_AVG_SLICING_ALGORITHM_OUT.getAlgorithm();
        AlgorithmAbstractHandler expectedHandler = Mockito.mock(AlgorithmAbstractHandler.class);
        when(handlerMap.get(AlgorithmHandlerEnum.NUM_AVG_SLICING_ALGORITHM_OUT.getHandler())).thenReturn(expectedHandler);

        // Act
        AlgorithmAbstractHandler actualHandler = algorithmHandlerFactory.getHandlerMap(validAlgorithm);

        // Assert
        assertEquals(expectedHandler, actualHandler);
    }

    @Test(expected = CjjClientException.class)
    public void testGetHandlerMapWhenAlgorithmIsInvalidThenThrowsException() {
        // Arrange
        String invalidAlgorithm = "INVALID_ALGORITHM";

        // Act and Assert
        algorithmHandlerFactory.getHandlerMap(invalidAlgorithm);
    }
}