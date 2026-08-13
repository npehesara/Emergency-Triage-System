package com.datastructure;

import com.model.Patient;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom Max-Heap implementation for prioritizing Patient triage entries.
 * Meets all PDSA assignment requirements by avoiding standard libraries (like java.util.PriorityQueue).
 * 
 * Performance characteristics:
 * - Insert: O(log N)
 * - Extract Max: O(log N)
 * - Peek: O(1)
 * - Update Priority: O(N) (searching the heap) + O(log N) (heap restructure)
 */
public class MaxHeap {

    private final ArrayList<Patient> heap;

    public MaxHeap() {
        this.heap = new ArrayList<>();
    }

    /**
     * Copy constructor used for cloning the heap to fetch sorted priority lists.
     */
    private MaxHeap(ArrayList<Patient> sourceHeap) {
        this.heap = new ArrayList<>(sourceHeap);
    }

    /**
     * Checks if the heap contains no elements.
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Returns the number of patients currently in the heap.
     */
    public int size() {
        return heap.size();
    }

    /**
     * Inserts a patient into the heap and restores heap properties.
     * Time Complexity: O(log N)
     *
     * @param patient The Patient to insert
     */
    public void insert(Patient patient) {
        // 1. Add the new patient at the end of the heap (bottom-right leaf node)
        heap.add(patient);
        
        // 2. Perform heapify-up to bubble the node up to its correct position
        heapifyUp(heap.size() - 1);
    }

    /**
     * Returns the highest-priority patient at the root without removing it.
     * Time Complexity: O(1)
     *
     * @return Patient at root, or null if empty
     */
    public Patient peek() {
        if (isEmpty()) return null;
        return heap.get(0);
    }

    /**
     * Extracts and removes the highest-priority patient from the root,
     * reorganizing the heap to maintain correct properties.
     * Time Complexity: O(log N)
     *
     * @return Patient with highest priority, or null if empty
     */
    public Patient extractMax() {
        if (isEmpty()) return null;

        Patient max = heap.get(0);

        // 1. Replace the root with the last element in the heap
        int lastIndex = heap.size() - 1;
        Patient lastPatient = heap.remove(lastIndex);

        if (!heap.isEmpty()) {
            heap.set(0, lastPatient);
            // 2. Perform heapify-down from the root to restore order
            heapifyDown(0);
        }

        return max;
    }

    /**
     * Restores max-heap order by moving a node up the tree if its priority 
     * is greater than its parent.
     * Formula: Parent = (index - 1) / 2
     */
    public void heapifyUp(int index) {
        int parentIndex = (index - 1) / 2;

        // Keep bubbling up while the current node has higher priority than its parent
        while (index > 0 && compare(heap.get(index), heap.get(parentIndex)) > 0) {
            swap(index, parentIndex);
            index = parentIndex;
            parentIndex = (index - 1) / 2;
        }
    }

    /**
     * Restores max-heap order by moving a node down the tree if its priority 
     * is smaller than either of its children.
     * Formulas: Left = 2 * index + 1, Right = 2 * index + 2
     */
    public void heapifyDown(int index) {
        int size = heap.size();
        int largest = index;

        while (true) {
            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;

            // Check if left child exists and has higher priority than current largest
            if (leftChild < size && compare(heap.get(leftChild), heap.get(largest)) > 0) {
                largest = leftChild;
            }

            // Check if right child exists and has higher priority than current largest
            if (rightChild < size && compare(heap.get(rightChild), heap.get(largest)) > 0) {
                largest = rightChild;
            }

            // If the parent is already larger than both children, heap property is satisfied
            if (largest == index) {
                break;
            }

            // Swap and continue down the tree
            swap(index, largest);
            index = largest;
        }
    }

    /**
     * Updates the Priority Score of a patient inside the heap and restores heap properties.
     * Time Complexity: O(N) to locate the element + O(log N) to restructure
     *
     * @param patientId The unique ID of the patient to update
     * @param newPriority The new priority score to assign
     * @return true if patient was found and updated, false otherwise
     */
    public boolean updatePriority(int patientId, int newPriority) {
        int foundIndex = -1;

        // 1. Locate the patient inside the internal array
        for (int i = 0; i < heap.size(); i++) {
            if (heap.get(i).getPatientId() == patientId) {
                foundIndex = i;
                break;
            }
        }

        if (foundIndex == -1) {
            return false;
        }

        Patient patient = heap.get(foundIndex);
        int oldPriority = patient.getPriorityScore();
        patient.setPriorityScore(newPriority);

        // 2. Restore heap properties depending on whether priority increased or decreased
        if (newPriority > oldPriority) {
            heapifyUp(foundIndex);
        } else if (newPriority < oldPriority) {
            heapifyDown(foundIndex);
        }

        return true;
    }

    /**
     * Prints the heap elements linearly in console for debug and viva verification.
     */
    public void displayHeap() {
        System.out.print("[HEAP]: ");
        for (Patient p : heap) {
            System.out.print("(" + p.getFullName() + ", Score: " + p.getPriorityScore() + ") -> ");
        }
        System.out.println("END");
    }

    /**
     * Returns a copy of the patients in sorted priority order without destroying 
     * the active heap queue state. Implements the Heap-Sort technique.
     *
     * @return List of Patient entries in descending priority order
     */
    public List<Patient> getSortedPatients() {
        // Clone the heap array and repeatedly extract max elements to sort
        MaxHeap tempHeap = new MaxHeap(this.heap);
        List<Patient> sortedList = new ArrayList<>();
        while (!tempHeap.isEmpty()) {
            sortedList.add(tempHeap.extractMax());
        }
        return sortedList;
    }

    /**
     * Returns a copy of the raw internal heap array.
     * Useful for diagnostics and visual array index representation.
     */
    public List<Patient> getRawHeap() {
        return new ArrayList<>(this.heap);
    }

    /**
     * Triage Comparison Engine.
     * Compares Patient A and Patient B.
     * 
     * Rules:
     * 1. Higher PriorityScore takes precedence.
     * 2. Tie-breaker (Clinical FIFO): Earlier registration timestamp (older timestamp) takes precedence.
     *
     * @return Positive if Patient A has higher priority, negative if Patient B has higher, 0 if equal.
     */
    private int compare(Patient a, Patient b) {
        if (a.getPriorityScore() != b.getPriorityScore()) {
            return Integer.compare(a.getPriorityScore(), b.getPriorityScore());
        }
        
        // Tie-breaker: Longer waiting time (older RegisteredAt timestamp wins)
        if (a.getRegisteredAt() != null && b.getRegisteredAt() != null) {
            // Timestamp compareTo returns negative if 'a' is older than 'b'
            // We want 'a' to win (return positive) if it's older, so we compare 'b' to 'a'
            return b.getRegisteredAt().compareTo(a.getRegisteredAt());
        }
        
        return 0;
    }

    /**
     * Swaps two nodes in the internal heap array.
     */
    private void swap(int i, int j) {
        Patient temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}
