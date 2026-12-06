package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.StringType;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;

public record OpenRFileStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = exp.eval(state.getSymTable(), state.getHeap());
        if (!val.getType().equals(new StringType())) {
            throw new StatementException("openRFile: expression " + exp + " is not a string");
        }
        String fileName = ((StringValue) val).val();
        var fileTable = state.getFileTable();
        if (fileTable.isDefined(fileName)) {
            throw new StatementException("openRFile: file '" + fileName + "' is already open");
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(fileName));
            fileTable.put(fileName, reader);
        } catch (IOException e) {
            throw new StatementException("openRFile: cannot open '" + fileName + "': " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "openRFile(" + exp + ")";
    }
}