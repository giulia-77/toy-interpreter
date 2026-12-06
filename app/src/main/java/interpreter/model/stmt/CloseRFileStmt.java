package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.StringType;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record CloseRFileStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = exp.eval(state.getSymTable(), state.getHeap());
        if (!val.getType().equals(new StringType())) {
            throw new StatementException("closeRFile: expression " + exp + " is not a string");
        }
        String fileName = ((StringValue) val).val();
        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(fileName)) {
            throw new StatementException("closeRFile: file '" + fileName + "' is not open");
        }
        BufferedReader reader = fileTable.lookup(fileName);
        try {
            reader.close();
        } catch (IOException e) {
            throw new StatementException("closeRFile: error closing '" + fileName + "': " + e.getMessage());
        }
        fileTable.remove(fileName);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }
}