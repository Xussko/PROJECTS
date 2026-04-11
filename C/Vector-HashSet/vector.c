#include "vector.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <search.h>

void VectorNew(vector *v, int elemSize, VectorFreeFunction freeFn, int initialAllocation)
{
    assert(elemSize > 0);
    assert(initialAllocation >= 0);
    
    v->elemSize = elemSize;
    v->logicalLength = 0;
    v->freeFn = freeFn;
    
    v->allocationChunk = (initialAllocation == 0) ? 4 : initialAllocation;
    v->allocatedLength = v->allocationChunk;
    
    v->data = malloc(v->allocatedLength * elemSize);
    assert(v->data != NULL);
}

void VectorDispose(vector *v)
{
    if (v->freeFn != NULL) {
        for (int i = 0; i < v->logicalLength; i++) {
            void *elemAddr = (char *)v->data + i * v->elemSize;
            v->freeFn(elemAddr);
        }
    }
    
    free(v->data);
}

int VectorLength(const vector *v)
{
    return v->logicalLength;
}

void *VectorNth(const vector *v, int position)
{
    assert(position >= 0 && position < v->logicalLength);
    
    return (char *)v->data + position * v->elemSize;
}

void VectorReplace(vector *v, const void *elemAddr, int position)
{
    assert(position >= 0 && position < v->logicalLength);
    
    void *target = VectorNth(v, position);
    
    if (v->freeFn != NULL) {
        v->freeFn(target);
    }

    memcpy(target, elemAddr, v->elemSize);
}

static void VectorGrow(vector *v)
{
    v->allocatedLength += v->allocationChunk;
    v->data = realloc(v->data, v->allocatedLength * v->elemSize);
    assert(v->data != NULL);
}

void VectorInsert(vector *v, const void *elemAddr, int position)
{
    assert(position >= 0 && position <= v->logicalLength);
    
    if (v->logicalLength == v->allocatedLength) {
        VectorGrow(v);
    }

    void *insertPoint = (char *)v->data + position * v->elemSize;
    
    if (position < v->logicalLength) {
        int numBytesToMove = (v->logicalLength - position) * v->elemSize;
        memmove((char *)insertPoint + v->elemSize, insertPoint, numBytesToMove);
    }

    memcpy(insertPoint, elemAddr, v->elemSize);
    v->logicalLength++;
}

void VectorAppend(vector *v, const void *elemAddr)
{
    if (v->logicalLength == v->allocatedLength) {
        VectorGrow(v);
    }
    
    void *target = (char *)v->data + v->logicalLength * v->elemSize;
    
    memcpy(target, elemAddr, v->elemSize);
    v->logicalLength++;
}

void VectorDelete(vector *v, int position)
{
    assert(position >= 0 && position < v->logicalLength);
    
    void *target = VectorNth(v, position);
  
    if (v->freeFn != NULL) {
        v->freeFn(target);
    }
    
    if (position < v->logicalLength - 1) {
        int numBytesToMove = (v->logicalLength - position - 1) * v->elemSize;
        memmove(target, (char *)target + v->elemSize, numBytesToMove);
    }
    
    v->logicalLength--;
}

void VectorSort(vector *v, VectorCompareFunction compare)
{
    assert(compare != NULL);
    
    qsort(v->data, v->logicalLength, v->elemSize, compare);
}

void VectorMap(vector *v, VectorMapFunction mapFn, void *auxData)
{
    assert(mapFn != NULL);
    
    for (int i = 0; i < v->logicalLength; i++) {
        void *elemAddr = (char *)v->data + i * v->elemSize;
        mapFn(elemAddr, auxData);
    }
}

static const int kNotFound = -1;

int VectorSearch(const vector *v, const void *key, VectorCompareFunction searchFn, int startIndex, bool isSorted)
{
    assert(key != NULL);
    assert(searchFn != NULL);
    assert(startIndex >= 0 && startIndex <= v->logicalLength);
    
    if (isSorted) {
        void *startAddr = (char *)v->data + startIndex * v->elemSize;
        int numElements = v->logicalLength - startIndex;
        
        void *found = bsearch(key, startAddr, numElements, v->elemSize, searchFn);
        
        if (found == NULL) {
            return kNotFound;
        }
        
        int position = ((char *)found - (char *)v->data) / v->elemSize;
        return position;
    } else {
        for (int i = startIndex; i < v->logicalLength; i++) {
            void *elemAddr = (char *)v->data + i * v->elemSize;
            if (searchFn(elemAddr, key) == 0) {
                return i;
            }
        }
        return kNotFound;
    }
}
