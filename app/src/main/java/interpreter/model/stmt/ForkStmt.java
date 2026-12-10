package interpreter.model.stmt;

import interpreter.model.PrgState;
import interpreter.model.adt.MyStack;

import java.util.Optional;

public record ForkStmt(IStmt stmt) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) {
        //creates a new prgState child with a new stack
        //and a copy of the sym table
        PrgState child = new PrgState(
                new MyStack<>(),
                state.getSymTable().copy(),
                state.getOut(),
                state.getFileTable(),
                state.getHeap(),
                stmt
        );
        return Optional.of(child);
    }

    @Override
    public String toString() {
        return "fork(" + stmt + ")";
    }
}