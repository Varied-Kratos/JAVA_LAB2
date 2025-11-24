package queue;

public class IntQueue {

    private class Node{
        int data;
        Node next;
        public Node(int data){
            this.data = data;
            this.next = null;
        }
    }

    private int size;
    private Node front;
    private Node tail;

    public IntQueue(){
        front = null;
        tail = null;
        size = 0;
    }

    public void enqueue(int data){
        Node newNode = new Node(data);
        if(front == null){
            front = newNode;
            tail = newNode;
            size++;
        }else{
            tail.next = newNode;
            tail = newNode;
            size++;
        }
    }

    public int dequeue(){

        Node p = front;
        front = front.next;
        int ans = p.data;

        p = null;
        size--;
        return ans;

    }

    public boolean isEmpty(){
        boolean ans = true ? (size == 0) : false;
        return ans;
    }

    public void print(){
        Node p = front;
        while(p != null){
            System.out.println(p.data);
            p=p.next;
        }
    }




}
