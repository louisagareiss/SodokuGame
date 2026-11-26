package com.louisagareiss;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class Sodoku4x4Test {

    @Test
    public void newSodokuIsSolved() {
        assertTrue(new Sodoku4x4().solved());
    }

    @Test
    public void clearRandomFieldsLeavesExactlyThatManyZeros() {
        Sodoku4x4 sodoku = new Sodoku4x4();
        sodoku.clearRandomFields(15);
        int zeros = 0;
        for (int v : sodoku.toArray()) if (v == 0) zeros++;
        assertEquals(15, zeros);
        assertFalse(sodoku.solved());
    }

    @Test
    public void trySetValueAcceptsOriginalAndRejectsConflicts() {
        Sodoku4x4 sodoku = new Sodoku4x4();
        int original = sodoku.getValue(0, 0);
        sodoku.clearValue(0, 0);
        int conflicting = sodoku.getValue(0, 1); // gleiche Zeile
        assertFalse(sodoku.trySetValue(0, 0, conflicting));
        assertEquals(0, sodoku.getValue(0, 0));
        assertTrue(sodoku.trySetValue(0, 0, original));
        assertEquals(original, sodoku.getValue(0, 0));
        assertTrue(sodoku.solved());
    }

    @Test
    public void trySetValueIgnoresTheFieldsOwnValue() {
        Sodoku4x4 sodoku = new Sodoku4x4();
        assertTrue(sodoku.trySetValue(2, 3, sodoku.getValue(2, 3)));
    }
}
