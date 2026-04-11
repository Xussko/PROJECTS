#ifndef UNIONFIND_H
#define UNIONFIND_H

#include "TrailblazerTypes.h"
#include "map.h"

class UnionFind {
private:
    Map<Loc, Loc> parent;
    Map<Loc, int> rank;

public:
    // Post-Condition: UnionFind initialized with each location as its own root
    void initialize(int numRows, int numCols);

    // Post-Condition: Returns root representative of the set containing the given location
    Loc find(Loc x);

    // Post-Condition: Merges sets containing u and v, returns true if they were previously separate
    bool unionSets(Loc u, Loc v);
};

#endif 
