#include "UnionFind.h"

// Post-Condition: UnionFind initialized with each location as its own root
void UnionFind::initialize(int numRows, int numCols) {
    for (int row = 0; row < numRows; row++) {
        for (int col = 0; col < numCols; col++) {
            Loc node = Loc{row, col};
            parent[node] = node;
            rank[node] = 0;
        }
    }
}

// Post-Condition: Returns root representative of the set containing the given location
Loc UnionFind::find(Loc x) {
    if (parent[x] != x) {
        parent[x] = find(parent[x]);
    }
    return parent[x];
}

// Post-Condition: Merges sets containing u and v, returns true if they were previously separate
bool UnionFind::unionSets(Loc u, Loc v) {
    Loc rootU = find(u);
    Loc rootV = find(v);

    if (rootU == rootV) {
        return false; 
    }

    if (rank[rootU] < rank[rootV]) {
        parent[rootU] = rootV;
    }
    else if (rank[rootU] > rank[rootV]) {
        parent[rootV] = rootU;
    }
    else {
        parent[rootV] = rootU;
        rank[rootU]++;
    }
    return true;
}