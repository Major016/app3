package cn.caijiajia.collectionengine.move;

import cn.caijiajia.collectionengine.entity.Collector;
import cn.caijiajia.collectionengine.entity.ShiftAssignment;
import cn.caijiajia.collectionengine.entity.ShiftTable;
import org.optaplanner.core.api.score.director.ScoreDirector;

public class ShiftAssignmentMoveHelper {
    private ShiftAssignmentMoveHelper() {
    }
    
    public static void moveCollector(ScoreDirector<ShiftTable> scoreDirector, ShiftAssignment assignment, Collector collector) {
        scoreDirector.beforeVariableChanged(assignment, "collector");
        assignment.setCollector(collector);
        scoreDirector.afterVariableChanged(assignment, "collector");
    }
}
