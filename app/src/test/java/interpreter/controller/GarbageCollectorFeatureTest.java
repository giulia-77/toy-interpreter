package interpreter.controller;

import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GarbageCollectorFeatureTest {
//simuleaza o adresa inaccesibila, iar alta adresa este referentiata prin heap
    @Test
    void removesUnreachableAndKeepsTransitivelyReachableLocations() {
        List<IValue> symTable = List.of(
                new RefValue(3, new IntType()),
                new RefValue(2, new RefType(new IntType()))
        );
        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(20),
                2, new RefValue(1, new IntType()),
                3, new IntValue(30),
                4, new IntValue(7)
        );

        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(symTable);
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);

        assertEquals(Set.of(1, 2, 3), kept.keySet());
    }
    @Test
    void keepsLocationReachableOnlyFromChildSymTable() {
        List<IValue> parentSymTableValues = List.of(
                new IntValue(10)
        );
        List<IValue> childSymTableValues = List.of(
                new RefValue(2, new IntType())
        );
        Map<Integer, IValue> heap = Map.of(
                1, new IntValue(99), // neaccesibila din niciun SymTable
                2, new IntValue(42)  // accesibila doar din SymTable-ul copilului
        );

        List<IValue> allSymTableValues = java.util.stream.Stream.of(parentSymTableValues, childSymTableValues)
                .flatMap(List::stream)
                .toList();

        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(allSymTableValues);
        Map<Integer, IValue> kept = GarbageCollector.safeGarbageCollector(roots, heap);

        assertEquals(Map.of(2, new IntValue(42)), kept);
    }
}