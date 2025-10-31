package com.example.MyWebservice.util;

import java.util.LinkedList;
import java.util.Arrays;

public class LinkedListExample<E> {
    private final LinkedList<E> list = new LinkedList<>();

    public void push(E item) {
        list.addFirst(item);
        System.out.println("Pushed :" + item);
    }

    public E pop() {
        if (list.isEmpty()) {
            throw new java.util.NoSuchElementException("Stack is empty" + list);
        }
        return list.pop();
    }

    public E peek(){
        if(list.isEmpty()) {
            throw new java.util.NoSuchElementException("No element in stack");
        }
        return list.peekFirst();
    }

    public boolean isEmpty(){
        return list.isEmpty();
    }

    /**
     * Converts the stack to an array and prints it to the console.
     * This method provides a one-line string representation of the stack's contents.
     */
    public void toArrayAndPrint() {
        // Convert the LinkedList to an array of objects.
        Object[] stackArray = list.toArray();
        // Print the array as a single-line string.
        System.out.println("Stack contents as an array: " + Arrays.toString(stackArray));
    }
}
