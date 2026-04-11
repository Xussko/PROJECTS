#include "hashset.h"
#include <assert.h>
#include <stdlib.h>
#include <string.h>

void HashSetNew(hashset *h, int elemSize, int numBuckets,
                HashSetHashFunction hashfn, HashSetCompareFunction comparefn, HashSetFreeFunction freefn)
{
    assert(elemSize > 0);
    assert(numBuckets > 0);
    assert(hashfn != NULL);
    assert(comparefn != NULL);
    
    h->elemSize = elemSize;
    h->numBuckets = numBuckets;
    h->hashfn = hashfn;
    h->comparefn = comparefn;
    h->freefn = freefn;
    h->count = 0;

    h->buckets = malloc(numBuckets * sizeof(vector));
    assert(h->buckets != NULL);

    for (int i = 0; i < numBuckets; i++) {
        VectorNew(&h->buckets[i], elemSize, freefn, 4);
    }
}

void HashSetDispose(hashset *h)
{
    for (int i = 0; i < h->numBuckets; i++) {
        VectorDispose(&h->buckets[i]);
    }
    
    free(h->buckets);
}

int HashSetCount(const hashset *h)
{
    return h->count;
}

void HashSetMap(hashset *h, HashSetMapFunction mapfn, void *auxData)
{
    assert(mapfn != NULL);
    
    for (int i = 0; i < h->numBuckets; i++) {
        VectorMap(&h->buckets[i], mapfn, auxData);
    }
}

void HashSetEnter(hashset *h, const void *elemAddr)
{
    assert(elemAddr != NULL);
    
    int bucket = h->hashfn(elemAddr, h->numBuckets);
    assert(bucket >= 0 && bucket < h->numBuckets);
    
    vector *bucketVec = &h->buckets[bucket];
    int position = VectorSearch(bucketVec, elemAddr, h->comparefn, 0, false);
    
    if (position != -1) {
        VectorReplace(bucketVec, elemAddr, position);
    } else {
        VectorAppend(bucketVec, elemAddr);
        h->count++;
    }
}

void *HashSetLookup(const hashset *h, const void *elemAddr)
{
    assert(elemAddr != NULL);

    int bucket = h->hashfn(elemAddr, h->numBuckets);
    assert(bucket >= 0 && bucket < h->numBuckets);
    
    const vector *bucketVec = &h->buckets[bucket];
    int position = VectorSearch(bucketVec, elemAddr, h->comparefn, 0, false);
    
    if (position == -1) {
        return NULL;  
    }
    
    return VectorNth(bucketVec, position);
}
