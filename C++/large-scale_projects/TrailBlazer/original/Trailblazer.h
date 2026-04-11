/******************************************************************************
 * File: Trailblazer.h
 *
 * Exports functions that use Dijkstra's algorithm, A* search, and Kruskal's
 * algorithm as specified in the assignment handout.
 */

#ifndef Trailblazer_Included
#define Trailblazer_Included

#include "TrailblazerTypes.h"
#include "TrailblazerPQueue.h"
#include "set.h"
#include "grid.h"

Vector<Loc>
shortestPath(Loc start, Loc end,
    Grid<double>& world,
    double costFunction(Loc one, Loc two, Grid<double>& world),
    double heuristic(Loc start, Loc end, Grid<double>& world));

Set<Edge> createMaze(int numRows, int numCols);

void initializeGrids(Grid<double>& distances,
    Grid<Loc>& parents,
    Grid<Color>& colors,
    const Grid<double>& world);

Vector<Loc> reconstructPath(const Grid<Loc>& parents, Loc start, Loc end);

void enqueueAllGridEdges(int numRows, int numCols, TrailblazerPQueue<Edge>& edgePQ);

void initializeClusters(int numRows, int numCols, Map<Loc, int>& nodeToCluster, Map<int, Set<Loc>>& clusterToNodes, int& nextClusterId);

void mergeClusters(int clusterU, int clusterV, Map<Loc, int>& nodeToCluster, Map<int, Set<Loc>>& clusterToNodes);


#endif
