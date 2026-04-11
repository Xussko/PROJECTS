using namespace std;
#include <sys/types.h>
#include <sys/stat.h>
#include <sys/mman.h>
#include <fcntl.h>
#include <unistd.h>
#include "imdb.h"

const char *const imdb::kActorFileName = "actordata";
const char *const imdb::kMovieFileName = "moviedata";

imdb::imdb(const string& directory)
{
  const string actorFileName = directory + "/" + kActorFileName;
  const string movieFileName = directory + "/" + kMovieFileName;
  
  actorFile = acquireFileMap(actorFileName, actorInfo);
  movieFile = acquireFileMap(movieFileName, movieInfo);
}

bool imdb::good() const
{
  return !( (actorInfo.fd == -1) || 
	    (movieInfo.fd == -1) ); 
}

bool imdb::getCredits(const string& player, vector<film>& films) const { 
    films.clear();
    
    int numActors = *(int*)actorFile;
    int* offsets = (int*)((char*)actorFile + 4);
    
    int low = 0, high = numActors - 1;
    while (low <= high) {
        int mid = (low + high) / 2;
        char* actorRecord = (char*)actorFile + offsets[mid];
        
        string actorName(actorRecord);
        int cmp = player.compare(actorName);
        
        if (cmp == 0) {
            char* p = actorRecord + actorName.size() + 1;
            
            if ((actorName.size() + 1) % 2 == 1) p++;
            
            short numMovies = *(short*)p;
            p += 2;
            
            if (((long)p % 4) != 0) p += 2;

            int* movieOffsets = (int*)p;
            for (int i = 0; i < numMovies; i++) {
                char* movieRecord = (char*)movieFile + movieOffsets[i];
                
                string title(movieRecord);
                char* mp = movieRecord + title.size() + 1;
                unsigned char yearByte = (unsigned char)*mp;
                
                film f;
                f.title = title;
                f.year = 1900 + yearByte;
                films.push_back(f);
            }
            return true;
        }
        else if (cmp < 0) high = mid - 1;
        else low = mid + 1;
    }
    
    return false;
}
bool imdb::getCast(const film& movie, vector<string>& players) const { 
    players.clear();
    
    int numMovies = *(int*)movieFile;
    int* offsets = (int*)((char*)movieFile + 4);
    
    int low = 0, high = numMovies - 1;
    while (low <= high) {
        int mid = (low + high) / 2;
        char* movieRecord = (char*)movieFile + offsets[mid];
        
        string title(movieRecord);
        char* p = movieRecord + title.size() + 1;
        unsigned char yearByte = (unsigned char)*p;
        
        film current;
        current.title = title;
        current.year = 1900 + yearByte;
        
        if (movie == current) {
            p++; 
            
            int bytesUsed = title.size() + 1 + 1;
            if (bytesUsed % 2 == 1) p++;
            
            short numActors = *(short*)p;
            p += 2;
            
            if (((long)p % 4) != 0) p += 2;
            
            int* actorOffsets = (int*)p;
            for (int i = 0; i < numActors; i++) {
                char* actorRecord = (char*)actorFile + actorOffsets[i];
                string actorName(actorRecord);
                players.push_back(actorName);
            }
            return true;
        }
        else if (movie < current) high = mid - 1;
        else low = mid + 1;
    }
    
    return false;
}

imdb::~imdb()
{
  releaseFileMap(actorInfo);
  releaseFileMap(movieInfo);
}

// ignore everything below... it's all UNIXy stuff in place to make a file look like
// an array of bytes in RAM.. 
const void *imdb::acquireFileMap(const string& fileName, struct fileInfo& info)
{
  struct stat stats;
  stat(fileName.c_str(), &stats);
  info.fileSize = stats.st_size;
  info.fd = open(fileName.c_str(), O_RDONLY);
  return info.fileMap = mmap(0, info.fileSize, PROT_READ, MAP_SHARED, info.fd, 0);
}

void imdb::releaseFileMap(struct fileInfo& info)
{
  if (info.fileMap != NULL) munmap((char *) info.fileMap, info.fileSize);
  if (info.fd != -1) close(info.fd);
}
