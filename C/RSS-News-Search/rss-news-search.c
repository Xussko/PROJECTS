#include <assert.h>
#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include <curl/curl.h>

#include "bool.h"
#include "vector.h"
#include "hashset.h"
#include "html-utils.h"
#include "streamtokenizer.h"
#include "url.h"

typedef struct {
  char *title;     
  char *url;        
  int count;        
} article;

typedef struct {
  char *word;         
  vector articles;      
} wordIndex;

typedef struct {
  char *server;      
  char *title;         
} serverTitle;

typedef struct {
  hashset *indices;
  const char *articleTitle;
  const char *articleURL;
} indexUpdateInfo;

static const signed long kHashMultiplier = -1664117991L;

static int StringHash(const void *elemAddr, int numBuckets) {
  char *s = *(char **)elemAddr; 
  unsigned long hashcode = 0;
  
  for (int i = 0; i < strlen(s); i++) {
    hashcode = hashcode * kHashMultiplier + tolower(s[i]);
  }
  
  return hashcode % numBuckets;
}

static int StringCmp(const void *elemAddr1, const void *elemAddr2) {
  char *s1 = *(char **)elemAddr1;
  char *s2 = *(char **)elemAddr2;
  return strcasecmp(s1, s2);
}

static void StringFree(void *elemAddr) {
  char *s = *(char **)elemAddr;
  free(s);
}

static int WordIndexHash(const void *elemAddr, int numBuckets) {
  wordIndex *wi = (wordIndex *)elemAddr;
  unsigned long hashcode = 0;
  
  for (int i = 0; i < strlen(wi->word); i++) {
    hashcode = hashcode * kHashMultiplier + tolower(wi->word[i]);
  }
  
  return hashcode % numBuckets;
}

static int WordIndexCmp(const void *elemAddr1, const void *elemAddr2) {
  wordIndex *wi1 = (wordIndex *)elemAddr1;
  wordIndex *wi2 = (wordIndex *)elemAddr2;
  return strcasecmp(wi1->word, wi2->word);
}

static void WordIndexFree(void *elemAddr) {
  wordIndex *wi = (wordIndex *)elemAddr;
  free(wi->word);
  VectorDispose(&wi->articles);
}

static void ArticleFree(void *elemAddr) {
  article *a = (article *)elemAddr;
  free(a->title);
  free(a->url);
}

static int ArticleCmp(const void *elemAddr1, const void *elemAddr2) {
  article *a1 = (article *)elemAddr1;
  article *a2 = (article *)elemAddr2;
  return a2->count - a1->count; 
}

static int ServerTitleHash(const void *elemAddr, int numBuckets) {
  serverTitle *st = (serverTitle *)elemAddr;
  unsigned long hashcode = 0;

  for (int i = 0; i < strlen(st->server); i++) {
    hashcode = hashcode * kHashMultiplier + tolower(st->server[i]);
  }
  for (int i = 0; i < strlen(st->title); i++) {
    hashcode = hashcode * kHashMultiplier + tolower(st->title[i]);
  }
  
  return hashcode % numBuckets;
}

static int ServerTitleCmp(const void *elemAddr1, const void *elemAddr2) {
  serverTitle *st1 = (serverTitle *)elemAddr1;
  serverTitle *st2 = (serverTitle *)elemAddr2;
  
  int serverCmp = strcasecmp(st1->server, st2->server);
  if (serverCmp != 0) return serverCmp;
  
  return strcasecmp(st1->title, st2->title);
}

static void ServerTitleFree(void *elemAddr) {
  serverTitle *st = (serverTitle *)elemAddr;
  free(st->server);
  free(st->title);
}

static void ExtractServer(const char *url, char *server, int maxLen) {
  const char *start = strstr(url, "://");
  if (start == NULL) {
    start = url;
  } else {
    start += 3; 
  }
  
  const char *end = strchr(start, '/');
  int len;
  if (end == NULL) {
    len = strlen(start);
  } else {
    len = end - start;
  }
  
  if (len >= maxLen) len = maxLen - 1;
  strncpy(server, start, len);
  server[len] = '\0';
}

static void Welcome(const char *welcomeTextFileName);
static void BuildIndices(const char *feedsFileName, hashset *stopWords, 
                         hashset *indices, hashset *seenURLs, hashset *seenServerTitles);
static void ProcessFeed(const char *remoteDocumentName, hashset *stopWords,
                       hashset *indices, hashset *seenURLs, hashset *seenServerTitles);
static void PullAllNewsItems(FILE *dataStream, hashset *stopWords,
                            hashset *indices, hashset *seenURLs, hashset *seenServerTitles);
static bool GetNextItemTag(streamtokenizer *st);
static void ProcessSingleNewsItem(streamtokenizer *st, hashset *stopWords,
                                  hashset *indices, hashset *seenURLs, hashset *seenServerTitles);
static void ExtractElement(streamtokenizer *st, const char *htmlTag,
                           char dataBuffer[], int bufferLength);
static void ParseArticle(const char *articleTitle,
                         const char *articleDescription,
                         const char *articleURL, hashset *stopWords,
                         hashset *indices, hashset *seenURLs, hashset *seenServerTitles);
static void ScanArticle(streamtokenizer *st, const char *articleTitle,
                        const char *unused, const char *articleURL,
                        hashset *stopWords, hashset *indices,
                        hashset *seenURLs, hashset *seenServerTitles);
static void QueryIndices(hashset *stopWords, hashset *indices);
static void ProcessResponse(const char *word, hashset *stopWords, 
                           hashset *indices);
static bool WordIsWellFormed(const char *word);

static const char *const kNewLineDelimiters = "\r\n";
static const char *const kWelcomeTextFile = "data/welcome.txt";
static const char *const kDefaultFeedsFile = "data/test.txt";
static const char *const kStopWordsFile = "data/stop-words.txt";
static const char *const kFilePrefix = "file://";
static const char *const kTextDelimiters =
    " \t\n\r\b!@$%^*()_+={[}]|\\'\":;/?.>,<~`";

static void LoadStopWords(const char *stopWordsFile, hashset *stopWords) {
  FILE *infile;
  streamtokenizer st;
  char word[1024];
  
  printf("Loading stop words from %s...", stopWordsFile);
  fflush(stdout);
  
  infile = fopen(stopWordsFile, "r");
  assert(infile != NULL);
  
  STNew(&st, infile, kNewLineDelimiters, true);
  while (STNextToken(&st, word, sizeof(word))) {
    char *stopWord = strdup(word);
    HashSetEnter(stopWords, &stopWord);
  }
  
  STDispose(&st);
  fclose(infile);
  
  printf(" done. [%d stop words loaded]\n", HashSetCount(stopWords));
}

static void UpdateMainIndex(void *elemAddr, void *auxData) {
  wordIndex *tempWord = (wordIndex *)elemAddr;
  indexUpdateInfo *info = (indexUpdateInfo *)auxData;
  
  article *tempArticle = VectorNth(&tempWord->articles, 0);
  wordIndex *existing = HashSetLookup(info->indices, tempWord);
  
  if (existing == NULL) {
    wordIndex newWord;
    newWord.word = strdup(tempWord->word);
    VectorNew(&newWord.articles, sizeof(article), ArticleFree, 4);
    
    article art;
    art.title = strdup(info->articleTitle);
    art.url = strdup(info->articleURL);
    art.count = tempArticle->count;
    VectorAppend(&newWord.articles, &art);
    
    HashSetEnter(info->indices, &newWord);
  } else {
    article art;
    art.title = strdup(info->articleTitle);
    art.url = strdup(info->articleURL);
    art.count = tempArticle->count;
    VectorAppend(&existing->articles, &art);
  }
}

static void WordCountFree(void *elemAddr, void *auxData) {
  wordIndex *wi = (wordIndex *)elemAddr;
  free(wi->word);
  VectorDispose(&wi->articles);
}

int main(int argc, char **argv) {
  setbuf(stdout, NULL);
  curl_global_init(CURL_GLOBAL_DEFAULT);
  
  Welcome(kWelcomeTextFile);
  
  hashset stopWords;
  HashSetNew(&stopWords, sizeof(char *), 1009, StringHash, StringCmp, StringFree);
  LoadStopWords(kStopWordsFile, &stopWords);
  
  hashset indices;
  HashSetNew(&indices, sizeof(wordIndex), 10007, WordIndexHash, WordIndexCmp, WordIndexFree);
  
  hashset seenURLs;
  HashSetNew(&seenURLs, sizeof(char *), 10007, StringHash, StringCmp, StringFree);
  
  hashset seenServerTitles;
  HashSetNew(&seenServerTitles, sizeof(serverTitle), 10007, ServerTitleHash, ServerTitleCmp, ServerTitleFree);
  
  BuildIndices((argc == 1) ? kDefaultFeedsFile : argv[1], 
               &stopWords, &indices, &seenURLs, &seenServerTitles);
  QueryIndices(&stopWords, &indices);
  
  HashSetDispose(&stopWords);
  HashSetDispose(&indices);
  HashSetDispose(&seenURLs);
  HashSetDispose(&seenServerTitles);
  
  curl_global_cleanup();
  return 0;
}

size_t SavePage(char *ptr, size_t size, size_t nmemb, void *data) {
  return fprintf((FILE *)data, "%s", ptr);
}

static FILE *RemoveCData(const char *tmpFile) {
  FILE *inp = fopen(tmpFile, "rb");
  fseek(inp, 0, SEEK_END);
  long fsize = ftell(inp);
  fseek(inp, 0, SEEK_SET); /* same as rewind(f); */
  char *contents = malloc(fsize + 1);
  long read = fread(contents, 1, fsize, inp);
  assert(fsize == read);
  fclose(inp);
  FILE *out = fopen(tmpFile, "w");
  bool inside_cdata = false;
  for (int i = 0; i < fsize; ++i) {
    if (strncasecmp(contents + i, "<![CDATA[", strlen("<![CDATA[")) == 0) {
      inside_cdata = true;
      i += strlen("<![CDATA[") - 1;
    } else if (inside_cdata && strncmp(contents + i, "]]>", 3) == 0) {
      inside_cdata = false;
      i += 2;
    } else {
      fprintf(out, "%c", contents[i]);
    }
  }
  fclose(out);
  free(contents);
  return fopen(tmpFile, "r");
}

static FILE *FetchURL(const char *path, const char *tmpFile) {
  FILE *tmpDoc = fopen(tmpFile, "w");
  CURL *curl;
  CURLcode res;
  curl = curl_easy_init();
  curl_easy_setopt(curl, CURLOPT_VERBOSE, 0L);
  curl_easy_setopt(curl, CURLOPT_URL, path);
  curl_easy_setopt(curl, CURLOPT_FOLLOWLOCATION, 1L);
  curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, SavePage);
  curl_easy_setopt(curl, CURLOPT_WRITEDATA, tmpDoc);
  res = curl_easy_perform(curl);
  fclose(tmpDoc);
  curl_easy_cleanup(curl);
  if (res != CURLE_OK) {
    return NULL;
  }
  return RemoveCData(tmpFile);
}

static void Welcome(const char *welcomeTextFileName) {
  FILE *infile;
  streamtokenizer st;
  char buffer[1024];

  infile = fopen(welcomeTextFileName, "r");
  assert(infile != NULL);

  STNew(&st, infile, kNewLineDelimiters, true);
  while (STNextToken(&st, buffer, sizeof(buffer))) {
    printf("%s\n", buffer);
  }

  printf("\n");
  STDispose(&st); // remember that STDispose doesn't close the file, since STNew
                  // doesn't open one..
  fclose(infile);
}

static void BuildIndices(const char *feedsFileName, hashset *stopWords,
                        hashset *indices, hashset *seenURLs, hashset *seenServerTitles) {
  FILE *infile;
  streamtokenizer st;
  char remoteFileName[1024];

  infile = fopen(feedsFileName, "r");
  assert(infile != NULL);
  STNew(&st, infile, kNewLineDelimiters, true);
  while (STSkipUntil(&st, ":") != EOF) {
    STSkipOver(&st, ": ");
    STNextToken(&st, remoteFileName, sizeof(remoteFileName));
    ProcessFeed(remoteFileName, stopWords, indices, seenURLs, seenServerTitles);
  }

  STDispose(&st);
  fclose(infile);
  printf("\n");
}

static void ProcessFeedFromFile(char *fileName, hashset *stopWords,
                                hashset *indices, hashset *seenURLs, hashset *seenServerTitles) {
  FILE *infile;
  streamtokenizer st;
  char articleDescription[1024];
  articleDescription[0] = '\0';
  
  infile = fopen((const char *)fileName, "r");
  assert(infile != NULL);
  STNew(&st, infile, kTextDelimiters, true);
  ScanArticle(&st, (const char *)fileName, articleDescription,
              (const char *)fileName, stopWords, indices, seenURLs, seenServerTitles);
  STDispose(&st);
  fclose(infile);
}

static void ProcessFeed(const char *remoteDocumentName, hashset *stopWords,
                       hashset *indices, hashset *seenURLs, hashset *seenServerTitles) {
  if (!strncmp(kFilePrefix, remoteDocumentName, strlen(kFilePrefix))) {
    ProcessFeedFromFile((char *)remoteDocumentName + strlen(kFilePrefix),
                       stopWords, indices, seenURLs, seenServerTitles);
    return;
  }

  FILE *tmpFeed = FetchURL(remoteDocumentName, "tmp_feed");
  PullAllNewsItems(tmpFeed, stopWords, indices, seenURLs, seenServerTitles);
  fclose(tmpFeed);
}

static void PullAllNewsItems(FILE *dataStream, hashset *stopWords,
                            hashset *indices, hashset *seenURLs, hashset *seenServerTitles) {
  streamtokenizer st;
  STNew(&st, dataStream, kTextDelimiters, false);
  while (GetNextItemTag(&st)) {
    ProcessSingleNewsItem(&st, stopWords, indices, seenURLs, seenServerTitles);
  }
  STDispose(&st);
}

static const char *const kItemTagPrefix = "<item";
static bool GetNextItemTag(streamtokenizer *st) {
  char htmlTag[1024];
  while (GetNextTag(st, htmlTag, sizeof(htmlTag))) {
    if (strncasecmp(htmlTag, kItemTagPrefix, strlen(kItemTagPrefix)) == 0) {
      return true;
    }
  }
  return false;
}

static const char *const kItemEndTag = "</item>";
static const char *const kTitleTagPrefix = "<title";
static const char *const kDescriptionTagPrefix = "<description";
static const char *const kLinkTagPrefix = "<link";
static void ProcessSingleNewsItem(streamtokenizer *st, hashset *stopWords,
                                  hashset *indices, hashset *seenURLs, hashset *seenServerTitles) {
  char htmlTag[1024];
  char articleTitle[1024];
  char articleDescription[1024];
  char articleURL[1024];
  articleTitle[0] = articleDescription[0] = articleURL[0] = '\0';

  while (GetNextTag(st, htmlTag, sizeof(htmlTag)) &&
         (strcasecmp(htmlTag, kItemEndTag) != 0)) {
    if (strncasecmp(htmlTag, kTitleTagPrefix, strlen(kTitleTagPrefix)) == 0) {
      ExtractElement(st, htmlTag, articleTitle, sizeof(articleTitle));
    }
    if (strncasecmp(htmlTag, kDescriptionTagPrefix,
                    strlen(kDescriptionTagPrefix)) == 0)
      ExtractElement(st, htmlTag, articleDescription,
                     sizeof(articleDescription));
    if (strncasecmp(htmlTag, kLinkTagPrefix, strlen(kLinkTagPrefix)) == 0)
      ExtractElement(st, htmlTag, articleURL, sizeof(articleURL));
  }

  if (strncmp(articleURL, "", sizeof(articleURL)) == 0)
    return;
  ParseArticle(articleTitle, articleDescription, articleURL,
              stopWords, indices, seenURLs, seenServerTitles);
}

static void ExtractElement(streamtokenizer *st, const char *htmlTag,
                           char dataBuffer[], int bufferLength) {
  assert(htmlTag[strlen(htmlTag) - 1] == '>');
  if (htmlTag[strlen(htmlTag) - 2] == '/')
    return; // e.g. <description/> would state that a description is not being
            // supplied
  STNextTokenUsingDifferentDelimiters(st, dataBuffer, bufferLength, "<");
  RemoveEscapeCharacters(dataBuffer);
  if (dataBuffer[0] == '<')
    strcpy(dataBuffer, ""); // e.g. <description></description> also means
                            // there's no description
  STSkipUntil(st, ">");
  STSkipOver(st, ">");
}

static void ParseArticle(const char *articleTitle,
                         const char *articleDescription,
                         const char *articleURL, hashset *stopWords,
                         hashset *indices, hashset *seenURLs, hashset *seenServerTitles) {
  FILE *tmpDoc = FetchURL(articleURL, "tmp_doc");
  if (tmpDoc == NULL) {
    printf("Unable to fetch URL: %s\n", articleURL);
    return;
  }
  printf("Scanning \"%s\"\n", articleTitle);
  streamtokenizer st;
  STNew(&st, tmpDoc, kTextDelimiters, false);
  ScanArticle(&st, articleTitle, articleDescription, articleURL,
             stopWords, indices, seenURLs, seenServerTitles);
  STDispose(&st);
  fclose(tmpDoc);
}

static void ScanArticle(streamtokenizer *st, const char *articleTitle,
                        const char *unused, const char *articleURL,
                        hashset *stopWords, hashset *indices,
                        hashset *seenURLs, hashset *seenServerTitles) {
  char *urlPtr = (char *)articleURL;
  if (HashSetLookup(seenURLs, &urlPtr) != NULL) {
    printf("\t[Skipping duplicate article - same URL]\n");
    return;
  }
  
  char server[1024];
  ExtractServer(articleURL, server, sizeof(server));
  
  serverTitle checkST;
  checkST.server = server;
  checkST.title = (char *)articleTitle;
  
  if (HashSetLookup(seenServerTitles, &checkST) != NULL) {
    printf("\t[Skipping duplicate article - same server+title]\n");
    return;
  }

  char *newURL = strdup(articleURL);
  HashSetEnter(seenURLs, &newURL);
  
  serverTitle newST;
  newST.server = strdup(server);
  newST.title = strdup(articleTitle);
  HashSetEnter(seenServerTitles, &newST);
  
  hashset wordCounts;
  HashSetNew(&wordCounts, sizeof(wordIndex), 1009, WordIndexHash, WordIndexCmp, NULL);
  
  int numWords = 0;
  char word[1024];
  char longestWord[1024] = {'\0'};
  
  while (STNextToken(st, word, sizeof(word))) {
    if (strcasecmp(word, "<") == 0) {
      SkipIrrelevantContent(st); 
    } else {
      RemoveEscapeCharacters(word);
      if (WordIsWellFormed(word)) {
        numWords++;
        if (strlen(word) > strlen(longestWord))
          strcpy(longestWord, word);
        char *wordPtr = word;
        if (HashSetLookup(stopWords, &wordPtr) != NULL) {
          continue; 
        }
        
        wordIndex temp;
        temp.word = word;
        
        wordIndex *existing = HashSetLookup(&wordCounts, &temp);
        if (existing == NULL) {
          wordIndex newWord;
          newWord.word = strdup(word);
          VectorNew(&newWord.articles, sizeof(article), ArticleFree, 4);
          
          article art;
          art.title = strdup(articleTitle);
          art.url = strdup(articleURL);
          art.count = 1;
          VectorAppend(&newWord.articles, &art);
          
          HashSetEnter(&wordCounts, &newWord);
        } else {
          article *art = VectorNth(&existing->articles, 0);
          art->count++;
        }
      }
    }
  }
  
  indexUpdateInfo updateInfo;
  updateInfo.indices = indices;
  updateInfo.articleTitle = articleTitle;
  updateInfo.articleURL = articleURL;
  
  HashSetMap(&wordCounts, UpdateMainIndex, &updateInfo);
  HashSetMap(&wordCounts, WordCountFree, NULL);
  HashSetDispose(&wordCounts);
  
  printf("\tWe counted %d well-formed words [including duplicates].\n", numWords);
  printf("\tThe longest word scanned was \"%s\".", longestWord);
  if (strlen(longestWord) >= 15 && (strchr(longestWord, '-') == NULL))
    printf(" [Ooooo... long word!]");
  printf("\n");
}

static void QueryIndices(hashset *stopWords, hashset *indices) {
  char response[1024];
  while (true) {
    printf("Please enter a single search term [enter to break]: ");
    fgets(response, sizeof(response), stdin);
    response[strlen(response) - 1] = '\0';
    if (strcasecmp(response, "") == 0)
      break;
    ProcessResponse(response, stopWords, indices);
  }
}

static void ProcessResponse(const char *word, hashset *stopWords, 
                           hashset *indices) {
  if (!WordIsWellFormed(word)) {
    printf("\tWe won't be allowing words like \"%s\" into our set of indices.\n",
           word);
    return;
  }

  char *wordPtr = (char *)word;
  if (HashSetLookup(stopWords, &wordPtr) != NULL) {
    printf("\tToo common a word to be taken seriously. Try something more specific.\n");
    return;
  }
  
  wordIndex searchKey;
  searchKey.word = (char *)word;
  
  wordIndex *found = HashSetLookup(indices, &searchKey);
  
  if (found == NULL) {
    printf("None of today's news articles contain the word \"%s\".\n", word);
    return;
  }
  int numArticles = VectorLength(&found->articles);
  
  VectorSort(&found->articles, ArticleCmp);
  int numToDisplay = numArticles < 10 ? numArticles : 10;
  
  for (int i = 0; i < numToDisplay; i++) {
    article *art = VectorNth(&found->articles, i);
    printf("%d.) \"%s\" [search term occurs %d time%s]\n",
           i + 1,
           art->title,
           art->count,
           art->count == 1 ? "" : "s");
    printf("\"%s\"\n", art->url);
  }
}

static bool WordIsWellFormed(const char *word) {
  int i;
  if (strlen(word) == 0)
    return true;
  if (!isalpha((int)word[0]))
    return false;
  for (i = 1; i < strlen(word); i++)
    if (!isalnum((int)word[i]) && (word[i] != '-'))
      return false;

  return true;
}