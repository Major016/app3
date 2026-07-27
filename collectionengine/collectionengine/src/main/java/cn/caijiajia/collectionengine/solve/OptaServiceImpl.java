package cn.caijiajia.collectionengine.solve;

import cn.caijiajia.collectionengine.entity.ShiftTable;
import org.optaplanner.core.api.solver.Solver;
import org.optaplanner.core.api.solver.SolverFactory;
import org.springframework.stereotype.Service;

@Service
public class OptaServiceImpl{
//        implements OptaService{
//    @Override
    public ShiftTable eval(ShiftTable shiftTable) {
        SolverFactory<ShiftTable> solverFactory = SolverFactory.createFromXmlResource("shift.xml");
        Solver<ShiftTable> solver = solverFactory.buildSolver();
        return solver.solve(shiftTable);
    }
}
