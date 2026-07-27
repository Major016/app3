package cn.caijiajia.collectionengine.move;

import cn.caijiajia.collectionengine.entity.Collector;
import cn.caijiajia.collectionengine.entity.ShiftAssignment;
import cn.caijiajia.collectionengine.entity.ShiftStatus;
import cn.caijiajia.collectionengine.entity.ShiftTable;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.optaplanner.core.api.score.director.ScoreDirector;
import org.optaplanner.core.impl.heuristic.move.AbstractMove;

import java.text.SimpleDateFormat;
import java.util.Collection;

public class CollectorShiftSwapMove extends AbstractMove<ShiftTable> {
    private final ShiftAssignment left;
    private final ShiftAssignment right;

    public CollectorShiftSwapMove(ShiftAssignment left, ShiftAssignment right) {
        this.left = left;
        this.right = right;
    }

    @Override
    protected AbstractMove<ShiftTable> createUndoMove(ScoreDirector<ShiftTable> scoreDirector) {
        return new CollectorShiftSwapMove(right, left);
    }

    @Override
    protected void doMoveOnGenuineVariables(ScoreDirector<ShiftTable> scoreDirector) {
        Collector oldLeftCollector = left.getCollector();
        Collector oldRightCollector = right.getCollector();
        ShiftAssignmentMoveHelper.moveCollector(scoreDirector, left, oldRightCollector);
        ShiftAssignmentMoveHelper.moveCollector(scoreDirector, right, oldLeftCollector);
    }

    @Override
    public boolean isMoveDoable(ScoreDirector<ShiftTable> scoreDirector) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        if(right.getShift().getShiftAssignments().containsKey(sdf.format(right.getShift().getScheduleDate())+"|"+left.getCollector().getName()+"|"+ ShiftStatus.WORK)
//            || left.getShift().getShiftAssignments().containsKey(sdf.format(left.getShift().getScheduleDate())+"|"+right.getCollector().getName()+"|"+ ShiftStatus.WORK)){
//            return false;
//        }
        if(right.getShift().getScheduleDate().equals(left.getShift().getScheduleDate()) && !right.getCollector().getName().equals(left.getCollector().getName())
            && !right.getStatus().equals(left.getStatus())){
            return true;
        }
        /*


        不同的人在同一天状态不一样的才调
         */
        return false;
    }

    @Override
    public Collection<?> getPlanningValues() {
        return super.getPlanningValues();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        } else if (this.getClass() == o.getClass()) {
            CollectorShiftSwapMove other = (CollectorShiftSwapMove) o;
            return new EqualsBuilder()
                    .append(left, other.left)
                    .append(right, other.right)
                    .isEquals();
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder().append(left).append(right).toHashCode();
    }
}
