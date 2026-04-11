 /*
 * File: Boggle.cpp
 * ----------------
 * Name: [TODO: enter name here]
 * Section: [TODO: enter section leader here]
 * This file is the main starter file for Assignment #4, Boggle.
 * [TODO: extend the documentation]
 */

#include <iostream>
#include "gboggle.h"
#include "grid.h"
#include "gwindow.h"
#include "lexicon.h"
#include "random.h"
#include "simpio.h"
using namespace std;

/* Constants */

const int BOGGLE_WINDOW_WIDTH = 650;
const int BOGGLE_WINDOW_HEIGHT = 350;

const string STANDARD_CUBES[16]  = {
    "AAEEGN", "ABBJOO", "ACHOPS", "AFFKPS",
    "AOOTTW", "CIMOTU", "DEILRX", "DELRVY",
    "DISTTY", "EEGHNW", "EEINSU", "EHRTVW",
    "EIOSST", "ELRTTY", "HIMNQU", "HLNNRZ"
};
 
const string BIG_BOGGLE_CUBES[25]  = {
    "AAAFRS", "AAEEEE", "AAFIRS", "ADENNN", "AEEEEM",
    "AEEGMU", "AEGMNN", "AFIRSY", "BJKQXZ", "CCNSTW",
    "CEIILT", "CEILPT", "CEIPST", "DDLNOR", "DDHNOT",
    "DHHLOR", "DHLNOR", "EIIITT", "EMOTTT", "ENSSSU",
    "FIPRSY", "GORRVW", "HIPRRY", "NOOTUW", "OOOTTU"
};

/* Function prototypes */

void welcome();
void giveInstructions();
void playGame();
void startGame(Grid<char>& board, Lexicon& english);
void replay();
bool getYesOrNo(string prompt);
void setUpBoard(Grid<char>& board);
void setUpRandomBoard(Grid<char>& board);
void setUpCustomBoard(Grid<char>& board);
void drawInitialBoard(Grid<char>& board);
void labelAllCubes(Grid<char>& board);
void humanTurn(Grid<char>& board, Lexicon& english, Set<string>& humanWords);
bool wordExistsOnBoard(string word, Grid<char>& board);
bool findWordFromSquare(string word, Grid<char>& board, 
    int row, int col, int idx, Grid<bool>& visited);
void computerTurn(Grid<char>& board, Lexicon& english, Set<string>& humanWords);
void findAllWords(Grid<char>& board, Lexicon& english, Set<string>& humanWords, 
    Set<string>& computerWords, int row, int col, string prefix, Grid<bool>& visited);
int calculateScore(const Set<string>& words);
void displayScores(const Set<string>& humanWords, const Set<string>& computerWords);
/* Main program */

int main() {
    GWindow gw(BOGGLE_WINDOW_WIDTH, BOGGLE_WINDOW_HEIGHT);
    initGBoggle(gw);
    welcome();
    giveInstructions();
    playGame();
    return 0;
}

/*
 * Function: welcome
 * Usage: welcome();
 * -----------------
 * Print out a cheery welcome message.
 */

void welcome() {
    cout << "Welcome!  You're about to play an intense game ";
    cout << "of mind-numbing Boggle.  The good news is that ";
    cout << "you might improve your vocabulary a bit.  The ";
    cout << "bad news is that you're probably going to lose ";
    cout << "miserably to this little dictionary-toting hunk ";
    cout << "of silicon.  If only YOU had a gig of RAM..." << endl << endl;
}

/*
 * Function: giveInstructions
 * Usage: giveInstructions();
 * --------------------------
 * Print out the instructions for the user.
 */

void giveInstructions() {
    cout << endl;
    cout << "The boggle board is a grid onto which I ";
    cout << "I will randomly distribute cubes. These ";
    cout << "6-sided cubes have letters rather than ";
    cout << "numbers on the faces, creating a grid of ";
    cout << "letters on which you try to form words. ";
    cout << "You go first, entering all the words you can ";
    cout << "find that are formed by tracing adjoining ";
    cout << "letters. Two letters adjoin if they are next ";
    cout << "to each other horizontally, vertically, or ";
    cout << "diagonally. A letter can only be used once ";
    cout << "in each word. Words must be at least four ";
    cout << "letters long and can be counted only once. ";
    cout << "You score points based on word length: a ";
    cout << "4-letter word is worth 1 point, 5-letters ";
    cout << "earn 2 points, and so on. After your puny ";
    cout << "brain is exhausted, I, the supercomputer, ";
    cout << "will find all the remaining words and double ";
    cout << "or triple your paltry score." << endl << endl;
    cout << "Hit return when you're ready... ";
    getLine();
}

// Post-Condition: Runs the Boggle game. Including setup, human turn, and computer turn.
void playGame() {
    Grid<char> board(4, 4);
    setUpBoard(board);
    drawInitialBoard(board);
    Lexicon lexicon("EnglishWords.dat");
    startGame(board, lexicon);
    replay();
}

void startGame(Grid<char>& board, Lexicon& english) {
    Set<string> humanWords;
    humanTurn(board, english, humanWords);
    computerTurn(board, english, humanWords);
}

// Post-Condition: Asks the user a yes/no question and returns true for yes, false for no.
bool getYesOrNo(string st) {
    while (true) {
        string response = toLowerCase(getLine(st));
        if (response == "yes" || response == "y") return true;
        if (response == "no" || response == "n") return false;
        cout << "Answer with yes or no please (y/n)";
    }
}

// Post-Condition: Sets up the board (custom or random configuration).
void setUpBoard(Grid<char>& board) {
    bool custom = getYesOrNo("Would you like a custom board configuration? ");
    if (custom) setUpCustomBoard(board);
    else setUpRandomBoard(board);
}

// Post-Condition: Asks the user to enter a custom string of letters to fill the board manually.
void setUpCustomBoard(Grid<char>& board) {
    int size = board.numRows();
    while (true) {
        string response = toUpperCase(getLine("Enter " + integerToString(size * size) + " letters: "));
        if (response.length() >= size * size) {
            int idx = 0;
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    board[r][c] = response[idx++];
                }
            }
            break;
        }
        cout << "Too short. Try again please";
    }
}

// Post-Condition: Fills the board with randomly shuffled and rolled cubes.
void setUpRandomBoard(Grid<char>& board) {
    const string* cubes = STANDARD_CUBES;
    int size = board.numRows();
    int numCubes = size * size;

    Vector<string> cubeVec;
    for (int i = 0; i < numCubes; i++) cubeVec.add(cubes[i]);

    for (int i = 0; i < numCubes; i++) {
        int r = randomInteger(i, numCubes - 1);
        swap(cubeVec[i], cubeVec[r]);
    }

    int idx = 0;
    for (int r = 0; r < size; r++) {
        for (int c = 0; c < size; c++) {
            board[r][c] = cubeVec[idx++][randomInteger(0, 5)];
        }
    }
}

// Post-Condition: Draws the initial board and labels each cube with its letter.
void drawInitialBoard(Grid<char>& board) {
    int size = board.numRows();
    drawBoard(size, size);
    labelAllCubes(board);
}

void labelAllCubes(Grid<char>& board) {
    for (int r = 0; r < board.numRows(); r++) {
        for (int c = 0; c < board.numCols(); c++) {
            labelCube(r, c, board[r][c]);
        }
    }
}

// Post-Condition: Allows the human to enter words, validates them and records valid words.
void humanTurn(Grid<char>& board, Lexicon& english, Set<string>& humanWords) {
    cout << "Your turn! Enter words (or Enter to stop) ";
    while (true) {
        string word = toUpperCase(getLine("Word: "));
        if (word.empty()) break;
        if (word.length() < 4 || humanWords.contains(word) || !english.contains(word)) {
            cout << "Invalid word.";
        }
        else if (!wordExistsOnBoard(word, board)) {
            cout << "Not on board.";
        }
        else {
            humanWords.add(word);
            recordWordForPlayer(word, HUMAN);
        }
    }
}

// Post-Condition: Returns true if the word can be constructed on the board.
bool wordExistsOnBoard(string word, Grid<char>& board) {
    for (int r = 0; r < board.numRows(); r++) {
        for (int c = 0; c < board.numCols(); c++) {
            Grid<bool> visited(board.numRows(), board.numCols());
            if (findWordFromSquare(word, board, r, c, 0, visited)) return true;
        }
    }
    return false;
}

// Post-Condition: Recursively checks if the word can be formed starting from a specific cell.
bool findWordFromSquare(string word, Grid<char>& board, int row, int col, 
    int idx, Grid<bool>& visited) {

    if (!board.inBounds(row, col) || visited[row][col] || 
        board[row][col] != word[idx]) return false;

    visited[row][col] = true;
    highlightCube(row, col, true);

    if (idx == word.length() - 1) {
        pause(500);
        highlightCube(row, col, false);
        return true;
    }

    for (int dr = -1; dr <= 1; dr++) {
        for (int dc = -1; dc <= 1; dc++) {
            if (dr != 0 || dc != 0) {
                if (findWordFromSquare(word, board, row + dr, col + dc,
                    idx + 1, visited)) {
                    highlightCube(row, col, false);
                    return true;
                }
            }
        }
    }
    visited[row][col] = false;
    highlightCube(row, col, false);

    return false;
}

// Post-Condition: Finds and records all valid words the computer can discover that the human missed.
void computerTurn(Grid<char>& board, Lexicon& english, Set<string>& humanWords) {
    Set<string> computerWords;
    for (int r = 0; r < board.numRows(); r++) {
        for (int c = 0; c < board.numCols(); c++) {
            Grid<bool> visited(board.numRows(), board.numCols());
            findAllWords(board, english, humanWords, computerWords, r, c, "", visited);
        }
    }
    displayScores(humanWords, computerWords);
}

// Post-Condition: Recursively searches for all valid words starting from a given cell.
void findAllWords(Grid<char>& board, Lexicon& english, Set<string>& humanWords, Set<string>& computerWords, 
    int row, int col, string prefix, Grid<bool>& visited) {

    if (!board.inBounds(row, col) || visited[row][col]) return;

    prefix += board[row][col];
    if (!english.containsPrefix(prefix)) return;

    visited[row][col] = true;

    if (prefix.length() >= 4 && english.contains(prefix) && !humanWords.contains(prefix) 
        && !computerWords.contains(prefix)) {
        computerWords.add(prefix);
        recordWordForPlayer(prefix, COMPUTER);
    }

    for (int dr = -1; dr <= 1; dr++) {
        for (int dc = -1; dc <= 1; dc++) {
            if (dr != 0 || dc != 0) {
                findAllWords(board, english, humanWords, computerWords, row + dr, col + dc, prefix, visited);
            }
        }
    }
    visited[row][col] = false;
}

// Post-Condition: Displays the final scores for the human and the computer, and announces the winner.
void displayScores(const Set<string>& humanWords, const Set<string>& computerWords) {
    int humanScore = calculateScore(humanWords);
    int computerScore = calculateScore(computerWords);
    cout << "\nScores:" << endl;
    cout << "You: " << humanScore << " points" << endl;
    cout << "Computer: " << computerScore << " points" << endl;
    if (humanScore > computerScore) cout << "You win!" << endl;
    else if (humanScore < computerScore) cout << "I win!" << endl;
    else cout << "It's a tie!" << endl;
}

// Post-Condition: Calculates and returns the total score for a set of words.
int calculateScore(const Set<string>& words) {
    int score = 0;
    for (string word : words) {
        score += word.length() - 3;
    }
    return score;
}

// Post-Condition: Let's the user play again and again.
void replay() {
    if (getYesOrNo("Would you like to play again? ")) {
        playGame();
    }
    else {
        cout << "Thanks for playing!" << endl;
    }
}