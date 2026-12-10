package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.List;

public interface IRepository {
    //am modificat getCrtPrg()
    List<PrgState> getPrgList();
    void setPrgList(List<PrgState> prgList); //works with the children ArrayList<>...
    void logPrgStateExec(PrgState state) throws MyException;
}