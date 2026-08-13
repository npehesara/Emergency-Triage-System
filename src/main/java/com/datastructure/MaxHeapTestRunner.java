package com.datastructure;

import com.model.Patient;
import java.sql.Timestamp;
import java.util.List;

/**
 * Standalone test suite verifying the custom MaxHeap implementation.
 * Covers all 8 required assignment test conditions + tie-breaker logic.
 */
public class MaxHeapTestRunner {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  MAX-HEAP DATA STRUCTURE UNIT TESTS RUNNER     ");
        System.out.println("=================================================");

        try {
            testInsertOnePatient();
            testInsertMultiplePatients();
            testVerifyHighestPriorityIsRoot();
            testExtractMaxPatient();
            testVerifyHeapReorganizes();
            testUpdatePriorityBubbleUp();
            testUpdatePriorityBubbleDown();
            testVerifyTieBreakerFIFO();
            testEmptyHeapBehavior();

            System.out.println("\n=================================================");
            System.out.println("  ALL TEST CASES COMPLETED SUCCESSFULLY [PASS]   ");
            System.out.println("=================================================");
        } catch (AssertionError ae) {
            System.err.println("\nTEST FAILURE DETECTED!");
            ae.printStackTrace();
            System.exit(1);
        }
    }

    private static void testInsertOnePatient() {
        System.out.print("Test 1: Insert one patient... ");
        MaxHeap heap = new MaxHeap();
        
        Patient p = createDummyPatient(1, "Alice", 50, 1000);
        heap.insert(p);

        assertEquals(1, heap.size());
        assertEquals("Alice", heap.peek().getFullName());
        System.out.println("PASS");
    }

    private static void testInsertMultiplePatients() {
        System.out.print("Test 2: Insert multiple patients... ");
        MaxHeap heap = new MaxHeap();

        heap.insert(createDummyPatient(1, "Alice", 50, 1000));
        heap.insert(createDummyPatient(2, "Bob", 35, 1010));
        heap.insert(createDummyPatient(3, "Charlie", 82, 1020));
        heap.insert(createDummyPatient(4, "David", 45, 1030));

        assertEquals(4, heap.size());
        System.out.println("PASS");
    }

    private static void testVerifyHighestPriorityIsRoot() {
        System.out.print("Test 3: Verify highest priority becomes root... ");
        MaxHeap heap = new MaxHeap();

        heap.insert(createDummyPatient(1, "Alice", 50, 1000));
        heap.insert(createDummyPatient(2, "Bob", 35, 1010));
        heap.insert(createDummyPatient(3, "Charlie", 82, 1020));
        heap.insert(createDummyPatient(4, "David", 45, 1030));

        // Root should be Charlie since 82 is the highest score
        assertEquals("Charlie", heap.peek().getFullName());
        System.out.println("PASS");
    }

    private static void testExtractMaxPatient() {
        System.out.print("Test 4: Extract highest priority patient... ");
        MaxHeap heap = new MaxHeap();

        heap.insert(createDummyPatient(1, "Alice", 50, 1000));
        heap.insert(createDummyPatient(2, "Bob", 35, 1010));
        heap.insert(createDummyPatient(3, "Charlie", 82, 1020));
        heap.insert(createDummyPatient(4, "David", 45, 1030));

        Patient max = heap.extractMax();
        assertEquals("Charlie", max.getFullName());
        assertEquals(3, heap.size());
        System.out.println("PASS");
    }

    private static void testVerifyHeapReorganizes() {
        System.out.print("Test 5: Verify heap reorganizes after extraction... ");
        MaxHeap heap = new MaxHeap();

        heap.insert(createDummyPatient(1, "Alice", 50, 1000));
        heap.insert(createDummyPatient(2, "Bob", 35, 1010));
        heap.insert(createDummyPatient(3, "Charlie", 82, 1020));
        heap.insert(createDummyPatient(4, "David", 45, 1030));

        heap.extractMax(); // Removes Charlie (82)
        
        // Root should now become Alice (50) since it is the next highest
        assertEquals("Alice", heap.peek().getFullName());
        System.out.println("PASS");
    }

    private static void testUpdatePriorityBubbleUp() {
        System.out.print("Test 6: Update patient priority (bubble up)... ");
        MaxHeap heap = new MaxHeap();

        heap.insert(createDummyPatient(1, "Alice", 50, 1000));
        heap.insert(createDummyPatient(2, "Bob", 35, 1010));
        heap.insert(createDummyPatient(3, "Charlie", 82, 1020));

        // Bob is at score 35. Update it to 90.
        boolean updated = heap.updatePriority(2, 90);
        
        assertTrue(updated);
        // Bob should bubble up to the root because 90 > 82 (Charlie's score)
        assertEquals("Bob", heap.peek().getFullName());
        assertEquals(90, heap.peek().getPriorityScore());
        System.out.println("PASS");
    }

    private static void testUpdatePriorityBubbleDown() {
        System.out.print("Test 7: Update patient priority (bubble down)... ");
        MaxHeap heap = new MaxHeap();

        heap.insert(createDummyPatient(1, "Alice", 55, 1000));
        heap.insert(createDummyPatient(2, "Bob", 80, 1010)); // Current Root
        heap.insert(createDummyPatient(3, "Charlie", 60, 1020));

        assertEquals("Bob", heap.peek().getFullName());

        // Update Bob's score from 80 to 40
        boolean updated = heap.updatePriority(2, 40);
        
        assertTrue(updated);
        // Bob should bubble down. The new root should be Charlie (60)
        assertEquals("Charlie", heap.peek().getFullName());
        System.out.println("PASS");
    }

    private static void testVerifyTieBreakerFIFO() {
        System.out.print("Test 8: Verify priority tie-breaking (FIFO)... ");
        MaxHeap heap = new MaxHeap();

        // Two patients with identical Priority Score 70.
        // Edward registered at epoch time 5000 (earlier waiting)
        // Frank registered at epoch time 6000 (later waiting)
        Patient edward = createDummyPatient(5, "Edward", 70, 5000);
        Patient frank = createDummyPatient(6, "Frank", 70, 6000);

        heap.insert(frank); // Insert frank first
        heap.insert(edward); // Insert edward second

        // Edward must bubble up above Frank because Edward registered earlier
        Patient firstOut = heap.extractMax();
        assertEquals("Edward", firstOut.getFullName());

        Patient secondOut = heap.extractMax();
        assertEquals("Frank", secondOut.getFullName());
        System.out.println("PASS");
    }

    private static void testEmptyHeapBehavior() {
        System.out.print("Test 9: Verify empty heap behavior... ");
        MaxHeap heap = new MaxHeap();

        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
        assertNull(heap.peek());
        assertNull(heap.extractMax());

        // Update non-existing patient
        boolean updated = heap.updatePriority(99, 100);
        assertFalse(updated);
        System.out.println("PASS");
    }

    // Helper Assertions
    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected [" + expected + "] but was [" + actual + "]");
        }
    }

    private static void assertTrue(boolean val) {
        if (!val) throw new AssertionError("Expected true but was false");
    }

    private static void assertFalse(boolean val) {
        if (val) throw new AssertionError("Expected false but was true");
    }

    private static void assertNull(Object obj) {
        if (obj != null) throw new AssertionError("Expected null but was " + obj);
    }

    // Helper to build Patient object
    private static Patient createDummyPatient(int id, String name, int score, long timeOffset) {
        Patient p = new Patient();
        p.setPatientId(id);
        p.setFullName(name);
        p.setPriorityScore(score);
        p.setRegisteredAt(new Timestamp(timeOffset));
        return p;
    }
}
