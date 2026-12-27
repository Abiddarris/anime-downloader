# anime-downloader (`anime-dl`)

A CLI tool to search, inspect, and download anime episodes from `tryembed.site` using AniList IDs.

## Features

- Search anime by title to find AniList IDs
- Inspect available servers and stream qualities before downloading
- Choose preferred servers and resolutions with fallback support
- Download closed captions alongside the video when available
- Customize output filenames with format keys and text transformations
 
---

## Installation

Distributed as a pre-compiled application bundle via Gradle.

1. Go to the [Releases](../../releases) page
2. Download the archive for your platform:
   - `anime-dl-0.10.0.zip`
   - `anime-dl-0.10.0.tar`
3. Extract the archive:

```bash
# ZIP
unzip anime-dl-0.10.0.zip

# TAR
tar -xvf anime-dl-0.10.0.tar
```

4. Run the binary:

```bash
cd anime-dl-0.10.0/bin
./anime-dl --help
```

Add the `bin` directory to your `PATH` for global access.

---

## Requirements

- Java 17+
- [yt-dlp](https://github.com/yt-dlp/yt-dlp) — required for `download`
- [FFmpeg](https://ffmpeg.org/download.html) — required for streams with fake PNG fragments; `download` warns if it is missing

---

## Docker

The repository includes a `Dockerfile` that builds the tool and bundles yt-dlp and FFmpeg:

```bash
git clone https://github.com/Abiddarris/anime-downloader.git
cd anime-downloader
docker build -t anime-dl .
docker run --rm -it -v "$PWD/downloads:/downloads" anime-dl
```

The container opens a shell. To save files into the mounted folder:

```bash
cd /downloads
/anime-dl/bin/anime-dl search "Puella Magi Madoka Magica"
```

```
Search Results for: 'Puella Magi Madoka Magica' (Page 1)

[1] Puella Magi Madoka Magica (TV) [12 eps] (ID: 9756)
    Mahou Shoujo Madoka☆Magica
[2] Puella Magi Madoka Magica the Movie -Walpurgisnacht: Rising- (MOVIE) [1 eps] (ID: 133007)
    Mahou Shoujo Madoka☆Magica: Walpurgis no Kaiten
[3] Puella Magi Madoka Magica the Movie -Rebellion- (MOVIE) [1 eps] (ID: 11981)
    Mahou Shoujo Madoka☆Magica: Hangyaku no Monogatari
[4] Puella Magi Madoka Magica Concept Movie (MOVIE) [1 eps] (ID: 101090)
    Mahou Shoujo Madoka★Magica: Concept Movie
[5] Magia Record: Puella Magi Madoka Magica Side Story (TV) [13 eps] (ID: 104051)
    Magia Record: Mahou Shoujo Madoka☆Magica Gaiden
```

---

## Building from source

Requires JDK 17+.

```bash
./gradlew installDist
./anime-dl/build/install/anime-dl/bin/anime-dl --help
```

---

## Usage

```
Usage: anime-downloader [-hV] [COMMAND]
Download anime from tryembed.site
  -h, --help      Show this help message and exit.
  -V, --version   Print version information and exit.
Commands:
  download  Download an anime episode from tryembed.site
  info      Fetch and display available servers and qualities for an episode
  search    Search for anime on AniList by name or keyword.
```

### search

Find an anime's AniList ID by name or keyword — the usual starting point before `info` or `download`.

```
Usage: anime-downloader search [-hvV] [--connect-timeout=mills] [-p=<page>] [--read-timeout=mills] [--write-timeout=mills] <keyword>
Search for anime on AniList by name or keyword.
      <keyword>              The name or keyword of the anime you want to find.
      --connect-timeout=mills
                             Connection timeout in milliseconds. 0 for no timeout (default: 10000)
  -h, --help                 Show this help message and exit.
  -p, --page=<page>          The page number of search results to display (default: 1).
      --read-timeout=mills   Read timeout in milliseconds. 0 for no timeout (default: 30000)
  -v, --verbose              Enable debug logging
  -V, --version              Print version information and exit.
      --write-timeout=mills  Write timeout in milliseconds. 0 for no timeout (default: 10000)
```

### info

Fetch and display available servers and qualities for an episode without downloading.

```
Usage: anime-downloader info [-hvV] [--connect-timeout=mills] [--read-timeout=mills] [--write-timeout=mills] <animeId> <episodeId>
Fetch and display available servers and qualities for an episode
      <animeId>              AniList anime ID
      <episodeId>            Episode number
      --connect-timeout=mills
                             Connection timeout in milliseconds. 0 for no timeout (default: 10000)
  -h, --help                 Show this help message and exit.
      --read-timeout=mills   Read timeout in milliseconds. 0 for no timeout (default: 30000)
  -v, --verbose              Enable debug logging
  -V, --version              Print version information and exit.
      --write-timeout=mills  Write timeout in milliseconds. 0 for no timeout (default: 10000)
```

### download

Download an episode to local storage.

```
Usage: anime-downloader download [-hSvV] [--[no-]overwrite] [-a=<archive>] [--connect-timeout=mills] [-o=output]
                                 [--read-timeout=mills] [--write-timeout=mills] [-Q=quality]... [-s=serverId]... <animeId>
                                 <episodes>
Download an anime episode from tryembed.site
      <animeId>              AniList anime ID
      <episodes>             Episode number
  -a, --download-archive=<archive>
                             Download only episode not listed in the archive file. Record the episodes of all downloaded episodes
                               in it
      --connect-timeout=mills
                             Connection timeout in milliseconds. 0 for no timeout (default: 10000)
  -h, --help                 Show this help message and exit.
  -o, --output=output        Output file name (default: {romaji_anime_title|english_anime_title|tryembed_anime_title} 
                              #{episode:02}{canonical_episode_title}[ (({canonical_episode_title}))] [[{id}]].{ext})
      --[no-]overwrite       Overwrite existing files (default: --no-overwrite)
  -Q, --quality=quality      Video resolution (e.g. any, worst, best, none, 1080p, 720p, 360p). Can be specified multiple times for
                               fallback (default: any)
      --read-timeout=mills   Read timeout in milliseconds. 0 for no timeout (default: 30000)
  -s, --server=serverId      Server to try, in fallback order (repeatable). 'any' (default) tries all available servers
  -S, --simulate             Do not download the video
  -v, --verbose              Enable debug logging
  -V, --version              Print version information and exit.
      --write-timeout=mills  Write timeout in milliseconds. 0 for no timeout (default: 10000)
```

Quality and server fallback rules:

- Values are tried in the order you give them.
- `any` and `none` must be last for `--server`; `any`, `best`, `worst` and `none` must be last for `--quality`.
- If the list ends with a specific server or resolution, `none` is implied, so nothing else is tried.

Captions provided by the selected server are saved after the video as `<video name>.<caption id>.<format>`.

If the stream uses fake PNG fragments, the downloaded file is remuxed to MP4 with FFmpeg without re-encoding.

#### Output filename formatting

The `-o`/`--output` flag accepts a template string using these placeholders:

| Placeholder                 | Description                                                  |
|-----------------------------|--------------------------------------------------------------|
| `{anime_title}`             | Romaji title from AniList (falls back to the tryembed title) |
| `{romaji_anime_title}`      | Romaji title from AniList (empty if unavailable)             |
| `{english_anime_title}`     | English title from AniList                                   |
| `{native_anime_title}`      | Native title from AniList                                    |
| `{tryembed_anime_title}`    | Title from the tryembed source                               |
| `{episode}`                 | Episode number                                               |
| `{canonical_episode_title}` | Canonical episode title from Kitsu (may be empty)            |
| `{id}`                      | AniList anime ID                                             |
| `{ext}`                     | File extension (resolved automatically)                      |
| `{server_id}`               | Selected server ID                                           |
| `{server_name}`             | Selected server name                                         |
| `{quality}`                 | Selected video quality                                       |

**Transformations**

- **Width:** `{anime_title:20}` — truncates to at most 20 characters
- **Case:** `{anime_title:upper}`, `{anime_title:lower}`
- **Justify:** `{anime_title:<20}` (left), `{anime_title:>20}` (right) — pads or truncates to 20 characters
- **Zero-padding:** `{episode:02}` — pads an integer with leading zeros to the specified width (e.g., `{episode:02}`: `2` → `02`, `{episode:03}`: `2` → `002`)

Transformations can be chained, e.g., `{anime_title:upper:20}`. To include literal curly brackets, double them: `{{` and `}}`.

**Conditional blocks**

Render part of the template only when a placeholder has a value:

```
{condition}[if-block]
{condition}[if-block][else-block]   # else-block is optional
{condition}(if-block)
{condition}(if-block)(else-block)   # else-block is optional
```

- An `if-block` or `else-block` can contain literal text, placeholders, or nested conditionals.
- A second block (`[else-block]` or `(else-block)`) is optional and renders when `condition` is empty/falsy.
- Because `[[` and `((` are escape sequences for literal brackets, use the alternate delimiter when nesting conditionals (e.g., `(...)` inside `[...]`, or vice versa) to avoid parser ambiguity.

Example:

```
{anime_title} #{episode}{canonical_episode_title}[ (({canonical_episode_title}))].{ext}
```

- With title: `K-ON!! #8 (Career!).mp4`
- Without title: `K-ON!! #8.mp4`

With an `else` branch (e.g., preferring the English title, falling back to Romaji):

```
{english_anime_title}[{english_anime_title}][{anime_title}] #{episode}.{ext}
```

- With English title: `K-ON! Season 2 #8.mp4`
- Without English title: `K-ON!! #8.mp4`

**Fallback chains**

For simple fallbacks like the `else` example above, you can use a fallback chain instead by separating placeholders with `|`. It evaluates left to right and uses the first variable with a value:

```
{first|second|...|last}
```

The previous example can be shortened to:

```
{english_anime_title|anime_title} #{episode}.{ext}
```

Transformations are still supported on each branch individually, e.g.:

```
{english_anime_title:upper|anime_title:20|tryembed_anime_title}
```

If `-o` is omitted, the default template is:

```
{romaji_anime_title|english_anime_title|tryembed_anime_title} #{episode:02}{canonical_episode_title}[ (({canonical_episode_title}))] [[{id}]].{ext}
```

For K-ON!! Season 2, episode 8, this produces:

```
K-ON!! #08 (Career!) [7791].mp4
```

## Examples

Using **K-ON!! Season 2** as an example, from search to download.

**1. Search for the anime to find its AniList ID:**

```bash
./anime-dl search "K-ON"
```

```
Search Results for: 'K-ON' (Page 1)
[1] K-ON! (TV) [13 eps] (ID: 5680)
[2] K-ON! Season 2 (TV) [26 eps] (ID: 7791)
    K-ON!!
[3] K-ON!: The Movie (MOVIE) [1 eps] (ID: 9617)
    K-ON! Movie
[4] K-ON!: Live House! (OVA) [1 eps] (ID: 6862)
[5] K-ON! Season 1 Shorts (SPECIAL) [7 eps] (ID: 7017)
    K-ON!: Ura-On!
```

K-ON!! Season 2 is `[2]`, AniList ID `7791`.

**2. Check available servers and qualities for an episode:**

```bash
./anime-dl info 7791 8
```

```
No   Server Name   Server Id   Quality
-------------------------------------------
1    Alpha Server  alpha       1080p
2    Alpha Server  alpha       720p
3    Alpha Server  alpha       360p
4    Timi Server   timi        1080p
5    Timi Server   timi        720p
6    Timi Server   timi        360p
7    Zen Server    zen         1080p
8    Zen Server    zen         720p
9    Zen Server    zen         360p
10   Beta Server   beta        Default
```

**3. Download at 1080p:**

```bash
./anime-dl download -Q 1080p 7791 8
```

**Download with quality selection (any/best/worst/none):**

```bash
./anime-dl download -Q any 7791 8      # Find first available stream
./anime-dl download -Q best 7791 8     # Find best quality stream
./anime-dl download -Q worst 7791 8    # Find worst quality stream
./anime-dl download -Q 1080p -Q 360p 7791 8 # Try 1080p, then 360p, then stop before any quality fallback
./anime-dl download -Q 1080p -Q 360p -Q any 7791 8 # Try 1080p, then 360p, then any quality
```

**Server selection with fallback control:**

```bash
./anime-dl download -s beta 7791 8                    # Only search in beta
./anime-dl download -s beta -s none 7791 8            # Same as above (none stops fallback)
./anime-dl download -s beta -s any 7791 8             # Try beta, then any remaining
./anime-dl download -s beta -s alpha -s any 7791 8    # Try beta, then alpha, then any remaining
```

**Download from a specific server with a custom filename template:**

```bash
./anime-dl download -s timi -o "{anime_title} - EP{episode}.{ext}" 7791 8
```

**Download with verbose logging for debugging:**

```bash
./anime-dl download -Q 1080p -v 7791 8
```

**Simulate a download (dry-run):**

```bash
./anime-dl download -S 7791 8
```

**Download with custom timeouts:**

```bash
./anime-dl download --connect-timeout=5000 --read-timeout=20000 --write-timeout=5000 7791 8
```

**Use advanced output formatting with new placeholders and transformations:**

```bash
./anime-dl download -o "{anime_title:>20} [{id}] {quality} ({server_name}).{ext}" 7791 8
./anime-dl download -o "{anime_title:upper} #{episode} [{id}].{ext}" 7791 8
./anime-dl download -o "{anime_title:<20} #{episode} [{id}].{ext}" 7791 8
```

**Prevent overwriting existing files (default behavior):**

```bash
./anime-dl download --no-overwrite 7791 8
```

**Allow overwriting existing files:**

```bash
./anime-dl download --overwrite 7791 8
```

**Search with pagination:**

```bash
./anime-dl search "K-ON" -p 2
```

---

## Known Limitations

- Subtitles may be burned into the video; separate caption files are only available when the server provides them
- `search` relies on AniList's naming/keywords — if a title doesn't turn up, try an alternate or English title

---

## Legal

### License
anime-dl is licensed under the [Apache 2.0](LICENSE). See the LICENSE
file for details.

### Disclaimer

anime-dl is a command-line tool that automates retrieval of anime episode
data via the AniList API and downloads video streams through tryembed,
using yt-dlp for the underlying download/muxing pipeline. It does not
host, cache, or redistribute any video content itself.

- **Access checks.** To retrieve streams, anime-dl solves the source's
  proof-of-work challenge, decrypts its API responses, and sends
  browser-like request headers. It does not handle DRM systems such as
  Widevine.
- **Source dependency.** This tool depends entirely on tryembed's public
  availability and structure. It has no relationship with, and is not
  endorsed by, tryembed, AniList, or any anime rightsholder or
  distribution platform. If tryembed's access changes or is discontinued,
  this tool's functionality changes accordingly.
- **User responsibility.** You are solely responsible for ensuring your
  use of this tool complies with the copyright laws of your jurisdiction
  and the terms of service of any site it interacts with.
- **Personal use.** This project is intended for personal, non-commercial
  use and as a software engineering exercise (API integration,
  CLI architecture). It is not intended to facilitate commercial
  redistribution of copyrighted content.

### No warranty
This software is provided "as is", without warranty of any kind, express
or implied. The author assumes no liability for misuse of this tool.