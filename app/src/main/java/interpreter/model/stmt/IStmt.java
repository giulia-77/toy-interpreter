package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

public interface IStmt {
    //toate instr intorc acum Optional.empty()
    Optional<PrgState> execute(PrgState state) throws MyException;
}