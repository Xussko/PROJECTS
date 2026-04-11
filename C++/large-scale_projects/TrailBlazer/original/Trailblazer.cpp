/******************************************************************************
 * File: Trailblazer.cpp
 *
 * Implementation of the graph algorithms that comprise the Trailblazer
 * assignment.
 */

#include "Trailblazer.h"
#include "TrailblazerGraphics.h"
#include "TrailblazerTypes.h"
#include "TrailblazerPQueue.h"
#include "random.h"
using namespace std;

// Post-Condition: All grids initialized with default values
void initializeGrids(Grid<double>& distances, Grid<Loc>& parents,
    Grid<Color>& colors,
    const Grid<double>& world) {

    for (int row = 0; row < world.numRows(); row++) {
        for (int col = 0; col < world.numCols(); col++) {
            distances[row][col] = INFINITY;
            parents[row][col] = Loc{-1, -1};
            colors[row][col] = GRAY;
        }
    }
}

// Post-Condition: Vector containing complete path from start to end
Vector<Loc> reconstructPath(Grid<Loc>& parents, Loc start, Loc end) {
    Vector<Loc> path;
    Loc current = end;
    while (current.row != -1 && current.col != -1) {
        path.add(current);
        if (current == start) break;
        current = parents[current.row][current.col];
    }
    Vector<Loc> result;
    for (int i = path.size() - 1; i >= 0; i--) {
        result.add(path[i]);
    }
    return result;
}

Vector<Loc> shortestPath(Loc start, Loc end,
    Grid<double>& world,
    double costFunction(Loc one, Loc two, Grid<double>& world),
    double heuristic(Loc start, Loc end, Grid<double>& world)) {

    TrailblazerPQueue<Loc> pq;
    Grid<double> distances(world.numRows(), world.numCols());
    Grid<Loc> parents(world.numRows(), world.numCols());
    Grid<Color> colors(world.numRows(), world.numCols());

    initializeGrids(distances, parents, colors, world);

    distances[start.row][start.col] = 0.0;
    colors[start.row][start.col] = YELLOW;
    colorCell(world, start, YELLOW);
    pq.enqueue(start, heuristic(start, end, world));

    while (!pq.isEmpty()) {
        Loc curr = pq.dequeueMin();
        colors[curr.row][curr.col] = GREEN;
        colorCell(world, curr, GREEN);

        if (curr == end) break;

        for (int dRow = -1; dRow <= 1; dRow++) {
            for (int dCol = -1; dCol <= 1; dCol++) {
                if (dRow == 0 && dCol == 0) continue;
                Loc neighbor = Loc{curr.row + dRow, curr.col + dCol};

                if (neighbor.row < 0 || neighbor.row >= world.numRows() ||
                    neighbor.col < 0 || neighbor.col >= world.numCols()) {
                    continue;
                }
                if (colors[neighbor.row][neighbor.col] == GREEN) continue;

                double edgeCost = costFunction(curr, neighbor, world);
                double newDistance = distances[curr.row][curr.col] + edgeCost;

                if (colors[neighbor.row][neighbor.col] == GRAY) {
                    colors[neighbor.row][neighbor.col] = YELLOW;
                    colorCell(world, neighbor, YELLOW);
                    distances[neighbor.row][neighbor.col] = newDistance;
                    parents[neighbor.row][neighbor.col] = curr;
                    pq.enqueue(neighbor, newDistance + heuristic(neighbor, end, world));
                }
                else if (colors[neighbor.row][neighbor.col] == YELLOW &&
                    distances[neighbor.row][neighbor.col] > newDistance) {
                    distances[neighbor.row][neighbor.col] = newDistance;
                    parents[neighbor.row][neighbor.col] = curr;
                    pq.decreaseKey(neighbor, newDistance + heuristic(neighbor, end, world));
                }
            }
        }
    }

    if (colors[end.row][end.col] != GREEN) {
        return {};
    }
    return reconstructPath(parents, start, end);
}

// Post-Condition: Priority queue that contains all edges between adjacent grid cells with random weights
void enqueueAllGridEdges(int numRows, int numCols, TrailblazerPQueue<Edge>& edgePQ) {
    for (int row = 0; row < numRows; row++) {
        for (int col = 0; col < numCols; col++) {
            Loc current = Loc{ row, col };
            if (col + 1 < numCols) {
                Loc right = Loc{ row, col + 1 };
                Edge edge = Edge{ current, right };
                edgePQ.enqueue(edge, randomReal(0.0, 1.0));
            }
            if (row + 1 < numRows) {
                Loc bottom = Loc{ row + 1, col };
                Edge edge = Edge{ current, bottom };
                edgePQ.enqueue(edge, randomReal(0.0, 1.0));
            }
        }
    }
}

// Post-Condition: Each grid cell assigned to its own unique cluster
void initializeClusters(int numRows, int numCols,
    Map<Loc, int>& nodeToCluster,
    Map<int, Set<Loc>>& clusterToNodes,
    int& nextClusterIdx) {

    nextClusterIdx = 0;
    for (int row = 0; row < numRows; row++) {
        for (int col = 0; col < numCols; col++) {
            Loc node = Loc{row, col};
            nodeToCluster[node] = nextClusterIdx;
            Set<Loc> cluster;
            cluster.add(node);
            clusterToNodes[nextClusterIdx] = cluster;
            nextClusterIdx++;
        }
    }
}

// Post-Condition: All nodes from cluster V merged into cluster U
void mergeClusters(int clusterU, int clusterV,
    Map<Loc, int>& nodeToCluster,
    Map<int, Set<Loc>>& clusterToNodes) {

    Set<Loc> clusterVNodes = clusterToNodes[clusterV];
    for (Loc node : clusterVNodes) {
        nodeToCluster[node] = clusterU;
        clusterToNodes[clusterU].add(node);
    }
    clusterToNodes.remove(clusterV);
}

Set<Edge> createMaze(int numRows, int numCols) {
    TrailblazerPQueue<Edge> edgePQ;
    enqueueAllGridEdges(numRows, numCols, edgePQ);

    Map<Loc, int> nodeToCluster;
    Map<int, Set<Loc>> clusterToNodes;
    int nextClusterIdx;
    initializeClusters(numRows, numCols, nodeToCluster, clusterToNodes, nextClusterIdx);

    Set<Edge> spanningTree;
    int totalClusters = numRows * numCols;

    while (totalClusters > 1 && !edgePQ.isEmpty()) {
        Edge currentEdge = edgePQ.dequeueMin();
        Loc u = currentEdge.start;
        Loc v = currentEdge.end;

        int clusterU = nodeToCluster[u];
        int clusterV = nodeToCluster[v];

        if (clusterU != clusterV) {
            spanningTree.add(currentEdge);
            mergeClusters(clusterU, clusterV, nodeToCluster, clusterToNodes);
            totalClusters--;
        }
    }
    return spanningTree;
}