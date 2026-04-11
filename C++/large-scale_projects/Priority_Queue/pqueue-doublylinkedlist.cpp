/*************************************************************
 * File: pqueue-doublylinkedlist.cpp
 *
 * Implementation file for the DoublyLinkedListPriorityQueue
 * class.
 */
 
#include "pqueue-doublylinkedlist.h"
#include "error.h"

DoublyLinkedListPriorityQueue::DoublyLinkedListPriorityQueue() {
    head = nullptr;
    tail = nullptr;
    count = 0;
}

DoublyLinkedListPriorityQueue::~DoublyLinkedListPriorityQueue() {
    while (head != nullptr) {
        DoublyListNode* temp = head;
        head = head->next;
        delete temp;
    }
}

int DoublyLinkedListPriorityQueue::size() {
    return count;
}

bool DoublyLinkedListPriorityQueue::isEmpty() {
    return count == 0;
}

void DoublyLinkedListPriorityQueue::enqueue(string value) {
    DoublyListNode* newNode = new DoublyListNode;
    newNode->value = value;
    newNode->next = head;
    newNode->prev = nullptr;

    if (isEmpty()) {
        head = newNode;
        tail = newNode;
    }
    else {
        head->prev = newNode;
        head = newNode;
    }
    count++;
}

string DoublyLinkedListPriorityQueue::peek() {
    if (isEmpty()) {
        error("Cannot peek at an empty queue.");
    }
    return findMinNode()->value;
}

string DoublyLinkedListPriorityQueue::dequeueMin() {
    if (isEmpty()) {
        error("Can not dequeue from an empty queue.");
    }

    DoublyListNode* minNode = findMinNode();
    string minValue = minNode->value;

    if (minNode->prev != nullptr) {
        minNode->prev->next = minNode->next;
    }
    else {
        head = minNode->next;
    }
    if (minNode->next != nullptr) {
        minNode->next->prev = minNode->prev;
    }
    else {
        tail = minNode->prev;
    }

    delete minNode;
    count--;

    return minValue;
}

DoublyLinkedListPriorityQueue::DoublyListNode* DoublyLinkedListPriorityQueue::findMinNode() {
    if (isEmpty()) {
        error("Can not find min in an empty queue.");
    }

    DoublyListNode* minNode = head;
    DoublyListNode* curr = head->next;

    while (curr != nullptr) {
        if (curr->value < minNode->value) {
            minNode = curr;
        }
        curr = curr->next;
    }

    return minNode;
}