/*************************************************************
 * File: pqueue-heap.cpp
 *
 * Implementation file for the HeapPriorityQueue
 * class.
 */
 
#include "pqueue-heap.h"
#include <algorithm>
#include "error.h"

HeapPriorityQueue::HeapPriorityQueue() {
	capacity = 10;
	count = 0;
	elements = new string[capacity];
}

HeapPriorityQueue::~HeapPriorityQueue() {
	delete[] elements;
}

int HeapPriorityQueue::size() {
	return count;
}

bool HeapPriorityQueue::isEmpty() {
	return count == 0;
}

void HeapPriorityQueue::enqueue(string value) {
	if (count == capacity) {
		expandCapacity();
	}
	elements[count] = value;
	count++;

	bubbleUp(count - 1);
}

string HeapPriorityQueue::peek() {
	if (isEmpty()) {
		error("Can not peek at an empty queue");
	}
	return elements[0];
}

string HeapPriorityQueue::dequeueMin() {
	if (isEmpty()) {
		error("Can not dequeue from an empty queue");
	}
	string minValue = elements[0];
	elements[0] = elements[count - 1];
	count--;
	if (count > 0) {
		bubbleDown(0);
	}
	return minValue;
}

// Post-condition: doubles the heap capacity when array is full
void HeapPriorityQueue::expandCapacity() {
	capacity *= 2;
	string* newElements = new string[capacity];
	for (int i = 0; i < count; ++i) {
		newElements[i] = elements[i];
	}
	delete[] elements;
	elements = newElements;
}

// Post-condition: restores heap by moving element up
void HeapPriorityQueue::bubbleUp(int index) {
	while (index > 0 && elements[index] < elements[parent(index)]) {
		swap(elements[index], elements[parent(index)]);
		index = parent(index);
	}
}

// Post-condition: restores heap by moving element down
void HeapPriorityQueue::bubbleDown(int index) {
	while (true) {
		int lChild = leftChild(index);
		int rChild = rightChild(index);
		int currentMin = index;  

		if (lChild < count && elements[lChild] < elements[currentMin]) {
			currentMin = lChild;
		}
		if (rChild < count && elements[rChild] < elements[currentMin]) {
			currentMin = rChild;
		}

		if (currentMin == index) {
			break;  
		}

		swap(elements[index], elements[currentMin]);
		index = currentMin;
	}
}