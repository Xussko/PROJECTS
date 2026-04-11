/*************************************************************
 * File: pqueue-vector.cpp
 *
 * Implementation file for the VectorPriorityQueue
 * class.
 */
 
#include "pqueue-vector.h"
#include "error.h"

VectorPriorityQueue::VectorPriorityQueue() {}

VectorPriorityQueue::~VectorPriorityQueue() {}

int VectorPriorityQueue::size() {
	return elements.size();
}

bool VectorPriorityQueue::isEmpty() {
	return elements.empty();
}

void VectorPriorityQueue::enqueue(string value) {
	elements.push_back(value);
}

string VectorPriorityQueue::peek() {
	if (isEmpty()) {
		error("Can not Peek into an empty queue");
	}
	return elements[findMinIdx()];
}

string VectorPriorityQueue::dequeueMin() {
	if (isEmpty()) {
		error("Can not dequeue from an empty queue");
	}
	int minIdx = findMinIdx();
	string minValue = elements[minIdx];
	swap(elements[minIdx], elements.back());
	elements.pop_back();
	return minValue;
}

int VectorPriorityQueue::findMinIdx() {
	if (isEmpty()) {
		error("Can not find Min in an empty queue");
	}
	int minIdx = 0;
	for (int i = 1; i < elements.size(); i++) {
		if (elements[i] < elements[minIdx]) minIdx = i;
	}
	return minIdx;
}