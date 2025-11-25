package com.example.laba2withgui;
// нужна для BFS
public class NewQueue<V> {
    private Node<V> front;
    private Node<V> rear;
    private int size;

    private static class Node<V> {
        V data;
        Node<V> next;

        Node(V data) {
            this.data = data;
        }
    }

    public NewQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public void enqueue(V element) {
        Node<V> newNode = new Node<>(element);

        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    public V dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }

        V data = front.data;
        front = front.next;

        if (front == null) {
            rear = null;
        }
        size--;

        return data;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }
}
