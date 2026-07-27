package cn.fintecher.fplms.service.utils;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ComplexHeadStylesTest {

    @Test
    public void testConstructorWhenValidInputsThenCorrectValuesSet() {
        // Arrange
        Integer x = 5;
        Integer y = 10;
        Short indexColor = 15;

        // Act
        ComplexHeadStyles complexHeadStyles = new ComplexHeadStyles(x, y, indexColor);

        // Assert
        assertThat(complexHeadStyles.getX()).isEqualTo(x);
        assertThat(complexHeadStyles.getY()).isEqualTo(y);
        assertThat(complexHeadStyles.getIndexColor()).isEqualTo(indexColor);
    }

    @Test
    public void testSetGetXWhenValidInputThenCorrectValueRetrieved() {
        // Arrange
        Integer x = 5;
        ComplexHeadStyles complexHeadStyles = new ComplexHeadStyles(null, null, null);

        // Act
        complexHeadStyles.setX(x);

        // Assert
        assertThat(complexHeadStyles.getX()).isEqualTo(x);
    }

    @Test
    public void testSetGetYWhenValidInputThenCorrectValueRetrieved() {
        // Arrange
        Integer y = 10;
        ComplexHeadStyles complexHeadStyles = new ComplexHeadStyles(null, null, null);

        // Act
        complexHeadStyles.setY(y);

        // Assert
        assertThat(complexHeadStyles.getY()).isEqualTo(y);
    }

    @Test
    public void testSetGetIndexColorWhenValidInputThenCorrectValueRetrieved() {
        // Arrange
        Short indexColor = 15;
        ComplexHeadStyles complexHeadStyles = new ComplexHeadStyles(null, null, null);

        // Act
        complexHeadStyles.setIndexColor(indexColor);

        // Assert
        assertThat(complexHeadStyles.getIndexColor()).isEqualTo(indexColor);
    }
}