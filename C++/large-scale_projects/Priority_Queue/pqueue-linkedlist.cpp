/*************************************************************
 * File: pqueue-linkedlist.cpp
 *
 * Implementation file for the LinkedListPriorityQueue
 * class.
 */
 
#include "pqueue-linkedlist.h"
#include "error.h"

LinkedListPriorityQueue::LinkedListPriorityQueue() {
	head = nullptr;
	count = 0;
}

LinkedListPriorityQueue::~LinkedListPriorityQueue() {
	while (head != nullptr) {
		ListNode* temp = head; 
		head = head->next;     
		delete temp;           
	}
}

int LinkedListPriorityQueue::size() {
	return count;
}

bool LinkedListPriorityQueue::isEmpty() {
	return count == 0;
}

void LinkedListPriorityQueue::enqueue(string value) {
	ListNode* newNode = new ListNode;
	newNode->value = value;
	ListNode* prev = nullptr;
	ListNode* curr = head;

	while (curr != nullptr && value >= curr->value) {
		prev = curr;
		curr = curr->next;
	}

	newNode->next = curr;

	if (prev == nullptr) {
		head = newNode;
	}
	else {
		prev->next = newNode;
	}
	count++;
}

string LinkedListPriorityQueue::peek() {
	if (isEmpty()) {
		error("Can not peek into an empty queue");
	}
	return head->value;
}

string LinkedListPriorityQueue::dequeueMin() {
	if (isEmpty()) {
		error("Can not dequeue from an empty queue");
	}
	string minValue = head->value;
	ListNode* oldHead = head;
	head = head->next;
	delete oldHead;
	count--;
	return minValue;
}