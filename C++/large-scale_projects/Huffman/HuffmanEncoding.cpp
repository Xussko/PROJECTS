/**********************************************************
 * File: HuffmanEncoding.cpp
 *
 * Implementation of the functions from HuffmanEncoding.h.
 * Most (if not all) of the code that you write for this
 * assignment will go into this file.
 */

#include "HuffmanEncoding.h"

// Post-Condition: Map with characters and their respective frequencies
Map<ext_char, int> getFrequencyTable(istream& file) {
	Map<ext_char, int> frequencies;
	char ch;
	while (file.get(ch)) {
		ext_char extChar = ch;
		frequencies[extChar]++;
	}
	frequencies[PSEUDO_EOF] = 1;
	return frequencies;	
}

// Post-Condition: Tree from frequency table, where every char is a leaf node
Node* buildEncodingTree(Map<ext_char, int>& frequencies) {
	PriorityQueue<Node*> pq;
	for (ext_char ch : frequencies) {
		Node* leaf = new Node;
		leaf->character = ch;
		leaf->weight = frequencies[ch];
		leaf->zero = NULL;
		leaf->one = NULL;
		pq.enqueue(leaf, leaf->weight);
	}

	if (pq.size() == 1) {
		Node* single = pq.dequeue();
		Node* root = new Node;
		root->character = NOT_A_CHAR;
		root->weight = single->weight;
		root->zero = single;
		root->one = NULL;
		return root;
	}
	while (pq.size() > 1) {
		Node* first = pq.dequeue();
		Node* second = pq.dequeue();

		Node* parent = new Node;
		parent->character = NOT_A_CHAR;
		parent->weight = first->weight + second->weight;
		parent->zero = first;
		parent->one = second;

		pq.enqueue(parent, parent->weight);
	}
	return pq.dequeue();
}

void freeTree(Node* root) {
	if (root == NULL) return;
	freeTree(root->zero);
	freeTree(root->one);
	delete root;
}

// Post-Condition: Recursively builds encoding table by tracking bit paths to leaves
void buildEncodingTableHelper(Node* node, string path, Map<ext_char, string>& table) {
	if (!node) return;

	if (!node->zero && !node->one) {
		table[node->character] = path.empty() ? "0" : path;
		return;
	}

	if (node->zero) {
		buildEncodingTableHelper(node->zero, path + "0", table);
	}
	if (node->one) {
		buildEncodingTableHelper(node->one, path + "1", table);
	}
}

// Post-Condition: Map with characters and their respective bit string encoding
Map<ext_char, string> buildEncodingTable(Node* root) {
	Map<ext_char, string> encodingTable;
	buildEncodingTableHelper(root, "", encodingTable);
	return encodingTable;
}

// Post-Condition: Writes the bits of a given bit string to the output stream
void writeBits(obstream& out, string& bits) {
	for (char bit : bits) {
		out.writeBit(bit == '1' ? 1 : 0);
	}
}

// Post-Condition: Encodes input characters with the encoding tree
void encodeFile(istream& infile, Node* encodingTree, obstream& outfile) {
	Map<ext_char, string> encodingTable = buildEncodingTable(encodingTree);

	char ch;
	while (infile.get(ch)) {
		writeBits(outfile, encodingTable[ext_char(ch)]);
	}

	writeBits(outfile, encodingTable[PSEUDO_EOF]);
}

// Post-Condition: Decodes bits to the respective characters
void decodeFile(ibstream& infile, Node* encodingTree, ostream& file) {
	if (!encodingTree) return;
	Node* curr = encodingTree;

	int bit = infile.readBit();
	while (bit != -1) {
		if (bit == 0) {
			if (!curr->zero) error("Invalid bit sequence");
			curr = curr->zero;
		}
		else if (bit == 1) {
			if (!curr->one) error("Invalid bit sequence");
			curr = curr->one;
		}

		if (curr && !curr->zero && !curr->one) {
			if (curr->character == PSEUDO_EOF) break;
			file.put(curr->character);
			curr = encodingTree;  
		}

		bit = infile.readBit();
	}
}

// I didn't change this
/* Function: writeFileHeader
 * Usage: writeFileHeader(output, frequencies);
 * --------------------------------------------------------
 * Writes a table to the front of the specified output file
 * that contains information about the frequencies of all of
 * the letters in the input text.  This information can then
 * be used to decompress input files once they've been
 * compressed.
 *
 * This function is provided for you.  You are free to modify
 * it if you see fit, but if you do you must also update the
 * readFileHeader function defined below this one so that it
 * can properly read the data back.
 */
void writeFileHeader(obstream& outfile, Map<ext_char, int>& frequencies) {
	/* The format we will use is the following:
	 *
	 * First number: Total number of characters whose frequency is being
	 *               encoded.
	 * An appropriate number of pairs of the form [char][frequency][space],
	 * encoding the number of occurrences.
	 *
	 * No information about PSEUDO_EOF is written, since the frequency is
	 * always 1.
	 */
	 
	/* Verify that we have PSEUDO_EOF somewhere in this mapping. */
	if (!frequencies.containsKey(PSEUDO_EOF)) {
		error("No PSEUDO_EOF defined.");
	}
	
	/* Write how many encodings we're going to have.  Note the space after
	 * this number to ensure that we can read it back correctly.
	 */
	outfile << frequencies.size() - 1 << ' ';
	
	/* Now, write the letter/frequency pairs. */
	foreach (ext_char ch in frequencies) {
		/* Skip PSEUDO_EOF if we see it. */
		if (ch == PSEUDO_EOF) continue;
		
		/* Write out the letter and its frequency. */
		outfile << char(ch) << frequencies[ch] << ' ';
	}
}

// I didn't change this 
/* Function: readFileHeader
 * Usage: Map<ext_char, int> freq = writeFileHeader(input);
 * --------------------------------------------------------
 * Reads a table to the front of the specified input file
 * that contains information about the frequencies of all of
 * the letters in the input text.  This information can then
 * be used to reconstruct the encoding tree for that file.
 *
 * This function is provided for you.  You are free to modify
 * it if you see fit, but if you do you must also update the
 * writeFileHeader function defined before this one so that it
 * can properly write the data.
 */
Map<ext_char, int> readFileHeader(ibstream& infile) {
	/* This function inverts the mapping we wrote out in the
	 * writeFileHeader function before.  If you make any
	 * changes to that function, be sure to change this one
	 * too!
	 */
	Map<ext_char, int> result;
	
	/* Read how many values we're going to read in. */
	int numValues;
	infile >> numValues;
	
	/* Skip trailing whitespace. */
	infile.get();
	
	/* Read those values in. */
	for (int i = 0; i < numValues; i++) {
		/* Get the character we're going to read. */
		ext_char ch = infile.get();
		
		/* Get the frequency. */
		int frequency;
		infile >> frequency;
		
		/* Skip the space character. */
		infile.get();
		
		/* Add this to the encoding table. */
		result[ch] = frequency;
	}
	
	/* Add in 1 for PSEUDO_EOF. */
	result[PSEUDO_EOF] = 1;
	return result;
}

void compress(ibstream& infile, obstream& outfile) {
	Map<ext_char, int> frequencies = getFrequencyTable(infile);
	Node* encodingTree = buildEncodingTree(frequencies);
	writeFileHeader(outfile, frequencies);
	infile.rewind();
	encodeFile(infile, encodingTree, outfile);
	freeTree(encodingTree);
}

void decompress(ibstream& infile, ostream& outfile) {
	Map<ext_char, int> frequencies = readFileHeader(infile);
	Node* encodingTree = buildEncodingTree(frequencies);
	decodeFile(infile, encodingTree, outfile);
	freeTree(encodingTree);
}