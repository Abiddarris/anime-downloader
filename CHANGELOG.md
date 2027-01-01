
## [0.10.1] - 2027-01-01

### 🐛 Bug Fixes

- Don't write to archive file during simulate
- Correct simulate output
- Show correct IDs in metadata message
- Omit missing anime title from output
- Prevent yt-dlp output template injection
- Prevent audio stream redownload after video completion
- Prevent path separator injection in output formatting
- Sanitize filename for FAT32 and NTFS compatibility
- Prevent subtitles with the same language but different names from overwriting each other
- Prevent downloads from getting stuck by limiting fragment retries to ten

## [0.10.0] - 2026-12-27

### 🚀 Features

- Add else branch support to conditional blocks
- Add variable fallback chains with per-branch transformations
- Add `romaji_anime_title` placeholder
- Add integer zero-padding transformation
- Update default filename template
- Add subtitles column to info subcommand table
- Add type column to info subcommand table

### 📚 Documentation

- Update README.md

## [0.9.2] - 2026-12-25

### 🐛 Bug Fixes

- Download and merge separate audio stream for kekka server

## [0.9.1] - 2026-12-24

### 🐛 Bug Fixes

- Use new tryembed domain

### 📚 Documentation

- Update README.md

## [0.9.0] - 2026-12-19

### 🚀 Features

- Add new placeholder `canonical_episode_title` for output formatting
- Add conditional block in output formatting
- Add range and batch downloading
- Add download archive to skip already downloaded episodes

### 🐛 Bug Fixes

- Check stream type before checking if there is fake png fragment
- Use different file name for temp file if the name already exists
- Rename temp file back to original file if ffmpeg failed
- Continue despite fake png fragment checker failed

### 📚 Documentation

- Update README.md

## [0.8.0] - 2026-12-14

### 🚀 Features

- Add support for fixing broken mpegts because of fake png fragment

### 🐛 Bug Fixes

- Anime is not found even though there is a server that provides streams

## [0.7.3] - 2026-12-11

### 🐛 Bug Fixes

- Optimize PoW solving process with batch processing and logging
- Change log level from debug to trace for yt-dlp output
- Update logger pattern to remove length restriction on logger name

## [0.7.2] - 2026-12-08

### 🐛 Bug Fixes

- Add support for PoW
- Add support for token resolution without redirection

## [0.7.1] - 2026-11-30

### 🐛 Bug Fixes

- Add support for encrypted API response

## [0.7.0] - 2026-11-09

### 🚀 Features

- Add support for splitting automatic resolution into multiple resolutions

### 💼 Other

- Ensure the output is printed after all error and warning messages in the info subcommand have been displayed.

## [0.6.3] - 2026-11-07

### 🐛 Bug Fixes

- Handle absolute URLs when downloading subtitles

## [0.6.2] - 2026-09-26

### 🐛 Bug Fixes

- Access Denied: Player bootstrap is incomplete.

## [0.6.1] - 2026-09-13

### 🐛 Bug Fixes

- Add guard to continue downloading despite anilist api call failed
- Better error message for invalid output formatting

## [0.6.0] - 2026-09-10

### 🚀 Features

- Add multiple quality support with fallback and none keyword to download command
- Add automatic caption download with VIDEO_NAME.LANGUAGE_ID.FORMAT naming

### 🐛 Bug Fixes

- Ignore unsupported resolutions instead of throwing an exception
- Disable anilist api call temporarily

## [0.5.1] - 2026-08-02

### 🐛 Bug Fixes

- Show actual IOException message
- Fail early with user-friendly message if yt-dlp is not installed
- Display user-friendly error messages for yt-dlp errors
- Throw error for invalid variable names outside [A-Za-z_]

## [0.5.0] - 2026-07-26

### 🚀 Features

- Support repeatable --server with any/none fallback control
- Add 'any', 'worst', 'best' as supported values for --quality option
- [**breaking**] Switch anime_title to AniList romaji, add title variants
- Add upper and lower case transformation for `--output`
- Add width transformation for `--output`
- Add --no-overwrite and --overwrite options to download command
- Add justify support (e.g., `{anime_title:<20}`, `{anime_title:>20}`) for `--output`

### 🐛 Bug Fixes

- Prevent exception from being thrown when download is already succeeded

### 📚 Documentation

- Update `--quality` description
- Update README.md for v0.5.0
- Add `*_title` keys to `README.md`

## [0.4.1] - 2026-07-19

### 🐛 Bug Fixes

- Use first available server instead of first server in list (which may not work)
- Use same User-Agent as `TryembedService` for yt-dlp configuration instead of hardcoded value
- Check other servers for specified quality before throwing an error
- Prevent downloads from being marked as successful when the connection is lost.

### 📚 Documentation

- Improve --help message for readability

## [0.4.0] - 2026-07-10

### 🚀 Features

- Implement custom progress output instead of relying on yt-dlp output
- Add -s/--simulate flag for dry-run downloads
- Show `--output` default values in `download` subcommand `--help`
- Add curly brackets escaping feature to formatter utility
- Add `server_id`, `quality` and `server_name` as keys for output format strings
- Add configurable network timeout options (--connect-timeout, --read-timeout, --write-timeout)

### 🐛 Bug Fixes

- Do not throw AnimeNotFoundException when animeTitle is null
- Add additional validation checks before throwing AnimeNotFoundException

## [0.3.0] - 2026-07-02

### 🚀 Features

- Add AniList search integration
- Add basic output formatting support

### 🐛 Bug Fixes

- Throw exception when yt-dlp exits with non-zero code
- Print stacktrace only on verbose mode when fetching servers
- Hide unexpected Exception stacktraces by default in info subcommand
- Hide stacktrace on search subcommand unless verbose is enabled
- Hide stacktrace on download subcommand unless verbose is enabled
- Do not discard string after last {} on --output
- Validate curly brace matching and ensure non-empty output blocks

## [0.2.0] - 2026-06-25

### 🚀 Features

- Add --verbose flag and set default log level to WARN
- Print anime title and episode number after successful query
- Show error message when anime is not found

### 🐛 Bug Fixes

- Handle nonce requirement in queryAnime and fetchServer
- Replace boolean server state with IDLE/READY/FAILED enum
- Resolve forbidden error caused by stream session binding failure

## [0.1.0] - 2026-06-23

### 🚀 Features

- Download single hardcoded episode end-to-end (PoC)
- Accept anilistId, episode, and output name via basic args
- Add quality selection support via argument
- Add server selection via basic args
- Support servers that provide direct URL
- Replace positional quality argument with -Q/--quality option
- Add info subcommand to display episode servers and qualities
- [**breaking**] Migrate download to dedicated subcommand
- Add progress messages to download flow

### 🐛 Bug Fixes

- Correct isReady() hardcoded to true in constructor
- Match quality by exact name instead of partial contains
- Suppress stack trace when server has no available streams

### 📚 Documentation

- Change command description for info subcommand
- Add --help to download and info subcommands
