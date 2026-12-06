package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(varName)) {
            throw new StatementException("readFile: variable '" + varName + "' is not declared");
        }
        if (!symTable.lookup(varName).getType().equals(new IntType())) {
            throw new StatementException("readFile: variable '" + varName + "' is not an int");
        }
        IValue val = exp.eval(symTable, state.getHeap());
        if (!val.getType().equals(new StringType())) {
            throw new StatementException("readFile: expression " + exp + " is not a string");
        }
        String fileName = ((StringValue) val).val();
        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(fileName)) {
            throw new StatementException("readFile: file '" + fileName + "' is not open");
        }
        BufferedReader reader = fileTable.lookup(fileName);
        try {
            String line = reader.readLine();
            int readVal = (line == null || line.isBlank()) ? 0 : Integer.parseInt(line.trim());
            symTable.update(varName, new IntValue(readVal));
        } catch (IOException | NumberFormatException e) {
            throw new StatementException("readFile: error reading from '" + fileName + "': " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}