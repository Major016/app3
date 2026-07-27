package cn.fintecher.fplms.service.service.casedistribute.allotv2.factory;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class AlgorithmHandlerEnumTest {

    @Test
    public void testGetAlgorithmWhenNumAvgSlicingAlgorithmOutThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUM_AVG_SLICING_ALGORITHM_OUT;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();

        // Assert
        assertEquals("NUM_AVG_SLICING_ALGORITHM_OUT", algorithm);
    }

    @Test
    public void testGetHandlerWhenNumAvgSlicingAlgorithmOutThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUM_AVG_SLICING_ALGORITHM_OUT;

        // Act
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("outSourceAverageSlicingHandler", handler);
    }

    @Test
    public void testGetAlgorithmWhenBalanceFactorAvgOutThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.BALANCE_FACTOR_AVG_OUT;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();

        // Assert
        assertEquals("BALANCE_FACTOR_AVG_OUT", algorithm);
    }

    @Test
    public void testGetHandlerWhenBalanceFactorAvgOutThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.BALANCE_FACTOR_AVG_OUT;

        // Act
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("outBalanceFactorAvgHandler", handler);
    }

    @Test
    public void testGetAlgorithmWhenNumberAverageSlicingAlgorithmForOutThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();

        // Assert
        assertEquals("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT", algorithm);
    }

    @Test
    public void testGetHandlerWhenNumberAverageSlicingAlgorithmForOutThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT;

        // Act
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("outSourceAverageSlicingHandler", handler);
    }

    @Test
    public void testGetAlgorithmWhenNumberAverageSlicingAlgorithmForTelThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();

        // Assert
        assertEquals("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL", algorithm);
    }

    @Test
    public void testGetHandlerWhenNumberAverageSlicingAlgorithmForTelThenReturnCorrectString() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL;

        // Act
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("telAverageSlicingHandler", handler);
    }

    @Test
    public void testAlgorithmHandlerEnumWhenNumAvgSlicingAlgorithmOutThenReturnCorrectAlgorithmAndHandler() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUM_AVG_SLICING_ALGORITHM_OUT;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("NUM_AVG_SLICING_ALGORITHM_OUT", algorithm);
        assertEquals("outSourceAverageSlicingHandler", handler);
    }

    @Test
    public void testAlgorithmHandlerEnumWhenBalanceFactorAvgOutThenReturnCorrectAlgorithmAndHandler() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.BALANCE_FACTOR_AVG_OUT;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("BALANCE_FACTOR_AVG_OUT", algorithm);
        assertEquals("outBalanceFactorAvgHandler", handler);
    }

    @Test
    public void testAlgorithmHandlerEnumWhenNumberAverageSlicingAlgorithmForOutThenReturnCorrectAlgorithmAndHandler() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_OUT", algorithm);
        assertEquals("outSourceAverageSlicingHandler", handler);
    }

    @Test
    public void testAlgorithmHandlerEnumWhenNumberAverageSlicingAlgorithmForTelThenReturnCorrectAlgorithmAndHandler() {
        // Arrange
        AlgorithmHandlerEnum algorithmHandlerEnum = AlgorithmHandlerEnum.NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL;

        // Act
        String algorithm = algorithmHandlerEnum.getAlgorithm();
        String handler = algorithmHandlerEnum.getHandler();

        // Assert
        assertEquals("NUMBER_AVERAGE_SLICING_ALGORITHM_FOR_TEL", algorithm);
        assertEquals("telAverageSlicingHandler", handler);
    }
}