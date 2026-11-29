package ds;

import model.Flight;
import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree (BST) implementation for managing and sorting Flight objects chronologically by departure time.
 * Supports string-based 24-hour military time comparison ("HH:mm").
 *
 * <p>Time Complexities:</p>
 * <ul>
 *   <li>Insertion ({@link #insert(Flight)}): O(log n) average case, O(n) worst case (skewed tree).</li>
 *   <li>Search by ID ({@link #search(String)}): O(n) time complexity (tree is keyed on departure time).</li>
 *   <li>Deletion by ID ({@link #delete(String)}): O(n) time complexity to locate, O(log n) average BST removal.</li>
 *   <li>In-order Traversal ({@link #getSortedFlights()}): O(n) time complexity.</li>
 * </ul>
 */
public class FlightBST {

    /**
     * Inner class representing a node in the Binary Search Tree.
     */
    private class Node {

        Flight flight;
        Node left;
        Node right;

        /**
         * Constructs a new BST node holding a flight.
         *
         * @param flight the flight data
         */
        Node(Flight flight) {
            this.flight = flight;
            left = right = null;
        }
    }

    private Node root;

    /**
     * Constructs an empty Binary Search Tree for flight storage.
     */
    public FlightBST() {
        this.root = null;
    }

    /**
     * Inserts a flight into the BST ordered chronologically by military departure time ("HH:mm").
     * <p>
     * Time Complexity: O(log n) average case, O(n) worst case.
     * </p>
     *
     * @param flight the flight to insert into the BST
     */
    public void insert(Flight flight) {
        if (flight == null) {
            return;
        }
        root = insertRec(root, flight);
    }

    /**
     * Searches the BST for a flight matching the given flight identifier.
     * <p>
     * Time Complexity: O(n), because the tree is ordered by departure time rather than flight ID.
     * </p>
     *
     * @param flightId the flight identifier to locate
     * @return the matching {@link Flight}, or {@code null} if not found
     */
    public Flight search(String flightId) {
        if (flightId == null || flightId.isBlank()) {
            return null;
        }
        return searchRec(root, flightId.trim());
    }

    private Flight searchRec(Node node, String flightId) {
        if (node == null) {
            return null;
        }
        if (flightId.equalsIgnoreCase(node.flight.getFlightId())) {
            return node.flight;
        }
        Flight leftResult = searchRec(node.left, flightId);
        if (leftResult != null) {
            return leftResult;
        }
        return searchRec(node.right, flightId);
    }

    /**
     * Deletes a flight with the given flight identifier from the BST while preserving
     * chronological departure-time ordering.
     * <p>
     * Time Complexity: O(n) to locate by ID, O(log n) average case for BST node removal.
     * </p>
     *
     * @param flightId the flight identifier to remove
     * @return {@code true} if a matching flight was found and removed, {@code false} otherwise
     */
    public boolean delete(String flightId) {
        Flight target = search(flightId);
        if (target == null) {
            return false;
        }
        root = deleteRec(root, target);
        return true;
    }

    private Node deleteRec(Node node, Flight target) {
        if (node == null) {
            return null;
        }
        int cmp = target.getDepartureTime().compareTo(node.flight.getDepartureTime());
        if (cmp < 0) {
            node.left = deleteRec(node.left, target);
        } else if (cmp > 0) {
            node.right = deleteRec(node.right, target);
        } else if (!target.getFlightId().equalsIgnoreCase(node.flight.getFlightId())) {
            // Equal departure times are inserted into the right subtree.
            node.right = deleteRec(node.right, target);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node successor = minNode(node.right);
            node.flight = successor.flight;
            node.right = deleteRec(node.right, successor.flight);
        }
        return node;
    }

    private Node minNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    /**
     * Recursive helper method to insert a flight into the subtree rooted at {@code root}.
     *
     * @param root   the current root node of the subtree
     * @param flight the flight to insert
     * @return the updated root node of the subtree
     */
    private Node insertRec(Node root, Flight flight) {
        if (root == null) {
            return new Node(flight);
        }
        if (flight.getDepartureTime().compareTo(root.flight.getDepartureTime()) < 0) {
            root.left = insertRec(root.left, flight);
        } else {
            root.right = insertRec(root.right, flight);
        }
        return root;
    }

    /**
     * Performs an in-order traversal of the tree to retrieve all flights sorted chronologically by departure time.
     * <p>
     * Time Complexity: O(n).
     * </p>
     *
     * @return a {@link List} of flights sorted chronologically by military departure time
     */
    public List<Flight> getSortedFlights() {
        List<Flight> list = new ArrayList<>();
        inOrderRec(root, list);
        return list;
    }

    /**
     * Recursive helper method for performing in-order traversal on the BST.
     *
     * @param root the current root node of the subtree
     * @param list the list collecting flights in sorted order
     */
    private void inOrderRec(Node root, List<Flight> list) {
        if (root != null) {
            inOrderRec(root.left, list);
            list.add(root.flight);
            inOrderRec(root.right, list);
        }
    }
}
