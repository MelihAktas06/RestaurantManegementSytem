# RESTAURANT ORDER MANAGEMENT SYSTEM

## Task 1: Order List (Linked List Implementation)

### Analysis Questions

**1. Explain the Big O complexity of addOrder, removeOrder, and findOrder.**

In this project, I used a Singly Linked List to store active restaurant orders. Each node contains an order and a reference to the next node.

The `addOrder()` method adds a new order to the list. In my implementation, the method starts from the head and visits the nodes to find the last node. Because it may visit all nodes, its worst-case time complexity is O(n). If the list is empty, the first order can be added in O(1) time.

The `removeOrder()` method searches for an order by its ID. When the order is found, the node is removed by changing the links between nodes. In the worst case, the method must check all nodes. Therefore, its time complexity is O(n).

The `findOrder()` method also searches for an order by checking the IDs one by one. If the order is at the end of the list or does not exist, all nodes may need to be checked. Its worst-case time complexity is O(n).

**2. Explain why a Linked List can be useful for frequently changing active orders.**

A Linked List is useful because the number of active orders can change during the day. New orders can be added, and completed or cancelled orders can be removed. We do not need to set a fixed size before using the list. Also, when an order is removed, we only need to change the connections between nodes. We do not need to move all other elements. For these reasons, a Linked List is a suitable choice for managing active restaurant orders.

---

## Task 2: Food Preparation Queue (Queue Implementation)

### Analysis Questions

**1. Why is a Queue suitable for Order requests?**

In this project, I used a Queue to manage food preparation requests. A Queue follows the FIFO (First In, First Out) rule. This means the first request added is the first request processed.

A Queue is suitable for restaurant requests because orders should normally be prepared in the order they arrive. For example, if order 101 arrives before order 102, order 101 should be processed first. This helps the kitchen follow a fair and organized order.

The `enqueue()` method adds a new request to the rear of the queue. The `dequeue()` method removes and returns the first request from the front. The `front` reference points to the first node, while `rear` points to the last node.

In my implementation, the Queue uses a Linked List with front and rear references. Therefore, adding and removing a request takes O(1) time because the program does not need to search through the whole queue.

**2. What problems could occur if a Stack were used?**

If I used a Stack instead, it would follow the LIFO (Last In, First Out) rule. This means the last request added would be processed first. For example, if requests 101, 102, and 103 were added in this order, request 103 would be processed first. Older requests could wait longer, even though they arrived earlier.

This could create an unfair order in the kitchen and make the preparation process less organized. For this reason, I chose Queue instead of Stack for food preparation requests.

---

## Task 3: Completed Order Stack (Stack Implementation)

### Analysis Questions

**1. Why is a Stack suitable for completed drop/undo records?**

In this project, I used a Stack to store completed or cancelled order records. A Stack follows the LIFO (Last In, First Out) rule. This means the last record added is the first record removed.

A Stack is suitable because it gives quick access to the most recent order record. For example, if order 101 is completed first and order 102 is completed after it, order 102 will be at the top of the Stack. This is useful when we want to check the latest completed or cancelled order.

The `push()` method adds a new record to the top of the Stack. The `pop()` method removes and returns the top record. The `peek()` method shows the top record without removing it.

In my implementation, the Stack uses a Linked List, and these operations are performed at the head of the list. Therefore, `push()`, `pop()`, and `peek()` have O(1) time complexity.

**2. What would happen if a Queue were used instead?**

If I used a Queue, it would follow the FIFO (First In, First Out) rule. The oldest record would be removed first. For example, if order 101 was completed before order 102, order 101 would be removed before order 102. This would make it harder to access the most recent record first.

A Stack is a better choice because the latest completed or cancelled order stays at the top. This makes it easier to view or remove the most recent record.

---

## Task 4: Integrated Restaurant Management System (Advanced Problem)

### Analysis Questions

**1. Explain why you chose the sorting algorithm you selected.**

In this project, I chose Bubble Sort to organize active restaurant orders by waiting time. The main reason for choosing this algorithm is that it is simple to understand and implement in Java.

Bubble Sort compares two neighboring elements. If they are not in the correct order, their positions are changed. The algorithm continues this process until the orders are sorted.

I chose this algorithm because its steps are easy to follow. It also helped me understand how comparisons and swapping work in a sorting algorithm. Since this project is part of a data structures course, I wanted to use an algorithm that I could explain and implement clearly.

Sorting orders by waiting time is useful in a restaurant. It helps workers see which orders have been waiting longer. For example, orders with longer waiting times can be placed before orders with shorter waiting times. This makes the active order list easier to follow.

Bubble Sort is not the best choice for very large lists. However, it is suitable for this project because it is easy to implement and shows the basic idea of sorting.

**2. Explain the time complexity of the sorting algorithm you selected.**

Bubble Sort has O(n²) average-case and worst-case time complexity. This is because the algorithm compares neighboring elements in multiple passes. When the number of orders increases, the number of comparisons also increases.

In the best case, the time complexity can be O(n) if the algorithm checks whether any elements were swapped during a pass. If no swaps happen, the list is already sorted and the algorithm can stop early. However, if the code does not have this early-stop check, the best-case time complexity is also O(n²).

For example, when sorting a small number of restaurant orders, Bubble Sort can work well. But when there are many orders, it may take more time because it performs many comparisons.

In conclusion, I selected Bubble Sort because it is simple and suitable for practicing sorting algorithms. It also helps organize restaurant orders according to their waiting time.

---

## Conclusion

In this project, I used different data structures and a sorting algorithm to create a Restaurant Order Management System.

- **Linked List:** Used to store and manage active orders.
- **Queue:** Used to manage food preparation requests with FIFO.
- **Stack:** Used to store completed or cancelled order records with LIFO.
- **Bubble Sort:** Used to organize orders by waiting time.

This project helped me understand how these data structures and algorithms work and how they can be used together in a real-life example.

