package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrentControllerTest {

    private PrgState runProgram(IStmt stmt, String logName) throws MyException, InterruptedException {
        Path logPath = Path.of("build/test-logs", logName);
        try {
            Files.createDirectories(logPath.getParent());
            Files.deleteIfExists(logPath);
        } catch (Exception ignored) {
        }
        PrgState prg = PrgState.of(stmt);
        IRepository repo = new Repository(prg, logPath.toString());
        new Controller(repo, false).allStep();
        return prg;
    }

    @Test
    void removeCompletedPrgFiltersFinishedThreads() throws MyException {
        PrgState finished = PrgState.of(new NopStmt());
        finished.oneStep();
        PrgState running = PrgState.of(new NopStmt());

        IRepository repo = new Repository(running, "build/test-logs/dummy.log");
        Controller controller = new Controller(repo, false);

        List<PrgState> remaining = controller.removeCompletedPrg(List.of(finished, running));
        assertEquals(1, remaining.size());
        assertSame(running, remaining.getFirst());
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildSymTable() throws MyException, InterruptedException {
        // Parent declares Ref int a; fork(new(a, 99)) -> 'a' only points to heap in child
        IStmt program = new interpreter.model.stmt.CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new ForkStmt(new NewStmt("a", new ValueExp(new IntValue(99))))
        );

        PrgState main = runProgram(program, "gc-child-root.log");
        assertEquals(Map.of(1, new IntValue(99)), main.getHeap().getContent());
    }

    @Test
    void ex11ProducesExpectedHeapAndOutputMultiset() throws MyException, InterruptedException {
        PrgState main = runProgram(Examples.ex11, "test-ex11.log");

        assertEquals(Map.of(1, new IntValue(30)), main.getHeap().getContent());
        assertEquals(new IntValue(10), main.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), main.getSymTable().lookup("a"));

        // Order of prints between parent (10, 30) and child (32, 30) may vary across rounds
        List<IValue> out = main.getOut().toList();
        assertEquals(4, out.size());

        Map<IValue, Integer> freq = new HashMap<>();
        for (IValue val : out) {
            freq.merge(val, 1, Integer::sum);
        }
        assertEquals(1, freq.get(new IntValue(10)));
        assertEquals(1, freq.get(new IntValue(32)));
        assertEquals(2, freq.get(new IntValue(30)));
    }
}