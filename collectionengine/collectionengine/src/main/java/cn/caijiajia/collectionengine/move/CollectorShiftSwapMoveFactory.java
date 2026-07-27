package cn.caijiajia.collectionengine.move;

import cn.caijiajia.collectionengine.entity.ShiftAssignment;
import cn.caijiajia.collectionengine.entity.ShiftTable;
import org.optaplanner.core.impl.heuristic.move.Move;
import org.optaplanner.core.impl.heuristic.selector.move.factory.MoveListFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class CollectorShiftSwapMoveFactory implements MoveListFactory<ShiftTable> {
    @Override
    public List<? extends Move<ShiftTable>> createMoveList(ShiftTable shiftTable) {
        List<CollectorShiftSwapMove> moveList = new ArrayList<>();
        List<ShiftAssignment> shiftAssignmentList = shiftTable.getShiftAssignmentList();
        int i =0;
        for (ListIterator<ShiftAssignment> leftIter = shiftAssignmentList.listIterator(); leftIter.hasNext();) {
            ShiftAssignment left = leftIter.next();
            ListIterator<ShiftAssignment> rightIter = shiftAssignmentList.listIterator(leftIter.nextIndex());
            while (rightIter.hasNext()) {
                rightIter.next();
                ShiftAssignment right = leftIter.next();
                // 1.两边是同一人则没必要交换；
                // 2.两人状态一样而且是同一天（都是假或上班）没必要交换
                if (left.getCollector() == right.getCollector()
                        || (left.getStatus() == right.getStatus() && left.getShift().getScheduleDate().equals(right.getShift().getScheduleDate()))) {
                    // 不做交换
                } else {
                    moveList.add(new CollectorShiftSwapMove(left, right));
                }
            }
        }
        
        return moveList;
    }

}
